package com.premierlauncher.billing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Placeholder billing manager.
 *
 * Replace the body of [checkProStatus] with a real Google Play Billing Library
 * v6+ integration to gate premium features in production.
 *
 * The [BillingManager] exposes [isPro] as a [StateFlow] so any composable or
 * ViewModel can reactively reflect the subscription state without polling.
 */
@Singleton
class BillingManager @Inject constructor() {

    private val _isPro = MutableStateFlow(false)

    /** True when the user has an active Pro subscription. */
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    /**
     * Call this on app start (and after any purchase flow) to update [isPro].
     * In production: query BillingClient.queryPurchasesAsync() here.
     */
    fun checkProStatus() {
        // TODO: integrate Google Play Billing Library
        // val purchases = billingClient.queryPurchasesAsync(QueryPurchasesParams...)
        // _isPro.value = purchases.any { it.products.contains("premier_pro") && it.purchaseState == Purchase.PurchaseState.PURCHASED }
        Timber.d("BillingManager: checkProStatus called (placeholder returns false)")
        _isPro.value = false
    }

    /**
     * Initiate a purchase flow from a [Activity].
     * Replace with BillingClient.launchBillingFlow() in production.
     */
    fun launchPurchaseFlow() {
        Timber.d("BillingManager: launchPurchaseFlow called (stub)")
        // In production: billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    /** Force-unlock Pro (for testing / promo codes). */
    fun debugUnlock() {
        _isPro.value = true
        Timber.d("BillingManager: debug unlocked")
    }
}
