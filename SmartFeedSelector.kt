package com.nutripulse.app.data.solver

import com.nutripulse.app.data.FeedPriceDefaults
import com.nutripulse.app.data.model.AnimalProfile
import com.nutripulse.app.data.model.AnimalSpecies
import com.nutripulse.app.data.model.Feed
import com.nutripulse.app.data.model.FeedCategories
import kotlin.math.max

/**
 * Brill benzeri yem secim katmani:
 * - Birim sapmalarini normalize eder
 * - Gecersiz yemleri filtreler
 * - Protein/enerji/fiyat/risk/istah skoruyla aday havuz olusturur
 * - Kaba-konsantre oranini secim asamasinda korur
 * - Besin acigina gore kategori temsili guclendirir
 */
object SmartFeedSelector {

// Hayvan türüne göre uygun yemler (sadece bu yemler gösterilecek)
    private val speciesAllowedCategories = mapOf(
        // SÜT INEĞİ - Tüm yemler uygun
        AnimalSpecies.SIGIR to setOf(
            FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY,
            FeedCategories.GRAIN, FeedCategories.PROTEIN,
            FeedCategories.BYPRODUCT, FeedCategories.FAT,
            FeedCategories.MINERAL, FeedCategories.VITAMIN,
            FeedCategories.PREMIKS, FeedCategories.ADDITIVE
        ),
        // MANDA - Süt ineğine benzer
        AnimalSpecies.MANDA to setOf(
            FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY,
            FeedCategories.GRAIN, FeedCategories.PROTEIN,
            FeedCategories.BYPRODUCT, FeedCategories.FAT,
            FeedCategories.MINERAL, FeedCategories.VITAMIN,
            FeedCategories.PREMIKS, FeedCategories.ADDITIVE
        ),
        // KOYUN - Koyun özel yemler
        AnimalSpecies.KOYUN to setOf(
            FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY,
            FeedCategories.GRAIN, FeedCategories.PROTEIN,
            FeedCategories.BYPRODUCT, FeedCategories.FAT,
            FeedCategories.MINERAL, FeedCategories.VITAMIN,
            FeedCategories.PREMIKS, FeedCategories.ADDITIVE
        ),
        // KEÇİ - Keçi özel yemler
        AnimalSpecies.KECI to setOf(
            FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY,
            FeedCategories.GRAIN, FeedCategories.PROTEIN,
            FeedCategories.BYPRODUCT, FeedCategories.FAT,
            FeedCategories.MINERAL, FeedCategories.VITAMIN,
            FeedCategories.PREMIKS, FeedCategories.ADDITIVE
        ),
        // KANATLI - Kümes hayvanları (tane yem ağırlıklı)
        AnimalSpecies.KANATLI to setOf(
            FeedCategories.GRAIN, FeedCategories.PROTEIN,
            FeedCategories.BYPRODUCT, FeedCategories.FAT,
            FeedCategories.MINERAL, FeedCategories.VITAMIN,
            FeedCategories.PREMIKS, FeedCategories.ADDITIVE
        ),
        // AT - At yemi
        AnimalSpecies.AT to setOf(
            FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY,
            FeedCategories.GRAIN, FeedCategories.PROTEIN,
            FeedCategories.BYPRODUCT, FeedCategories.FAT,
            FeedCategories.MINERAL, FeedCategories.VITAMIN,
            FeedCategories.PREMIKS, FeedCategories.ADDITIVE
        )
    )

    // Hayvan türüne göre yem ismi filtreleme (uygun olmayan yemler hariç tutulur)
    private val speciesExcludedFeedNames = mapOf(
        AnimalSpecies.KANATLI to setOf("Broiler", "Yemlik", "Alabalik", "Levrek", "Cipura", "Bezelye Dane"),
        AnimalSpecies.KOYUN to setOf("Broiler", "Yemlik", "Alabalik", "Levrek", "Cipura", "Bezelye Dane", "Muz Kuru"),
        AnimalSpecies.KECI to setOf("Broiler", "Yemlik", "Alabalik", "Levrek", "Cipura"),
        AnimalSpecies.AT to setOf("Broiler", "Yemlik", "Alabalik", "Levrek", "Cipura", "Bezelye Dane")
    )

