package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.CustomIconSource
import com.example.model.IconPackEntry
import com.example.model.IconPackSource
import com.example.model.ImportedIconPack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipInputStream

class IconPackRepository(private val context: Context) {

    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val packsRootDir = File(context.filesDir, "icon_packs").apply { mkdirs() }
    private val customIconsDir = File(context.filesDir, "custom_icons").apply { mkdirs() }

    suspend fun importZipIconPack(uri: Uri): ImportedIconPack? = withContext(Dispatchers.IO) {
        val packId = "zip_${UUID.randomUUID().toString().take(8)}"
        val packDir = File(packsRootDir, packId).apply { mkdirs() }
        val fallbackName = context.getString(com.example.R.string.imported_icon_pack_fallback)
        val packName = queryDisplayName(uri)
            ?.removeSuffix(".zip")
            ?.removeSuffix(".ZIP")
            ?.ifBlank { fallbackName }
            ?: fallbackName

        val drawablePaths = mutableMapOf<String, String>()
        val allEntries = mutableListOf<IconPackEntry>()
        val appFilterMappings = mutableMapOf<String, String>()

        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (!entry.isDirectory && !name.startsWith("__MACOSX")) {
                            val baseName = name.substringAfterLast('/')
                            val lower = baseName.lowercase(Locale.ROOT)
                            if (lower == "appfilter.xml") {
                                val xmlText = readEntryText(zis)
                                appFilterMappings.putAll(parseAppFilterXml(xmlText))
                            } else if (lower.endsWith(".png") ||
                                lower.endsWith(".webp") ||
                                lower.endsWith(".jpg") ||
                                lower.endsWith(".jpeg")
                            ) {
                                val bytes = readEntryBytes(zis, maxBytes = 4 * 1024 * 1024)
                                if (bytes != null) {
                                    val decoded = decodeDownsampledBitmap(bytes, targetPx = 256)
                                    if (decoded != null) {
                                        val stem = baseName.substringBeforeLast('.')
                                        val safeFileName = "${sanitizeKey(stem)}_${allEntries.size}.png"
                                        val outFile = File(packDir, safeFileName)
                                        FileOutputStream(outFile).use { fos ->
                                            decoded.compress(Bitmap.CompressFormat.PNG, 95, fos)
                                        }
                                        decoded.recycle()

                                        val normalizedStem = normalizeToken(stem)
                                        drawablePaths[stem.lowercase(Locale.ROOT)] = outFile.absolutePath
                                        drawablePaths[normalizedStem] = outFile.absolutePath
                                        allEntries.add(
                                            IconPackEntry(
                                                key = stem.lowercase(Locale.ROOT),
                                                displayName = stem.replace('_', ' ').replace('-', ' '),
                                                resourceRef = outFile.absolutePath
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            }
        } catch (_: Exception) {
            packDir.deleteRecursively()
            return@withContext null
        }

        if (allEntries.isEmpty()) {
            packDir.deleteRecursively()
            return@withContext null
        }

        val resolvedEntries = mutableMapOf<String, String>()
        resolvedEntries.putAll(drawablePaths)
        appFilterMappings.forEach { (componentOrPkg, drawableName) ->
            val path = drawablePaths[drawableName.lowercase(Locale.ROOT)]
                ?: drawablePaths[normalizeToken(drawableName)]
            if (path != null) {
                resolvedEntries[componentOrPkg.lowercase(Locale.ROOT)] = path
            }
        }

        ImportedIconPack(
            id = packId,
            name = packName,
            sourceType = IconPackSource.ZIP_ARCHIVE,
            iconEntries = resolvedEntries,
            allIconEntries = allEntries.sortedBy { it.displayName.lowercase(Locale.ROOT) }
        )
    }

    suspend fun importImagesAsPack(
        uris: List<Uri>,
        packTitle: String = context.getString(com.example.R.string.custom_pack_default_name_fmt, 1)
    ): ImportedIconPack? = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext null
        val packId = "img_${UUID.randomUUID().toString().take(8)}"
        val packDir = File(packsRootDir, packId).apply { mkdirs() }
        val entriesMap = mutableMapOf<String, String>()
        val allEntries = mutableListOf<IconPackEntry>()

        uris.forEachIndexed { idx, uri ->
            val displayName = queryDisplayName(uri) ?: "icon_${idx + 1}.png"
            val stem = displayName.substringBeforeLast('.')
            val savedPath = saveUriAsIconFile(
                uri = uri,
                destFile = File(packDir, "${sanitizeKey(stem)}_$idx.png")
            )
            if (savedPath != null) {
                entriesMap[stem.lowercase(Locale.ROOT)] = savedPath
                entriesMap[normalizeToken(stem)] = savedPath
                allEntries.add(
                    IconPackEntry(
                        key = stem.lowercase(Locale.ROOT),
                        displayName = stem.replace('_', ' ').replace('-', ' '),
                        resourceRef = savedPath
                    )
                )
            }
        }

        if (allEntries.isEmpty()) {
            packDir.deleteRecursively()
            return@withContext null
        }

        ImportedIconPack(
            id = packId,
            name = packTitle,
            sourceType = IconPackSource.IMAGE_COLLECTION,
            iconEntries = entriesMap,
            allIconEntries = allEntries
        )
    }

    suspend fun saveCustomAppIconFromUri(componentKey: String, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            val safeName = "${sanitizeKey(componentKey)}_${System.currentTimeMillis()}.png"
            val destFile = File(customIconsDir, safeName)
            val saved = saveUriAsIconFile(uri, destFile)
            if (saved != null) {
                bitmapCache.remove("file:$saved")
            }
            saved
        }

    suspend fun discoverInstalledIconPacks(): List<ImportedIconPack> = withContext(Dispatchers.IO) {
        val actions = listOf(
            "org.adw.Activity.THEMES",
            "com.novalauncher.THEME",
            "com.gau.go.launcherex.theme",
            "com.dlto.atom.launcher.THEME"
        )
        val pm = context.packageManager
        val discoveredPackages = LinkedHashMap<String, String>()

        actions.forEach { action ->
            val intent = Intent(action)
            val infos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            infos.forEach { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@forEach
                if (pkg != context.packageName && !discoveredPackages.containsKey(pkg)) {
                    val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                    discoveredPackages[pkg] = label
                }
            }
        }

        discoveredPackages.mapNotNull { (pkg, label) ->
            parseInstalledIconPack(pkg, label)
        }
    }

    private fun parseInstalledIconPack(packageName: String, label: String): ImportedIconPack? {
        return try {
            val res = context.packageManager.getResourcesForApplication(packageName)
            val entriesMap = mutableMapOf<String, String>()
            val allEntries = mutableListOf<IconPackEntry>()
            val seenDrawables = mutableSetOf<String>()

            val xmlResId = res.getIdentifier("appfilter", "xml", packageName)
            val parsedMappings = if (xmlResId != 0) {
                parseAppFilterXmlResource(res.getXml(xmlResId))
            } else {
                try {
                    res.assets.open("appfilter.xml").use { stream ->
                        parseAppFilterXml(stream.bufferedReader().readText())
                    }
                } catch (_: Exception) {
                    emptyMap()
                }
            }

            parsedMappings.forEach { (key, drawableName) ->
                val resId = res.getIdentifier(drawableName, "drawable", packageName)
                if (resId != 0) {
                    entriesMap[key.lowercase(Locale.ROOT)] = drawableName
                    if (seenDrawables.add(drawableName)) {
                        allEntries.add(
                            IconPackEntry(
                                key = drawableName,
                                displayName = drawableName.replace('_', ' '),
                                resourceRef = drawableName
                            )
                        )
                    }
                }
            }

            if (entriesMap.isEmpty()) return null
            ImportedIconPack(
                id = "apk_$packageName",
                name = label,
                sourceType = IconPackSource.INSTALLED_APP,
                sourcePackageName = packageName,
                iconEntries = entriesMap,
                allIconEntries = allEntries.take(300)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun deletePackFiles(pack: ImportedIconPack) {
        bitmapCache.keys.filter { it.contains(pack.id) }.forEach { bitmapCache.remove(it) }
        if (pack.sourceType != IconPackSource.INSTALLED_APP) {
            File(packsRootDir, pack.id).deleteRecursively()
        }
    }

    fun resolveIconBitmap(
        app: AppItem,
        customization: AppCustomization?,
        activePack: ImportedIconPack?,
        allPacks: List<ImportedIconPack>
    ): ImageBitmap? {
        return when (val src = customization?.customIconSource) {
            is CustomIconSource.LocalFile -> loadBitmapFromFile(src.path)
            is CustomIconSource.PackEntry -> {
                val pack = allPacks.firstOrNull { it.id == src.packId }
                val entryRef = pack?.allIconEntries?.firstOrNull { it.key == src.entryKey }?.resourceRef
                    ?: pack?.iconEntries?.get(src.entryKey)
                if (pack != null && entryRef != null) {
                    loadPackEntryBitmap(pack, entryRef)
                } else null
            }
            is CustomIconSource.BuiltinIosKind -> null
            null -> {
                val pack = activePack ?: return null
                val ref = findMatchingPackEntry(app, pack) ?: return null
                loadPackEntryBitmap(pack, ref)
            }
        }
    }

    fun loadPackEntryBitmap(pack: ImportedIconPack, resourceRef: String): ImageBitmap? {
        return when (pack.sourceType) {
            IconPackSource.ZIP_ARCHIVE, IconPackSource.IMAGE_COLLECTION -> loadBitmapFromFile(resourceRef)
            IconPackSource.INSTALLED_APP -> {
                val pkg = pack.sourcePackageName ?: return null
                val cacheKey = "apk:$pkg:$resourceRef"
                bitmapCache[cacheKey]?.let { return it }
                try {
                    val res = context.packageManager.getResourcesForApplication(pkg)
                    val resId = res.getIdentifier(resourceRef, "drawable", pkg)
                    if (resId == 0) return null
                    val drawable = res.getDrawable(resId, null) ?: return null
                    val bmp = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmp)
                    drawable.setBounds(0, 0, 192, 192)
                    drawable.draw(canvas)
                    val img = bmp.asImageBitmap()
                    bitmapCache[cacheKey] = img
                    img
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    private fun findMatchingPackEntry(app: AppItem, pack: ImportedIconPack): String? {
        val entries = pack.iconEntries
        if (entries.isEmpty()) return null

        val compLower = app.componentKey.lowercase(Locale.ROOT)
        val pkgLower = app.packageName.lowercase(Locale.ROOT)
        val pkgShort = pkgLower.substringAfterLast('.')
        val labelLower = app.label.lowercase(Locale.ROOT)
        val labelNorm = normalizeToken(app.label)
        val pkgNorm = normalizeToken(app.packageName)

        return entries[compLower]
            ?: entries[pkgLower]
            ?: entries[labelLower]
            ?: entries[labelNorm]
            ?: entries[pkgShort]
            ?: entries[pkgNorm]
    }

    private fun loadBitmapFromFile(path: String): ImageBitmap? {
        val cacheKey = "file:$path"
        bitmapCache[cacheKey]?.let { return it }
        val file = File(path)
        if (!file.exists()) return null
        return try {
            val bmp = BitmapFactory.decodeFile(path) ?: return null
            val img = bmp.asImageBitmap()
            bitmapCache[cacheKey] = img
            img
        } catch (_: Exception) {
            null
        }
    }

    private fun saveUriAsIconFile(uri: Uri, destFile: File): String? {
        return try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                readStreamBytes(stream, maxBytes = 8 * 1024 * 1024)
            } ?: return null
            val bmp = decodeDownsampledBitmap(bytes, targetPx = 256) ?: return null
            FileOutputStream(destFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bmp.recycle()
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeDownsampledBitmap(bytes: ByteArray, targetPx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (bounds.outWidth / (sampleSize * 2) >= targetPx &&
            bounds.outHeight / (sampleSize * 2) >= targetPx
        ) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    private fun readEntryText(stream: InputStream): String {
        val bytes = readEntryBytes(stream, maxBytes = 2 * 1024 * 1024) ?: return ""
        return bytes.toString(Charsets.UTF_8)
    }

    private fun readEntryBytes(stream: InputStream, maxBytes: Int): ByteArray? {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = stream.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private fun readStreamBytes(stream: InputStream, maxBytes: Int): ByteArray? =
        readEntryBytes(stream, maxBytes)

    private fun parseAppFilterXml(xml: String): Map<String, String> {
        if (xml.isBlank()) return emptyMap()
        val map = mutableMapOf<String, String>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(xml.reader())
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val component = parser.getAttributeValue(null, "component")
                    val drawable = parser.getAttributeValue(null, "drawable")
                    extractComponentMappings(component, drawable, map)
                }
                event = parser.next()
            }
        } catch (_: Exception) {
        }
        return map
    }

    private fun parseAppFilterXmlResource(parser: XmlPullParser): Map<String, String> {
        val map = mutableMapOf<String, String>()
        try {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val component = parser.getAttributeValue(null, "component")
                    val drawable = parser.getAttributeValue(null, "drawable")
                    extractComponentMappings(component, drawable, map)
                }
                event = parser.next()
            }
        } catch (_: Exception) {
        }
        return map
    }

    private fun extractComponentMappings(
        component: String?,
        drawable: String?,
        out: MutableMap<String, String>
    ) {
        if (component.isNullOrBlank() || drawable.isNullOrBlank()) return
        val inside = component.removePrefix("ComponentInfo{").removeSuffix("}")
        val cleanDrawable = drawable.trim().lowercase(Locale.ROOT)
        if (inside.isNotBlank()) {
            out[inside.lowercase(Locale.ROOT)] = cleanDrawable
            val pkg = inside.substringBefore('/')
            if (pkg.isNotBlank() && !out.containsKey(pkg.lowercase(Locale.ROOT))) {
                out[pkg.lowercase(Locale.ROOT)] = cleanDrawable
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            uri.lastPathSegment
        }
    }

    private fun normalizeToken(raw: String): String {
        return raw.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]"), "")
    }

    private fun sanitizeKey(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(48)
    }

    fun calculateIconStorageBytes(): Long {
        return dirSizeBytes(packsRootDir) + dirSizeBytes(customIconsDir)
    }

    fun calculateCacheBytes(): Long {
        return dirSizeBytes(context.cacheDir)
    }

    fun clearLauncherCache(): Long {
        val before = calculateCacheBytes()
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        bitmapCache.clear()
        return before
    }

    private fun dirSizeBytes(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { dirSizeBytes(it) } ?: 0L
    }
}
