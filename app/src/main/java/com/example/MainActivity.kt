package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LauncherRootScreen
import com.example.ui.theme.OSLauncherTheme
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            val launcherViewModel: LauncherViewModel = viewModel()
            val uiState by launcherViewModel.uiState.collectAsStateWithLifecycle()
            var pendingAppIconTargetKey by remember { mutableStateOf<String?>(null) }

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                launcherViewModel.refreshBilling()
            }

            val windowBrightness = uiState.overlay.windowBrightness
            LaunchedEffect(windowBrightness) {
                if (windowBrightness != null) {
                    val attrs = window.attributes
                    attrs.screenBrightness = windowBrightness
                    window.attributes = attrs
                }
            }

            val wallpaperPhotoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    try {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: Exception) {
                    }
                    launcherViewModel.selectCustomWallpaperUri(uri.toString())
                }
            }

            val appIconPhotoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                val targetKey = pendingAppIconTargetKey
                pendingAppIconTargetKey = null
                if (uri != null && targetKey != null) {
                    launcherViewModel.setAppCustomIconFromUri(targetKey, uri)
                }
            }

            val zipIconPackLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    launcherViewModel.importZipIconPack(uri)
                }
            }

            val multiImagesPackLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickMultipleVisualMedia(40)
            ) { uris ->
                if (uris.isNotEmpty()) {
                    launcherViewModel.importImagesAsPack(uris)
                }
            }

            val roleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                // DeviceStatusRepository updates on next tick/focus
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                // Granted state is checked dynamically when posting reminders
            }

            OSLauncherTheme(darkTheme = uiState.preferences.isDarkGlass) {
                LauncherRootScreen(
                    uiState = uiState,
                    viewModel = launcherViewModel,
                    onPickCustomPhoto = {
                        if (uiState.preferences.isVipUnlocked) {
                            wallpaperPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else {
                            launcherViewModel.openVipPaywall()
                        }
                    },
                    onImportZipIconPack = {
                        if (uiState.preferences.isVipUnlocked) {
                            zipIconPackLauncher.launch(
                                arrayOf(
                                    "application/zip",
                                    "application/x-zip-compressed",
                                    "application/octet-stream"
                                )
                            )
                        } else {
                            launcherViewModel.openVipPaywall()
                        }
                    },
                    onImportImagesPack = {
                        if (uiState.preferences.isVipUnlocked) {
                            multiImagesPackLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else {
                            launcherViewModel.openVipPaywall()
                        }
                    },
                    onPickCustomAppIconPhoto = { componentKey ->
                        if (uiState.preferences.isVipUnlocked) {
                            pendingAppIconTargetKey = componentKey
                            appIconPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else {
                            launcherViewModel.openVipPaywall()
                        }
                    },
                    onRequestDefaultLauncher = {
                        try {
                            roleLauncher.launch(launcherViewModel.buildDefaultLauncherIntent())
                        } catch (_: Exception) {
                        }
                    },
                    onRequestNotificationsPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onPurchaseVipLifetime = {
                        launcherViewModel.purchaseVipLifetime(this@MainActivity)
                    }
                )
            }
        }
    }
}