    // Türkiye'de en çok kullanılan yemler (kategori -> isim listesi)
    // NOT: Veritabanındaki gerçek isimler kullanılmalıdır (Türkiye fabrika standartları)
    private val popularFeedsByCategory = mapOf(
        // KABA YEMLER - SULU
        FeedCategories.ROUGHAGE_WET to listOf("Misir Silaji", "Yonca Silaji", "Sorgum Silaji", "Tritikale Silaji", "Arpa Silaji", "Bugday Silaji"),
        // KABA YEMLER - KURU
        FeedCategories.ROUGHAGE_DRY to listOf("Yonca Kuru Otu Kalite1", "Yonca Kuru Otu Kalite2", "Cayir Kuru Otu", "Bugday Saman", "Arpa Saman", "Fig Otu"),
        // TANE YEMLERİ
        FeedCategories.GRAIN to listOf("Misir Dane", "Misir Kirmasi", "Bugday", "Arpa", "Yulaf", "Sorgum Dane"),
        // PROTEİN YEMLERİ
        FeedCategories.PROTEIN to listOf("Soya Kuspesi 44", "Soya Kuspesi 48", "Aycicek Kuspesi 36", "Pamuk Tohumu Kuspesi", "Kanola Kuspesi", "Kan Unu"),
        // YAN ÜRÜNLER
        FeedCategories.BYPRODUCT to listOf("Misir DDG", "Bira Posasi Kuru", "Melas Seker Pancari", "Seker Pancari Posasi Kuru", "Soya Kabugu", "Yuksek Niyastali Bugday Kepegi"),
        // YAĞLAR
        FeedCategories.FAT to listOf("Aycicek Yagi", "Misir Yagi", "Soya Yagi"),
        // MİNERALLER
        FeedCategories.MINERAL to listOf("DCP", "Kirec Tasi Unu", "Mermer Tozu", "Sodyum Bikarbonat", "Magnezyum Oksit", "Sodyum Klorur Tuz"),
        // VİTAMİNLER
        FeedCategories.VITAMIN to listOf("A Vitamini 1000", "D3 Vitamini 500", "E Vitamini 50", "B1 Tiamin"),
        // PREMİKSLER
        FeedCategories.PREMIKS to listOf("Sut Inegi Premiksi", "Kuru Inek Premiksi", "Gecis Donemi Premiksi", "Sut Inegi Mineral Blogu"),
        // KATKI MADDELERİ
        FeedCategories.ADDITIVE to listOf("Toksin Baglayici", "Besleyici Maya"),
        FeedCategories.AQUA to listOf()
    )

    // Türkiye'de kullanılmayan yemler (filtrelenecek)
    private val nonTurkeyFeeds = setOf(
        // Su ürünleri (Türkiye'de süt ineği yemi için kullanılmaz)
        "Alabalik", "Levrek", "Cipura", "Sazan", "Yusuf", "Alabalik",
        // Egzotik tahıllar
        "Kinoa",
        // Nadir kullanılan mineraller (tek başına kullanılmaz)
        "Selenyum Kaynagi", "Organik Selenyum", "Organik Cinko",
        "Cinkosulfat", "Mangan Sulfat", "Bakir Sulfat", "Demir Sulfat"
    )

    // Yem Türkiye'de kullanılıyor mu kontrolü
    fun isTurkeyFeed(feed: Feed): Boolean {
        if (feed.category == FeedCategories.AQUA) return false  // Su ürünleri yemleri yok
        return !nonTurkeyFeeds.any { feed.name.contains(it, ignoreCase = true) }
    }

