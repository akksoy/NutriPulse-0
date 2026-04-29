package com.nutripulse.app.data.solver.impl

import com.nutripulse.app.data.model.AnimalProfile
import com.nutripulse.app.data.model.AnimalSpecies
import com.nutripulse.app.data.model.FeedCategories

/**
 * Species-level optimizer defaults to keep one animal fix from breaking others.
 */
data class SpeciesOptimizationProfile(
    val key: String,
    val quotaByCategory: Map<String, Int>,
    val minCandidateCount: Int,
    val maxCandidateCount: Int,
    val caPRatioMin: Double,
    val caPRatioMax: Double,
    val wetRoughageMaxPct: Double,
    val rootCropMaxPct: Double,
    val starchMaxPct: Double,
    val sugarMaxPct: Double,
    val fatMaxPct: Double,
    val minFeedCountWarning: Int,
    val strictTolerancePct: Double,
    val balancedTolerancePct: Double,
    val lowCostTolerancePct: Double,
    val strictMaxFeedSharePct: Double,
    val balancedMaxFeedSharePct: Double,
    val lowCostMaxFeedSharePct: Double
) {
    enum class BalanceMode { LOW_COST, BALANCED, STRICT }

    fun toleranceFor(mode: BalanceMode): Double = when (mode) {
        BalanceMode.LOW_COST -> lowCostTolerancePct
        BalanceMode.BALANCED -> balancedTolerancePct
        BalanceMode.STRICT -> strictTolerancePct
    }

    fun maxFeedShareFor(mode: BalanceMode): Double = when (mode) {
        BalanceMode.LOW_COST -> lowCostMaxFeedSharePct
        BalanceMode.BALANCED -> balancedMaxFeedSharePct
        BalanceMode.STRICT -> strictMaxFeedSharePct
    }
}

object SpeciesOptimizationProfiles {

    fun forAnimal(animal: AnimalProfile): SpeciesOptimizationProfile = when (animal.species) {
        AnimalSpecies.SIGIR, AnimalSpecies.MANDA -> dairyLike()
        AnimalSpecies.KOYUN, AnimalSpecies.KECI -> smallRuminant()
        else -> generic()
    }

    private fun dairyLike() = SpeciesOptimizationProfile(
        key = "DAIRY",
        quotaByCategory = linkedMapOf(
            FeedCategories.ROUGHAGE_WET to 2,
            FeedCategories.ROUGHAGE_DRY to 2,
            FeedCategories.GRAIN to 2,
            FeedCategories.PROTEIN to 2,
            FeedCategories.BYPRODUCT to 1,
            FeedCategories.FAT to 1,
            FeedCategories.MINERAL to 2,
            FeedCategories.PREMIKS to 1,
            FeedCategories.VITAMIN to 1,
            FeedCategories.ADDITIVE to 0
        ),
        minCandidateCount = 8,
        maxCandidateCount = 14,
        caPRatioMin = 1.8,
        caPRatioMax = 2.5,
        wetRoughageMaxPct = 45.0,
        rootCropMaxPct = 4.0,
        starchMaxPct = 28.0,
        sugarMaxPct = 8.0,
        fatMaxPct = 6.5,
        minFeedCountWarning = 6,
        // ÇOK SIKI toleranslar - ultra hassas hedefler
        // Eski: 3/5/8 → Yeni: 2/3/5
        strictTolerancePct = 2.0,
        balancedTolerancePct = 3.0,
        lowCostTolerancePct = 5.0,
        strictMaxFeedSharePct = 12.0,
        balancedMaxFeedSharePct = 15.0,
        lowCostMaxFeedSharePct = 23.0
    )

    private fun smallRuminant() = SpeciesOptimizationProfile(
        key = "SMALL_RUMINANT",
        quotaByCategory = linkedMapOf(
            FeedCategories.ROUGHAGE_WET to 4,
            FeedCategories.ROUGHAGE_DRY to 5,
            FeedCategories.GRAIN to 4,
            FeedCategories.PROTEIN to 4,
            FeedCategories.BYPRODUCT to 3,
            FeedCategories.FAT to 1,
            FeedCategories.MINERAL to 3,
            FeedCategories.PREMIKS to 2,
            FeedCategories.VITAMIN to 1,
            FeedCategories.ADDITIVE to 1
        ),
        minCandidateCount = 20,
        maxCandidateCount = 30,
        caPRatioMin = 1.4,
        caPRatioMax = 2.6,
        wetRoughageMaxPct = 70.0,
        rootCropMaxPct = 10.0,
        starchMaxPct = 32.0,
        sugarMaxPct = 10.0,
        fatMaxPct = 7.0,
        minFeedCountWarning = 6,
        strictTolerancePct = 8.0,
        balancedTolerancePct = 11.0,
        lowCostTolerancePct = 17.0,
        strictMaxFeedSharePct = 16.0,
        balancedMaxFeedSharePct = 20.0,
        lowCostMaxFeedSharePct = 28.0
    )

