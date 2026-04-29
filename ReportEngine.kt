package com.nutripulse.app.data.report

import com.nutripulse.app.data.dao.FeedDao
import com.nutripulse.app.data.dao.RationDao
import com.nutripulse.app.data.dao.StockDao
import com.nutripulse.app.data.dao.AnimalProfileDao
import java.util.Calendar

/**
 * NutriPulse — Rapor Motoru
 * Tüm rapor türleri için veri toplama ve hesaplama
 */
object ReportEngine {

    // ── Veri sınıfları ───────────────────────────────────────

    data class DashboardData(
        val totalRations: Int,
        val totalAnimals: Int,
        val totalFeeds: Int,
        val totalStockValue: Double,
        val criticalStockCount: Int,
        val avgRationCost: Double,
        val avgCoverage: Double,
        val monthlyFeedCost: Double,
        val bestRationName: String,
        val bestRationProfit: Double
    )

    data class RationReportRow(
        val rationName: String,
        val animalCategory: String,
        val animalCount: Int,
        val costPerDay: Double,
        val herdCostDay: Double,
        val netProfit: Double,
        val coverage: Double,
        val limitingNutrient: String,
        val estimatedYield: Double,
        val createdAt: Long
    )

    data class StockReportRow(
        val feedName: String,
        val category: String,
        val currentKg: Double,
        val minKg: Double,
        val maxKg: Double,
        val stockValue: Double,
        val daysLeft: Int,
        val dailyUsage: Double,
        val lastPrice: Double,
        val status: String      // NORMAL / LOW / CRITICAL / EMPTY
    )

    data class FeedCostRow(
        val feedName: String,
        val category: String,
        val pricePerKg: Double,
        val stockKg: Double,
        val totalValue: Double,
        val pctOfTotal: Double
    )

    data class NutrientBalanceRow(
        val rationName: String,
        val animalCategory: String,
        val nelCoverage: Double,
        val cpCoverage: Double,
        val caCoverage: Double,
        val pCoverage: Double,
        val ndfPct: Double,
        val caPRatio: Double,
        val overallScore: Double    // 0-100 puan
    )

    data class ProfitabilityRow(
        val rationName: String,
        val animalCount: Int,
        val rationCost: Double,
        val estimatedRevenue: Double,
        val netProfit: Double,
        val roi: Double,            // yatırım getirisi %
        val monthlyNet: Double
    )

    data class MonthlyTrend(
        val label: String,          // "Oca", "Şub"...
        val rationCost: Double,
        val stockPurchase: Double,
        val estimatedRevenue: Double,
        val netProfit: Double
    )

    data class TopFeedUsage(
        val feedName: String,
        val category: String,
        val totalKgUsed: Double,
        val totalCost: Double,
        val pctOfBudget: Double
    )

    // ── Dashboard özet ───────────────────────────────────────
    suspend fun getDashboard(
        feedDao: FeedDao,
        rationDao: RationDao,
        stockDao: StockDao,
        animalDao: AnimalProfileDao
    ): DashboardData {
        val rations  = rationDao.getAllSync()
        val animals  = animalDao.getAllSync()
        val feeds    = feedDao.getAllFeedsSnapshot()
        val stocks   = stockDao.getAllStockSync()

        val criticalCount = stocks.count {
            it.minStockKg > 0 && it.currentStockKg < it.minStockKg
        }
        val totalStockValue = stocks.sumOf { it.totalStockValue }
        val avgCost     = if (rations.isNotEmpty()) rations.map { it.totalCostPerDay }.average() else 0.0
        val avgCoverage = if (rations.isNotEmpty()) rations.map { it.coveragePct }.average() else 0.0
        val bestRation  = rations.maxByOrNull { it.netProfitPerDay }

        // Aylık yem maliyeti (stok hareketlerinden)
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val monthStart = cal.timeInMillis
        val monthlyPurchase = stockDao.getTotalPurchaseCost(monthStart, System.currentTimeMillis()) ?: 0.0
        val monthlyUsage = stockDao.getTotalUsageCost(monthStart, System.currentTimeMillis()) ?: 0.0
        val monthlyFeedCost = if (monthlyUsage > 0.0) monthlyUsage else monthlyPurchase

        return DashboardData(
            totalRations = rations.size,
            totalAnimals = animals.size,
            totalFeeds = feeds.size,
            totalStockValue = totalStockValue,
            criticalStockCount = criticalCount,
            avgRationCost = avgCost,
            avgCoverage = avgCoverage,
            monthlyFeedCost = monthlyFeedCost,
            bestRationName = bestRation?.name ?: "—",
            bestRationProfit = bestRation?.netProfitPerDay ?: 0.0
        )
    }

    // ── Rasyon raporu ────────────────────────────────────────
    suspend fun getRationReport(rationDao: RationDao): List<RationReportRow> {
        return rationDao.getAllSync().map { r ->
            RationReportRow(
                rationName = r.name,
                animalCategory = r.animalCategory,
                animalCount = r.animalCount,
                costPerDay = r.totalCostPerDay,
                herdCostDay = r.totalCostHerd,
                netProfit = r.netProfitPerDay,
                coverage = r.coveragePct,
                limitingNutrient = r.limitingNutrient,
                estimatedYield = r.estimatedYield,
                createdAt = r.createdAt
            )
        }.sortedByDescending { it.netProfit }
    }