    // Hayvan türüne göre yem uygun mu kontrolü
    fun isSpeciesCompatible(feed: Feed, species: String): Boolean {
        val allowedCats = speciesAllowedCategories[species]
        if (allowedCats == null || allowedCats.isEmpty()) {
            // Bilinmeyen tür için sadece AQUA'yı hariç tut
            return feed.category != FeedCategories.AQUA
        }
        if (feed.category !in allowedCats) return false
        
        // Tür bazlı yem ismi kontrolü
        val excludedNames = speciesExcludedFeedNames[species] ?: emptySet()
        if (excludedNames.any { feed.name.contains(it, ignoreCase = true) }) return false
        
        return true
    }

    data class SelectionConfig(
        val limit: Int,
        val attempt: Int,
        val allowedCategories: Set<String>,
        val requiredCategories: Set<String>,
        val categoryCaps: Map<String, Int>
    )

    private data class ScoredFeed(
        val original: Feed,
        val normalized: Feed,
        val score: Double,
        val energyScore: Double,
        val proteinScore: Double,
        val priceScore: Double,
        val riskScore: Double,
        val palatabilityScore: Double
    )

    fun buildCandidatePool(
        animal: AnimalProfile,
        allFeeds: List<Feed>,
        config: SelectionConfig
    ): List<Feed> {
        if (allFeeds.isEmpty() || config.limit <= 0) return emptyList()

        val normalized = allFeeds
            .map { original -> original to normalizeFeed(original) }
            .filter { (_, normalizedFeed) -> normalizedFeed.category in config.allowedCategories }

        val valid = normalized.filter { (original, normalizedFeed) -> 
            isValidFeed(normalizedFeed) && 
            (config.categoryCaps[normalizedFeed.category] ?: 0) > 0 &&
            isTurkeyFeed(original) &&  // Türkiye'de kullanılmayan yemleri filtrele
            isSpeciesCompatible(original, animal.species)  // Hayvan türüne uygun yemleri filtrele
        }
        if (valid.isEmpty()) return emptyList()

        // Türkiye fabrikası için en çok kullanılan yemler (öncelik sırası)
        // NOT: Veritabanındaki gerçek isimler (Türkiye fabrika standartları)
        val turkeyFactoryFeeds = listOf(
            // TANE YEMLERİ (Enerji kaynağı)
            "Misir Dane", "Misir Kirmasi", "Bugday", "Arpa", "Yulaf",
            // PROTEİN YEMLERİ
            "Soya Kuspesi 44", "Soya Kuspesi 48", "Aycicek Kuspesi 36", "Pamuk Tohumu Kuspesi", "Kanola Kuspesi",
            // YAN ÜRÜNLER (Fabrika için en önemli)
            "Misir DDG", "DDGS Misir", "Misir Gluten Yemi", "Misir Gluteni",
            "Soya Kabugu", "Bira Posasi Kuru", "Melas Seker Pancari",
            // KABA YEMLER
            "Misir Silaji", "Yonca Silaji", "Yonca Kuru Otu Kalite1",
            // MİNERALLER
            "DCP", "Kirec Tasi Unu", "Mermer Tozu", "Sodyum Klorur Tuz", "Sodyum Bikarbonat", "Magnezyum Oksit",
            // PREMİKSLER
            "Sut Inegi Premiksi", "Sut Inegi Mineral Blogu"
        )

        // Kategori bazında seçim - fabrika öncelikli
        val feedsByCategory = valid.groupBy { it.second.category }
        val selectedFeeds = mutableListOf<Feed>()
        val perCategoryLimit = 6

        for ((category, feeds) in feedsByCategory) {
            val popularNames = popularFeedsByCategory[category] ?: emptyList()
            val scoredWithScore = feeds.map { (original, feed) ->
                // Fabrika yemi için en çok kullanılan yemlere +2 puan
                val factoryBonus = if (turkeyFactoryFeeds.any { 
                    feed.name.equals(it, ignoreCase = true) || feed.name.contains(it, ignoreCase = true)
                }) 2 else 0
                val popularity = if (popularNames.any { it.equals(feed.name, ignoreCase = true) }) 1 else 0
                val score = calculateFeedScore(feed, animal)
                Triple(original, popularity + factoryBonus, score)
            }
            val sorted = scoredWithScore.sortedWith(
                compareByDescending<Triple<Feed, Int, Double>> { it.second }
                    .thenByDescending { it.third }
            )
            selectedFeeds.addAll(sorted.take(perCategoryLimit).map { it.first })
        }

        // Toplam limitten fazlaysa kırp
        return selectedFeeds.distinct().take(config.limit)
    }

