package com.example.data

import android.app.Activity
import android.content.Context
import androidx.annotation.StringRes
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BillingAvailability {
    LOADING,
    READY,
    PRODUCT_NOT_CONFIGURED,
    PLAY_UNAVAILABLE,
    ERROR
}

data class BillingUiState(
    val isVipPurchased: Boolean = false,
    val formattedPrice: String? = null,
    val availability: BillingAvailability = BillingAvailability.LOADING,
    val isBusy: Boolean = false,
    val isPurchasePending: Boolean = false,
    val hasVerifiedPlayEntitlement: Boolean = false,
    @StringRes val statusMessageRes: Int? = null,
    val statusDetail: String? = null
)

class BillingRepository(context: Context) : PurchasesUpdatedListener {

    companion object {
        const val VIP_PRODUCT_ID = "os_launcher_vip_lifetime"
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private var vipProductDetails: ProductDetails? = null
    private var isConnecting = false

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    init {
        connectAndQuery()
    }

    fun connectAndQuery(userInitiatedRestore: Boolean = false) {
        if (billingClient.isReady) {
            scope.launch {
                queryProductDetailsInternal()
                queryActivePurchasesInternal(userInitiatedRestore)
            }
            return
        }
        if (isConnecting) return
        isConnecting = true
        _state.update {
            it.copy(
                availability = BillingAvailability.LOADING,
                isBusy = userInitiatedRestore
            )
        }

        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    isConnecting = false
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        scope.launch {
                            queryProductDetailsInternal()
                            queryActivePurchasesInternal(userInitiatedRestore)
                        }
                    } else {
                        val unavailable = billingResult.responseCode ==
                            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE ||
                            billingResult.responseCode ==
                            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE
                        _state.update {
                            it.copy(
                                availability = if (unavailable) BillingAvailability.PLAY_UNAVAILABLE else BillingAvailability.ERROR,
                                isBusy = false,
                                statusMessageRes = if (unavailable) {
                                    R.string.vip_billing_unavailable
                                } else {
                                    R.string.vip_billing_error
                                },
                                statusDetail = billingResult.debugMessage.takeIf { msg -> msg.isNotBlank() }
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    isConnecting = false
                }
            })
        } catch (e: Exception) {
            isConnecting = false
            _state.update {
                it.copy(
                    availability = BillingAvailability.PLAY_UNAVAILABLE,
                    isBusy = false,
                    statusMessageRes = R.string.vip_billing_unavailable,
                    statusDetail = e.localizedMessage
                )
            }
        }
    }

    fun refreshPurchases(userInitiatedRestore: Boolean = false) {
        connectAndQuery(userInitiatedRestore = userInitiatedRestore)
    }

    private suspend fun queryProductDetailsInternal() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(VIP_PRODUCT_ID)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = billingClient.queryProductDetails(params)
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val details = result.productDetailsList?.firstOrNull { it.productId == VIP_PRODUCT_ID }
            vipProductDetails = details
            if (details != null) {
                val price = details.oneTimePurchaseOfferDetails?.formattedPrice
                _state.update {
                    it.copy(
                        formattedPrice = price,
                        availability = BillingAvailability.READY,
                        statusDetail = null
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        availability = BillingAvailability.PRODUCT_NOT_CONFIGURED,
                        statusMessageRes = R.string.vip_product_not_configured
                    )
                }
            }
        } else {
            _state.update {
                it.copy(
                    availability = BillingAvailability.ERROR,
                    statusMessageRes = R.string.vip_billing_error,
                    statusDetail = result.billingResult.debugMessage.takeIf { msg -> msg.isNotBlank() }
                )
            }
        }
    }

    private suspend fun queryActivePurchasesInternal(userInitiatedRestore: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val purchasesResult = billingClient.queryPurchasesAsync(params)
        if (purchasesResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            processPurchases(purchasesResult.purchasesList, userInitiatedRestore = userInitiatedRestore)
        } else {
            _state.update { it.copy(isBusy = false) }
        }
    }

    fun launchVipPurchase(activity: Activity): Boolean {
        if (!billingClient.isReady) {
            connectAndQuery(userInitiatedRestore = false)
            _state.update { it.copy(statusMessageRes = R.string.vip_billing_connecting) }
            return false
        }
        val details = vipProductDetails
        if (details == null) {
            scope.launch { queryProductDetailsInternal() }
            _state.update { it.copy(statusMessageRes = R.string.vip_product_not_configured) }
            return false
        }

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    scope.launch {
                        processPurchases(purchases, userInitiatedRestore = false)
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update {
                    it.copy(
                        isBusy = false,
                        statusMessageRes = R.string.vip_purchase_cancelled
                    )
                }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch {
                    queryActivePurchasesInternal(userInitiatedRestore = true)
                }
            }
            else -> {
                _state.update {
                    it.copy(
                        isBusy = false,
                        statusMessageRes = R.string.vip_billing_error,
                        statusDetail = billingResult.debugMessage.takeIf { msg -> msg.isNotBlank() }
                    )
                }
            }
        }
    }

    private suspend fun processPurchases(
        purchases: List<Purchase>,
        userInitiatedRestore: Boolean
    ) {
        val matching = purchases.filter { VIP_PRODUCT_ID in it.products }
        val owned = matching.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val pending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        if (owned != null) {
            if (!owned.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(owned.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams)
            }
            _state.update {
                it.copy(
                    isVipPurchased = true,
                    isPurchasePending = false,
                    isBusy = false,
                    hasVerifiedPlayEntitlement = true,
                    statusMessageRes = R.string.vip_unlocked_toast
                )
            }
        } else if (pending) {
            _state.update {
                it.copy(
                    isVipPurchased = false,
                    isPurchasePending = true,
                    isBusy = false,
                    hasVerifiedPlayEntitlement = true,
                    statusMessageRes = R.string.vip_purchase_pending
                )
            }
        } else {
            _state.update {
                it.copy(
                    isVipPurchased = false,
                    isPurchasePending = false,
                    isBusy = false,
                    hasVerifiedPlayEntitlement = true,
                    statusMessageRes = if (userInitiatedRestore) {
                        R.string.vip_no_purchases_found
                    } else {
                        it.statusMessageRes
                    }
                )
            }
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessageRes = null) }
    }

    fun endConnection() {
        try {
            billingClient.endConnection()
        } catch (_: Exception) {
        }
    }
}
