package com.nutripulse.app.engine

import com.nutripulse.app.data.model.AnimalProfile
import com.nutripulse.app.data.model.Feed
import com.nutripulse.app.data.model.FeedCategories
import com.nutripulse.app.data.solver.HiGhsFallbackOptimizer
import com.nutripulse.app.data.solver.impl.RationOptimizer

/**
 * Modern, profesyonel yem seçimi motoru (Google OR-Tools tabanlı)
 * Çok kriterli optimizasyon, kısıt yönetimi ve puanlama içerir.
 */
class FeedSelectionEngine(
    private val feeds: List<Feed>,
    private val animalProfile: AnimalProfile,
    private val constraints: FeedSelectionConstraints,
    private val objectives: FeedSelectionObjectives
) {
    /**
     * OR-Tools ile yem seçimi optimizasyonu yapar.
     * Girdi: Yem listesi, hayvan profili, kısıtlar, hedefler
     * Çıktı: Seçilen yemlerin listesi
     */
    fun selectFeeds(): List<Feed> {
        // 1. Filtreleme: Kısıtları sağlayan yemler
        val filtered = feeds.filter { constraints.isAllowed(it, animalProfile) }
        // 2. Puanlama: Çok kriterli skor
        val scored = filtered.map { it to objectives.score(it, animalProfile) }

        // 3. Optimizasyon: OR-Tools ile çözüm — hataları yakala ve fallback uygula
        try {
            return OrToolsFeedSelector.optimize(scored, constraints, objectives)
        } catch (t: Throwable) {
            // Eğer native kütüphane yüklenemedi ise HiGHS fallback kullan
            if (t is UnsatisfiedLinkError || (t.message?.contains("OR-Tools native") == true)) {
                // HiGHS fallback ile çözüm
                val input = RationOptimizer.OptimizationInput(
                    animal = animalProfile,
                    feeds = feeds,
                    milkPrice = 10.0 // default
                )
                val result = HiGhsFallbackOptimizer.tryOptimize(input)
                if (result != null && result.rationItems.isNotEmpty()) {
                    // Sadece seçilen yemleri döndür
                    return feeds.filter { f -> result.rationItems.any { it.feedId == f.id } }
                } else {
                    throw IllegalStateException("OR-Tools ve HiGHS fallback ile çözüm üretilemedi.")
                }
            } else {
                // Diğer hatalarda açıklayıcı hata fırlat
                val causeMsg = "Yem seçimi sırasında hata: ${t::class.simpleName}: ${t.message}"
                throw IllegalStateException(causeMsg, t)
            }
        }
    }
}

/**
 * Kısıtları ve izin verilen yemleri tanımlar.
 */
interface FeedSelectionConstraints {
    fun isAllowed(feed: Feed, animal: AnimalProfile): Boolean
}

/**
 * Çok kriterli puanlama ve hedef fonksiyonları.
 */
interface FeedSelectionObjectives {
    fun score(feed: Feed, animal: AnimalProfile): Double
}