    private fun calculateFeedScore(feed: Feed, animal: AnimalProfile): Double {
        val energy = max(feed.nel, feed.me * 0.62)
        val protein = feed.cp + feed.lys * 3.0 + feed.met * 3.0
        val price = if (feed.pricePerKg > 0) 1.0 / feed.pricePerKg else 0.0
        val risk = 1.0 - riskPenalty(feed, animal.species)
        val palatability = palatability(feed)

        val energyNorm = normalize01(energy, 5.0, 12.0)
        val proteinNorm = normalize01(protein, 10.0, 45.0)
        val priceNorm = normalize01(price, 0.05, 0.5)

        return energyNorm * 0.30 + proteinNorm * 0.30 + priceNorm * 0.15 + risk * 0.15 + palatability * 0.10
    }

    private fun normalizeFeed(feed: Feed): Feed {
        fun pct(value: Double): Double = when {
            value <= 0.0 -> 0.0
            value in 0.0..1.0 -> value * 100.0
            else -> value
        }

        val dm = when {
            feed.dm in 0.0..1.0 -> feed.dm * 100.0
            else -> feed.dm
        }

        val me = when {
            feed.me > 0.0 -> feed.me
            feed.nel > 0.0 -> feed.nel / 0.62
            else -> 0.0
        }

        val nel = when {
            feed.nel > 0.0 -> feed.nel
            feed.me > 0.0 -> feed.me * 0.62
            else -> 0.0
        }

        return feed.copy(
            dm = dm,
            me = me,
            nel = nel,
            cp = pct(feed.cp),
            rdp = pct(feed.rdp),
            rup = pct(feed.rup),
            ndf = pct(feed.ndf),
            adf = pct(feed.adf),
            adl = pct(feed.adl),
            fat = pct(feed.fat),
            starch = pct(feed.starch),
            sugar = pct(feed.sugar),
            ash = pct(feed.ash),
            ca = pct(feed.ca),
            p = pct(feed.p),
            mg = pct(feed.mg),
            na = pct(feed.na),
            k = pct(feed.k),
            s = pct(feed.s),
            lys = pct(feed.lys),
            met = pct(feed.met),
            thr = pct(feed.thr),
            trp = pct(feed.trp),
            pricePerKg = feed.pricePerKg.coerceAtLeast(0.0)
        )
    }

    private fun isValidFeed(feed: Feed): Boolean {
        if (feed.name.isBlank()) return false
        if (feed.category !in FeedCategories.ALL) return false
        if (feed.dm !in 5.0..100.0) return false

        val hasMacroEnergy = energyDensity(feed) > 1.5
        val hasProtein = feed.cp > 2.0
        val hasFiber = feed.ndf > 5.0
        val hasMineral = feed.ca + feed.p + feed.mg > 0.2

        return when (feed.category) {
            FeedCategories.MINERAL,
            FeedCategories.PREMIKS,
            FeedCategories.VITAMIN,
            FeedCategories.ADDITIVE -> hasMineral || feed.pricePerKg > 0.0
            else -> hasMacroEnergy || hasProtein || hasFiber
        }
    }

    private fun energyDensity(feed: Feed): Double = max(feed.nel, feed.me * 0.62)

    private fun proteinDensity(feed: Feed): Double = feed.cp + feed.lys * 3.0 + feed.met * 3.0

    private fun dmCost(feed: Feed): Double {
        if (feed.dm <= 0.0) return 999.0
        return FeedPriceDefaults.getPricePerKgDm(feed)
    }