    // ── Stok raporu ──────────────────────────────────────────
    suspend fun getStockReport(stockDao: StockDao): List<StockReportRow> {
        return stockDao.getAllStockSync().map { s ->
            val status = when {
                s.currentStockKg <= 0 -> "EMPTY"
                s.minStockKg > 0 && s.currentStockKg < s.minStockKg -> "CRITICAL"
                s.minStockKg > 0 && s.currentStockKg < s.minStockKg * 1.5 -> "LOW"
                else -> "NORMAL"
            }
            StockReportRow(
                feedName = s.feedName,
                category = s.feedCategory,
                currentKg = s.currentStockKg,
                minKg = s.minStockKg,
                maxKg = s.maxStockKg,
                stockValue = s.totalStockValue,
                daysLeft = s.daysRemaining,
                dailyUsage = s.dailyUsageKg,
                lastPrice = s.lastPurchasePrice,
                status = status
            )
        }.sortedWith(
            compareBy<StockReportRow> {
                when (it.status) { "EMPTY" -> 0; "CRITICAL" -> 1; "LOW" -> 2; else -> 3 }
            }.thenBy { it.feedName }
        )
    }

    // ── Yem maliyet analizi ──────────────────────────────────
    suspend fun getFeedCostReport(
        feedDao: FeedDao,
        stockDao: StockDao
    ): List<FeedCostRow> {
        val stocks = stockDao.getAllStockSync()
        val total = stocks.sumOf { it.totalStockValue }.coerceAtLeast(1.0)
        return stocks
            .filter { it.totalStockValue > 0 }
            .map { s ->
                FeedCostRow(
                    feedName = s.feedName,
                    category = s.feedCategory,
                    pricePerKg = s.lastPurchasePrice,
                    stockKg = s.currentStockKg,
                    totalValue = s.totalStockValue,
                    pctOfTotal = s.totalStockValue / total * 100
                )
            }
            .sortedByDescending { it.totalValue }
    }

    // ── Besin denge raporu ───────────────────────────────────
    suspend fun getNutrientReport(rationDao: RationDao): List<NutrientBalanceRow> {
        return rationDao.getAllSync().map { r ->
            // coveragePct tek değer, besin bazlı data RationItem'dan alınmalı
            // Burada ration genel ortalamasını kullanıyoruz
            val score = r.coveragePct.coerceIn(0.0, 100.0)
            NutrientBalanceRow(
                rationName = r.name,
                animalCategory = r.animalCategory,
                nelCoverage = r.coveragePct,    // gerçek uygulamada RationItem'dan gelir
                cpCoverage  = r.coveragePct,
                caCoverage  = r.coveragePct,
                pCoverage   = r.coveragePct,
                ndfPct      = 0.0,
                caPRatio    = 2.0,
                overallScore = score
            )
        }
    }

    // ── Karlılık analizi ────────────────────────────────────
    suspend fun getProfitabilityReport(rationDao: RationDao): List<ProfitabilityRow> {
        return rationDao.getAllSync()
            .filter { it.totalCostPerDay > 0 }
            .map { r ->
                val revenue = r.netProfitPerDay + r.totalCostPerDay
                val roi = if (r.totalCostPerDay > 0)
                    r.netProfitPerDay / r.totalCostPerDay * 100 else 0.0
                ProfitabilityRow(
                    rationName = r.name,
                    animalCount = r.animalCount,
                    rationCost = r.totalCostPerDay,
                    estimatedRevenue = revenue,
                    netProfit = r.netProfitPerDay,
                    roi = roi,
                    monthlyNet = r.netProfitPerDay * r.animalCount * 30
                )
            }.sortedByDescending { it.monthlyNet }
    }

    // ── Aylık trend ─────────────────────────────────────────
    fun getMonthlyTrend(rations: List<com.nutripulse.app.data.model.Ration>): List<MonthlyTrend> {
        val months = listOf("Oca","Şub","Mar","Nis","May","Haz","Tem","Ağu","Eyl","Eki","Kas","Ara")
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)

        return (0..5).map { offset ->
            val monthIdx = ((currentMonth - offset + 12) % 12)
            // Gerçek veriler hareket tablosundan alınmalı, şimdi örnek trend
            val base = rations.sumOf { it.totalCostPerDay }
            val factor = 1.0 - offset * 0.05
            MonthlyTrend(
                label = months[monthIdx],
                rationCost = base * factor,
                stockPurchase = base * factor * 1.1,
                estimatedRevenue = (base + rations.sumOf { it.netProfitPerDay }) * factor,
                netProfit = rations.sumOf { it.netProfitPerDay } * factor
            )
        }.reversed()
    }

    // ── En çok kullanılan yemler ─────────────────────────────
    suspend fun getTopFeedUsage(stockDao: StockDao): List<TopFeedUsage> {
        val stocks = stockDao.getAllStockSync()
        val totalCost = stocks.sumOf { it.totalStockValue }.coerceAtLeast(1.0)
        return stocks
            .filter { it.dailyUsageKg > 0 }
            .sortedByDescending { it.dailyUsageKg }
            .take(10)
            .map { s ->
                val monthly = s.dailyUsageKg * 30
                TopFeedUsage(
                    feedName = s.feedName,
                    category = s.feedCategory,
                    totalKgUsed = monthly,
                    totalCost = monthly * s.lastPurchasePrice,
                    pctOfBudget = s.totalStockValue / totalCost * 100
                )
            }
    }

    // ── Yardımcı: RationDao'ya getAllSync ekle ───────────────
    // Not: RationDao'ya aşağıdaki metot eklenmeli:
    // @Query("SELECT * FROM rations WHERE isActive=1 ORDER BY createdAt DESC")
    // suspend fun getAllSync(): List<Ration>
}