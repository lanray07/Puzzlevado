package com.puzzlevado.game

const val SKU = "puzzlevado_premium_lifetime"

/** Accumulate one account's full Amazon restore, including reversals on later pages. */
internal class EntitlementHistory {
    private val purchases = mutableSetOf<String>()
    private val revoked = mutableSetOf<String>()

    val active get() = purchases.any { it !in revoked }

    fun reset() {
        purchases.clear()
        revoked.clear()
    }

    fun record(id: String?, sku: String?, entitled: Boolean, canceled: Boolean) {
        if (id.isNullOrBlank() || sku != SKU || !entitled) return
        if (canceled) revoked.add(id) else purchases.add(id)
    }
}