    private fun riskPenalty(feed: Feed, species: String): Double {
        var risk = 0.0
        val lowerNotes = feed.notes.lowercase()

        if (species in setOf(AnimalSpecies.SIGIR, AnimalSpecies.MANDA, AnimalSpecies.KOYUN, AnimalSpecies.KECI)) {
            if (feed.starch > 42.0) risk += (feed.starch - 42.0) * 0.01
            if (feed.fat > 8.0) risk += (feed.fat - 8.0) * 0.02
            if (feed.ndf < 14.0 && feed.category != FeedCategories.MINERAL) risk += (14.0 - feed.ndf) * 0.015
        }

        if (feed.s > 0.45) risk += (feed.s - 0.45) * 0.08
        if (feed.ash > 16.0) risk += (feed.ash - 16.0) * 0.01

        if ("kuf" in lowerNotes || "mycotoxin" in lowerNotes) risk += 0.30
        if ("dikkat" in lowerNotes || "risk" in lowerNotes) risk += 0.12
        if (feed.category == FeedCategories.ADDITIVE && feed.maxDailyKg <= 0.0 && feed.maxDmPct <= 0.0) risk += 0.10

        return risk.coerceIn(0.0, 0.95)
    }

    private fun palatability(feed: Feed): Double {
        val lowerNotes = feed.notes.lowercase()
        var score = 0.55

        if (feed.sugar in 3.0..8.5) score += 0.18
        if (feed.ndf in 24.0..48.0) score += 0.10
        if (feed.fat in 2.0..6.0) score += 0.08

        if ("lezzet" in lowerNotes || "palatable" in lowerNotes) score += 0.12
        if ("aci" in lowerNotes || "toz" in lowerNotes || "dusty" in lowerNotes) score -= 0.15

        return score.coerceIn(0.05, 1.0)
    }

    private fun forageShare(pool: List<ScoredFeed>): Double {
        val forage = pool.filter { it.normalized.category in setOf(FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY) }
            .sumOf { it.score }
        val concentrate = pool.filter { it.normalized.category !in setOf(FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY) }
            .sumOf { it.score }
        val total = forage + concentrate
        if (total <= 1e-6) return 0.0
        return forage / total
    }

    private fun forageTarget(species: String): Pair<Double, Double> = when (species) {
        AnimalSpecies.SIGIR,
        AnimalSpecies.MANDA -> 0.35 to 0.65  // Daha esnek kaba yem oranı

        AnimalSpecies.KOYUN,
        AnimalSpecies.KECI -> 0.40 to 0.70

        else -> 0.35 to 0.65
    }

    private fun enforceForageConcentrateRatio(
        pool: MutableList<ScoredFeed>,
        ranked: List<ScoredFeed>,
        animal: AnimalProfile,
        categoryCaps: Map<String, Int>,
        limit: Int
    ) {
        val (minForage, maxForage) = forageTarget(animal.species)
        if (pool.isEmpty()) return

        repeat(10) {
            val share = forageShare(pool)
            if (share in minForage..maxForage) return

            if (share < minForage) {
                val replaceOut = pool
                    .filter { it.normalized.category !in setOf(FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY) }
                    .minByOrNull { it.score } ?: return

                val replaceIn = ranked.firstOrNull {
                    it.normalized.category in setOf(FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY) &&
                        pool.none { selected -> selected.original.id == it.original.id }
                } ?: return

                pool.remove(replaceOut)
                pool.add(replaceIn)
            } else {
                val replaceOut = pool
                    .filter { it.normalized.category in setOf(FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY) }
                    .minByOrNull { it.score } ?: return

                val replaceIn = ranked.firstOrNull {
                    it.normalized.category !in setOf(FeedCategories.ROUGHAGE_WET, FeedCategories.ROUGHAGE_DRY) &&
                        pool.none { selected -> selected.original.id == it.original.id }
                } ?: return

                pool.remove(replaceOut)
                pool.add(replaceIn)
            }
        }
        
        rebalanceCategoryCaps(pool, ranked, categoryCaps, limit)
    }
    