    private fun poultry() = SpeciesOptimizationProfile(
        key = "POULTRY",
        quotaByCategory = linkedMapOf(
            FeedCategories.GRAIN to 6,
            FeedCategories.PROTEIN to 6,
            FeedCategories.BYPRODUCT to 3,
            FeedCategories.FAT to 2,
            FeedCategories.MINERAL to 3,
            FeedCategories.PREMIKS to 2,
            FeedCategories.VITAMIN to 1,
            FeedCategories.ADDITIVE to 2
        ),
        minCandidateCount = 18,
        maxCandidateCount = 28,
        caPRatioMin = 1.1,
        caPRatioMax = 2.2,
        wetRoughageMaxPct = 0.0,
        rootCropMaxPct = 0.0,
        starchMaxPct = 0.0,
        sugarMaxPct = 0.0,
        fatMaxPct = 0.0,
        minFeedCountWarning = 6,
        strictTolerancePct = 6.0,
        balancedTolerancePct = 9.0,
        lowCostTolerancePct = 14.0,
        strictMaxFeedSharePct = 18.0,
        balancedMaxFeedSharePct = 24.0,
        lowCostMaxFeedSharePct = 32.0
    )

    private fun horse() = SpeciesOptimizationProfile(
        key = "HORSE",
        quotaByCategory = linkedMapOf(
            FeedCategories.ROUGHAGE_WET to 4,
            FeedCategories.ROUGHAGE_DRY to 6,
            FeedCategories.GRAIN to 4,
            FeedCategories.PROTEIN to 3,
            FeedCategories.BYPRODUCT to 2,
            FeedCategories.MINERAL to 3,
            FeedCategories.PREMIKS to 1
        ),
        minCandidateCount = 18,
        maxCandidateCount = 28,
        caPRatioMin = 1.4,
        caPRatioMax = 2.6,
        wetRoughageMaxPct = 75.0,
        rootCropMaxPct = 10.0,
        starchMaxPct = 20.0,
        sugarMaxPct = 12.0,
        fatMaxPct = 8.0,
        minFeedCountWarning = 6,
        strictTolerancePct = 8.0,
        balancedTolerancePct = 11.0,
        lowCostTolerancePct = 16.0,
        strictMaxFeedSharePct = 16.0,
        balancedMaxFeedSharePct = 20.0,
        lowCostMaxFeedSharePct = 30.0
    )

    private fun aqua() = SpeciesOptimizationProfile(
        key = "AQUA",
        quotaByCategory = linkedMapOf(
            FeedCategories.AQUA to 6,
            FeedCategories.PROTEIN to 4,
            FeedCategories.FAT to 2,
            FeedCategories.MINERAL to 2,
            FeedCategories.PREMIKS to 2,
            FeedCategories.ADDITIVE to 2
        ),
        minCandidateCount = 12,
        maxCandidateCount = 20,
        caPRatioMin = 1.0,
        caPRatioMax = 2.5,
        wetRoughageMaxPct = 0.0,
        rootCropMaxPct = 0.0,
        starchMaxPct = 0.0,
        sugarMaxPct = 0.0,
        fatMaxPct = 0.0,
        minFeedCountWarning = 5,
        strictTolerancePct = 7.0,
        balancedTolerancePct = 10.0,
        lowCostTolerancePct = 15.0,
        strictMaxFeedSharePct = 20.0,
        balancedMaxFeedSharePct = 26.0,
        lowCostMaxFeedSharePct = 34.0
    )

    private fun rabbit() = SpeciesOptimizationProfile(
        key = "RABBIT",
        quotaByCategory = linkedMapOf(
            FeedCategories.ROUGHAGE_DRY to 4,
            FeedCategories.ROUGHAGE_WET to 1,
            FeedCategories.GRAIN to 3,
            FeedCategories.PROTEIN to 3,
            FeedCategories.BYPRODUCT to 2,
            FeedCategories.MINERAL to 2,
            FeedCategories.PREMIKS to 1,
            FeedCategories.VITAMIN to 1,
            FeedCategories.ADDITIVE to 1
        ),
        minCandidateCount = 10,
        maxCandidateCount = 18,
        caPRatioMin = 1.4,
        caPRatioMax = 2.2,
        wetRoughageMaxPct = 20.0,
        rootCropMaxPct = 8.0,
        starchMaxPct = 20.0,
        sugarMaxPct = 10.0,
        fatMaxPct = 5.0,
        minFeedCountWarning = 5,
        strictTolerancePct = 7.0,
        balancedTolerancePct = 10.0,
        lowCostTolerancePct = 15.0,
        strictMaxFeedSharePct = 14.0,
        balancedMaxFeedSharePct = 20.0,
        lowCostMaxFeedSharePct = 28.0
    )

    private fun generic() = SpeciesOptimizationProfile(
        key = "GENERIC",
        quotaByCategory = linkedMapOf(
            FeedCategories.ROUGHAGE_WET to 4,
            FeedCategories.ROUGHAGE_DRY to 4,
            FeedCategories.GRAIN to 4,
            FeedCategories.PROTEIN to 4,
            FeedCategories.BYPRODUCT to 2,
            FeedCategories.FAT to 2,
            FeedCategories.MINERAL to 3,
            FeedCategories.PREMIKS to 1,
            FeedCategories.VITAMIN to 1,
            FeedCategories.ADDITIVE to 1
        ),
        minCandidateCount = 18,
        maxCandidateCount = 28,
        caPRatioMin = 1.4,
        caPRatioMax = 2.8,
        wetRoughageMaxPct = 70.0,
        rootCropMaxPct = 10.0,
        starchMaxPct = 0.0,
        sugarMaxPct = 0.0,
        fatMaxPct = 0.0,
        minFeedCountWarning = 6,
        strictTolerancePct = 8.0,
        balancedTolerancePct = 12.0,
        lowCostTolerancePct = 18.0,
        strictMaxFeedSharePct = 16.0,
        balancedMaxFeedSharePct = 22.0,
        lowCostMaxFeedSharePct = 30.0
    )
}