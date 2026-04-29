package com.nutripulse.app.data.solver.impl

import com.nutripulse.app.data.FeedPriceDefaults
import com.nutripulse.app.data.model.Feed

/**
 * Brill/LP modelinde birim dönüşümleri.
 *
 * Varsayımlar:
 * - Feed.dm, Feed.cp, Feed.ndf, Feed.ca, Feed.p, Feed.mg ... değerleri %DM (0..100)
 * - Feed.nel MJ/kgDM
 * - x değişkeni kgDM/gün
 */
object BrillUnits {

    fun pctToGPerKgDm(pct: Double): Double = pct * 10.0

    /**
     * TL/kgDM maliyet.
     * pricePerKg: taze ağırlık TL/kg
     * dm%: %DM
     * Varsayılan fiyatlar kategori bazlı uygulanır.
     */
    fun dmCostTlPerKgDm(feed: Feed): Double {
        return FeedPriceDefaults.getPricePerKgDm(feed)
    }
}