    private fun rebalanceCategoryCaps(
        pool: MutableList<ScoredFeed>,
        ranked: List<ScoredFeed>,
        categoryCaps: Map<String, Int>,
        limit: Int
    ) {
        for ((category, maxCount) in categoryCaps) {
            val currentCount = pool.count { it.normalized.category == category }
            
            while (currentCount > maxCount && maxCount > 0) {
                val toRemove = pool.filter { it.normalized.category == category }
                    .minByOrNull { it.score } ?: break
                pool.remove(toRemove)
            }
            
            while (pool.count { it.normalized.category == category } < maxCount && pool.size < limit) {
                val toAdd = ranked.firstOrNull {
                    it.normalized.category == category &&
                    pool.none { selected -> selected.original.id == it.original.id }
                } ?: break
                pool.add(toAdd)
            }
        }
    }

    private fun applyDeficiencyBoost(
        pool: MutableList<ScoredFeed>,
        ranked: List<ScoredFeed>,
        animal: AnimalProfile,
        requiredCategories: Set<String>,
        categoryCaps: Map<String, Int>
    ) {
        if (pool.isEmpty()) return

        fun avg(selector: (ScoredFeed) -> Double): Double = pool.map(selector).average().takeIf { it.isFinite() } ?: 0.0

        val cpAvg = avg { it.normalized.cp }
        val energyAvg = avg { energyDensity(it.normalized) }
        val mineralAvg = avg { it.normalized.ca + it.normalized.p + it.normalized.mg }

        val reqCpPct = if (animal.reqDmKg > 0 && animal.reqCpG > 0) {
            animal.reqCpG / (animal.reqDmKg * 10)
        } else {
            when (animal.species) {
                AnimalSpecies.SIGIR, AnimalSpecies.MANDA -> 17.0
                else -> 15.0
            }
        }

        val reqNelPerKg = if (animal.reqDmKg > 0 && animal.reqNelMj > 0) {
            animal.reqNelMj / animal.reqDmKg
        } else {
            when (animal.species) {
                AnimalSpecies.SIGIR, AnimalSpecies.MANDA -> 7.2
                else -> 6.5
            }
        }

        val needsProteinBoost = cpAvg < reqCpPct * 0.85
        val needsEnergyBoost = energyAvg < reqNelPerKg * 0.85
        val needsMineralBoost = mineralAvg < 2.0
        
        fun inject(category: String) {
            val cap = categoryCaps[category] ?: return
            if (pool.count { it.normalized.category == category } >= cap) return
            
            val candidate = ranked.firstOrNull {
                it.normalized.category == category && pool.none { selected -> selected.original.id == it.original.id }
            } ?: return

            val removable = pool
                .filter { it.normalized.category !in requiredCategories }
                .minByOrNull { it.score } ?: return

            pool.remove(removable)
            pool.add(candidate)
        }
        
        fun injectBalancedMineral() {
            val cap = categoryCaps[FeedCategories.MINERAL] ?: return
            if (pool.count { it.normalized.category == FeedCategories.MINERAL } >= cap) return
            
            val candidate = ranked.firstOrNull {
                it.normalized.category == FeedCategories.MINERAL &&
                it.normalized.ca < 30.0 &&
                pool.none { selected -> selected.original.id == it.original.id }
            } ?: ranked.firstOrNull {
                it.normalized.category == FeedCategories.MINERAL &&
                pool.none { selected -> selected.original.id == it.original.id }
            } ?: return

            val removable = pool
                .filter { it.normalized.category !in requiredCategories && 
                         it.normalized.category != FeedCategories.MINERAL }
                .minByOrNull { it.score } ?: return

            pool.remove(removable)
            pool.add(candidate)
        }

        if (needsProteinBoost) inject(FeedCategories.PROTEIN)
        if (needsEnergyBoost) inject(FeedCategories.GRAIN)
        if (needsMineralBoost) injectBalancedMineral()
    }

    private fun normalize01(value: Double, minValue: Double, maxValue: Double): Double {
        if (!value.isFinite()) return 0.0
        val span = max(1e-9, maxValue - minValue)
        return ((value - minValue) / span).coerceIn(0.0, 1.0)
    }
}