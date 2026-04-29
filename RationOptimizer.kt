package com.nutripulse.app.data.solver.impl

import com.nutripulse.app.data.FeedPriceDefaults
import com.nutripulse.app.data.NrcCalculator
import com.nutripulse.app.data.model.AnimalProfile
import com.nutripulse.app.data.model.AnimalSpecies
import com.nutripulse.app.data.model.Feed
import com.nutripulse.app.data.model.FeedCategories
import com.nutripulse.app.data.model.RationItem
import com.nutripulse.app.data.solver.RationDecisionEngine
import com.nutripulse.app.data.solver.RationDecisionEngine.ProblemType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * NutriPulse — Rasyon Optimizasyon Köprüsü (ORİGİNAL SÜRÜM)
 *
 * Karar değişkenleri : x[j] = kg KM / gün  (yem j)
 * Amaç               : min Σ cost[j] * x[j]   (TL/gün)
 *
 * Birimler:
 *   NEL, ME  : MJ/gün   →  feed.nel (MJ/kg KM) × x (kg KM)
 *   CP,Ca,P… : g/gün    →  feed.cp (% KM) × 10 (g/kg KM) × x (kg KM)
 *   NDF      : % KM     →  doğrusallaştırılmış eşitsizlik
 *   Yem max  : kg KM/gün
 *
 * Tüm >= kısıtları negatif RHS ile SimplexSolver'a iletilir;
 * solver surplus(-1) + artificial(+1) ile doğru çözer.
 *
 * Yem sayısı sınırlaması: Türkiye fabrika standartlarına göre
 * - TMR: maks 8-12 yem
 * - Fabrika karma yemi: maks 6-10 yem
 */
object RationOptimizer {

    private const val MAX_FEEDS_TMR = 12
    private const val MAX_FEEDS_FACTORY = 10

    data class OptimizationInput(
        val animal: AnimalProfile,
        val feeds: List<Feed>,
        val milkPrice: Double = 18.0,
        val customNdfMin: Double = 0.0,
        val customNdfMax: Double = 0.0,
        val customCpMaxPct: Double = 0.0,
        val customRoughageMinPct: Double = 0.0,
        val rationMode: String = "TMR", // "TMR" veya "FABRIKA"
        val customStarchMaxPct: Double = 0.0,
        val customSugarMaxPct: Double = 0.0,
        val customFatMaxPct: Double = 0.0,
        val customNfcMaxPct: Double = 0.0,
        val customDcadMin: Double = 0.0,
        val customPeNdfMinPct: Double = 0.0,
        val nutrientTolerancePct: Double = 0.0,
        val maxFeedSharePct: Double = 0.0,
        val balanceMode: SpeciesOptimizationProfile.BalanceMode = SpeciesOptimizationProfile.BalanceMode.BALANCED,
        val relaxPass: Int = 0,
        val iterativePass: Int = 0,
        val dmTargetOverrideKg: Double = 0.0
    )

    data class ManualFeedInput(
        val feed: Feed,
        val amountKg: Double
    )

    data class ManualInput(
        val animal: AnimalProfile,
        val feeds: List<ManualFeedInput>,
        val milkPrice: Double = 18.0
    )

    data class NutrientAnalysisRow(
        val name: String,
        val target: Double,
        val actual: Double,
        val deviation: Double,
        val shadow: Double,
        val unit: String,
        val status: String
    )

    data class RationResult(
        val status: String,
        val rationItems: List<RationItem>,
        val nutrient: NutrientActual,
        val shadow: List<ShadowRow>,
        val yield: YieldEstimate,
        val warnings: List<String>,
        val message: String,
        val analysisRows: List<NutrientAnalysisRow> = emptyList(),
        val smartRecommendations: List<String> = emptyList(),
        val iterationCount: Int = 0
    )

    data class NutrientActual(
        val dmKg: Double, val dmTarget: Double,
        val nelMj: Double, val nelTarget: Double,
        val meMj: Double, val meTarget: Double,
        val cpG: Double, val cpTarget: Double,
        val rdpG: Double, val rdpTarget: Double,
        val rupG: Double, val rupTarget: Double,
        val ndfPct: Double, val ndfMin: Double,
        val adfPct: Double,
        val caG: Double, val caTarget: Double,
        val pG: Double, val pTarget: Double,
        val mgG: Double, val mgTarget: Double,
        val naG: Double, val naTarget: Double,
        val kG: Double, val kTarget: Double,
        val lysG: Double, val lysTarget: Double,
        val metG: Double, val metTarget: Double,
        val totalCost: Double,
        val caPRatio: Double
    )

    data class ShadowRow(val name: String, val price: Double, val unit: String, val note: String)

    data class YieldEstimate(
        val coveragePct: Double,
        val limitingNutrient: String,
        val estMilkL: Double,
        val estGainG: Double,
        val milkRevenue: Double,
        val rationCost: Double,
        val netProfit: Double,
        val herdCost: Double,
        val herdMonthNet: Double
    )

    fun resolveAnimalRequirements(animal: AnimalProfile): AnimalProfile {
        val n = NrcCalculator.calculate(animal)
        return animal.copy(
            reqDmKg = n.dmKg,
            reqMeMj = n.meMj,
            reqNelMj = n.nelMj,
            reqNemMj = n.nemMj,
            reqNegMj = n.negMj,
            reqCpG = n.cpG,
            reqRdpG = n.rdpG,
            reqRupG = n.rupG,
            reqNdfPct = n.ndfPct,
            reqCaG = n.caG,
            reqPG = n.pG,
            reqMgG = n.mgG,
            reqNaG = n.naG,
            reqKG = n.kG,
            reqLysG = n.lysG,
            reqMetG = n.metG,
            reqThrG = n.thrG,
            reqTrpG = n.trpG,
            reqSG = n.sG
        )
    }

// TODO: optimize fonksiyonu geçici olarak dummy dönüş ile sadeleştirildi. Gerçek işlev tekrar eklenecek.
fun optimize(inp: OptimizationInput): RationResult {
    return RationResult(
        status = "DUMMY",
        rationItems = emptyList(),
        nutrient = NutrientActual(
            dmKg = 0.0, dmTarget = 0.0,
            nelMj = 0.0, nelTarget = 0.0,
            meMj = 0.0, meTarget = 0.0,
            cpG = 0.0, cpTarget = 0.0,
            rdpG = 0.0, rdpTarget = 0.0,
            rupG = 0.0, rupTarget = 0.0,
            ndfPct = 0.0, ndfMin = 0.0,
            adfPct = 0.0,
            caG = 0.0, caTarget = 0.0,
            pG = 0.0, pTarget = 0.0,
            mgG = 0.0, mgTarget = 0.0,
            naG = 0.0, naTarget = 0.0,
            kG = 0.0, kTarget = 0.0,
            lysG = 0.0, lysTarget = 0.0,
            metG = 0.0, metTarget = 0.0,
            totalCost = 0.0,
            caPRatio = 0.0
        ),
        shadow = emptyList(),
        yield = YieldEstimate(
            coveragePct = 0.0,
            limitingNutrient = "",
            estMilkL = 0.0,
            estGainG = 0.0,
            milkRevenue = 0.0,
            rationCost = 0.0,
            netProfit = 0.0,
            herdCost = 0.0,
            herdMonthNet = 0.0
        ),
        warnings = emptyList(),
        message = "Geçici dönüş: optimize fonksiyonu eksik.",
        analysisRows = emptyList(),
        smartRecommendations = emptyList(),
        iterationCount = 0
    )
}

fun evaluateManual(inp: ManualInput): RationResult {
        val animal = resolveAnimalRequirements(inp.animal)
        val used = inp.feeds.filter { it.amountKg > 0 && it.feed.dm > 0 }
        if (used.isEmpty()) return error("Manuel hesap icin miktar girilmis yem yok")

        val dmT = max(1.0, animal.reqDmKg)
        val nelT = if (animal.reqNelMj > 0.1) animal.reqNelMj else dmT * 6.2
        val meT = if (animal.reqMeMj > 0.1) animal.reqMeMj else nelT / 0.62
        val cpT = if (animal.reqCpG > 0.1) animal.reqCpG else dmT * 160.0
        val caT = if (animal.reqCaG > 0.1) animal.reqCaG else dmT * 4.5
        val pT = if (animal.reqPG > 0.1) animal.reqPG else dmT * 2.8
        // Mg fallback değeri düzeltildi - NRC standardına uygun
        val mgT = if (animal.reqMgG > 0.1) animal.reqMgG else dmT * 1.8

        val items = used.map {
            val dm = it.amountKg * (it.feed.dm / 100.0)
            val dmCost = if (it.feed.pricePerKg > 0) it.feed.pricePerKg / (it.feed.dm / 100.0) else 0.0
            RationItem(
                feedId = it.feed.id,
                feedName = it.feed.name,
                feedCategory = it.feed.category,
                amountKg = r2(it.amountKg),
                amountDmKg = r2(dm),
                dmPct = 0.0,
                costPerDay = r2(dm * dmCost),
                pricePerKg = it.feed.pricePerKg
            )
        }

        val totalDm = items.sumOf { it.amountDmKg }.coerceAtLeast(1e-6)
        val feeds = used.map { it.feed }
        val x = used.map { it.amountKg * (it.feed.dm / 100.0) }

        fun nutr(get: (Feed) -> Double): Double = feeds.indices.sumOf { i -> x[i] * get(feeds[i]) }
        fun nutrG(get: (Feed) -> Double): Double = nutr(get) * 10.0

        val actNel = nutr { it.nel }
        val actMe = nutr { if (it.me > 0) it.me else (it.nel / 0.62) }
        val actCp = nutrG { it.cp }
        val actRdp = nutrG { it.rdp }
        val actRup = nutrG { it.rup }
        val actNdf = nutr { it.ndf } / totalDm
        val actAdf = nutr { it.adf } / totalDm
        val actCa = nutrG { it.ca }
        val actP = nutrG { it.p }
        val actMg = nutrG { it.mg }
        val actNa = nutrG { it.na }
        val actK = nutrG { it.k }
        val actLys = nutrG { it.lys }
        val actMet = nutrG { it.met }
        val totalCost = items.sumOf { it.costPerDay }

        val nutrient = NutrientActual(
            dmKg = r2(totalDm), dmTarget = r2(dmT),
            nelMj = r2(actNel), nelTarget = r2(nelT),
            meMj = r2(actMe), meTarget = r2(meT),
            cpG = r1(actCp), cpTarget = r1(cpT),
            rdpG = r1(actRdp), rdpTarget = r1(animal.reqRdpG),
            rupG = r1(actRup), rupTarget = r1(animal.reqRupG),
            ndfPct = r2(actNdf), ndfMin = r2(animal.reqNdfPct),
            adfPct = r2(actAdf),
            caG = r1(actCa), caTarget = r1(caT),
            pG = r1(actP), pTarget = r1(pT),
            mgG = r1(actMg), mgTarget = r1(mgT),
            naG = r1(actNa), naTarget = r1(animal.reqNaG),
            kG = r1(actK), kTarget = r1(animal.reqKG),
            lysG = r1(actLys), lysTarget = r1(animal.reqLysG),
            metG = r1(actMet), metTarget = r1(animal.reqMetG),
            totalCost = r2(totalCost),
            caPRatio = if (actP > 0) r2(actCa / actP) else 0.0
        )

        val cov = listOf(
            if (nelT > 0) actNel / nelT else 1.0,
            if (meT > 0) actMe / meT else 1.0,
            if (cpT > 0) actCp / cpT else 1.0
        ).minOrNull() ?: 1.0

        val bounds = ConstraintEngine.generateBoundsForAnimal(animal, SpeciesOptimizationProfile.BalanceMode.BALANCED)
        val constraintViolations = ConstraintEngine.checkViolations(items, animal, bounds, used.map { it.feed })

        val manualWarnings = mutableListOf<String>()
        manualWarnings.add("ℹ Manuel rasyon kullanici miktarlarindan hesaplandi")

        val resultStatus = when {
            constraintViolations.isNotEmpty() -> "MANUAL_CONSTRAINT_FAILED"
            cov >= 0.95 -> "MANUAL_OK"
            else -> "MANUAL_GAP"
        }

        if (constraintViolations.isNotEmpty()) {
            manualWarnings.add("❌ NRC Hard Constraint İhlalleri:")
            manualWarnings.addAll(constraintViolations.take(5))
        }

        val manualAnalysisRows = listOf(
            NutrientAnalysisRow("KM", r2(dmT), r2(totalDm), r2(totalDm - dmT), 0.0, "kg", rowStatus(totalDm, dmT)),
            NutrientAnalysisRow("ME", r2(meT), r2(actMe), r2(actMe - meT), 0.0, "MJ", rowStatus(actMe, meT)),
            NutrientAnalysisRow("NEL", r2(nelT), r2(actNel), r2(actNel - nelT), 0.0, "MJ", rowStatus(actNel, nelT)),
            NutrientAnalysisRow("HP", r1(cpT), r1(actCp), r1(actCp - cpT), 0.0, "g", rowStatus(actCp, cpT)),
            NutrientAnalysisRow("Ca", r1(caT), r1(actCa), r1(actCa - caT), 0.0, "g", rowStatus(actCa, caT)),
            NutrientAnalysisRow("P", r1(pT), r1(actP), r1(actP - pT), 0.0, "g", rowStatus(actP, pT)),
            NutrientAnalysisRow("Mg", r1(mgT), r1(actMg), r1(actMg - mgT), 0.0, "g", rowStatus(actMg, mgT)),
            NutrientAnalysisRow("NDF", r2(animal.reqNdfPct), r2(actNdf), r2(actNdf - animal.reqNdfPct), 0.0, "%", rowStatus(actNdf, animal.reqNdfPct))
        )

        return RationResult(
            status = resultStatus,
            rationItems = items,
            nutrient = nutrient,
            shadow = listOf(ShadowRow("Manual", 0.0, "", "Kullanici girdisi")),
            yield = YieldEstimate(
                coveragePct = r2((cov * 100).coerceIn(0.0, 200.0)),
                limitingNutrient = limitingNutrient(nutrient),
                estMilkL = r2(animal.milkYield * cov),
                estGainG = r2(animal.targetDailyGain * cov),
                milkRevenue = r2(animal.milkYield * cov * inp.milkPrice),
                rationCost = r2(totalCost),
                netProfit = r2(animal.milkYield * cov * inp.milkPrice - totalCost),
                herdCost = r2(totalCost * max(1, animal.animalCount)),
                herdMonthNet = r2((animal.milkYield * cov * inp.milkPrice - totalCost) * max(1, animal.animalCount) * 30.0)
            ),
            warnings = manualWarnings,
            message = when (resultStatus) {
                "MANUAL_CONSTRAINT_FAILED" -> "Manuel rasyon NRC hard kısıtlamalarını ihlal ediyor"
                else -> "Manuel rasyon hesaplandi"
            },
            analysisRows = manualAnalysisRows,
            smartRecommendations = listOf("Manuel mod: oneriler hesaplanan sapmalara gore degerlendirilmeli"),
            iterationCount = 0
        )
    }

    private fun limitingNutrient(n: NutrientActual): String = when {
        n.meTarget > 0 && n.meMj < n.meTarget * 0.97 -> "ME"
        n.nelTarget > 0 && n.nelMj < n.nelTarget * 0.97 -> "NEL"
        n.cpTarget > 0 && n.cpG < n.cpTarget * 0.97 -> "Ham Protein"
        n.caTarget > 0 && n.caG < n.caTarget * 0.95 -> "Kalsiyum"
        n.pTarget > 0 && n.pG < n.pTarget * 0.95 -> "Fosfor"
        else -> "Kisitlar"
    }

    private fun rowStatus(actual: Double, target: Double): String {
        if (target <= 1e-6) return "OK"
        val ratio = actual / target
        return when {
            ratio in 0.97..1.03 -> "OK"
            ratio in 0.92..1.08 -> "NEAR"
            else -> "ALERT"
        }
    }

    private fun shouldRunIterativeDmi(animal: AnimalProfile): Boolean = animal.species == AnimalSpecies.SIGIR

    private fun estimateNextDmTarget(
        animal: AnimalProfile,
        currentDmTarget: Double,
        actualDm: Double,
        actualNel: Double,
        actualNdfPct: Double
    ): Double {
        if (actualDm <= 0.1 || actualNel <= 0.1) return currentDmTarget
        val nelNeed = if (animal.reqNelMj > 1.0) animal.reqNelMj else currentDmTarget * 6.2
        val dens = (actualNel / actualDm).coerceIn(3.6, 9.2)
        val fiberPenalty = max(0.0, actualNdfPct - 34.0) * 0.03
        val corr = (dens - fiberPenalty).coerceIn(3.4, 8.8)
        val raw = nelNeed / corr
        val baseline = if (animal.reqDmKg > 1.0) animal.reqDmKg else currentDmTarget
        val bounded = raw.coerceIn(baseline * 0.85, baseline * 1.18)
        return currentDmTarget + (bounded - currentDmTarget) * 0.55
    }

    private fun r1(v: Double) = kotlin.math.round(v * 10.0) / 10.0
    private fun r2(v: Double) = kotlin.math.round(v * 100.0) / 100.0
    private fun r3(v: Double) = kotlin.math.round(v * 1000.0) / 1000.0

    private fun reduceFeedsToLimit(
        items: List<RationItem>,
        limit: Int,
        feeds: List<Feed>,
        x: DoubleArray,
        totalDm: Double
    ): List<RationItem> {
        if (items.size <= limit) return items
        if (limit <= 0) return emptyList()

        val coreCategories = setOf(
            FeedCategories.ROUGHAGE_WET,
            FeedCategories.ROUGHAGE_DRY,
            FeedCategories.GRAIN,
            FeedCategories.PROTEIN
        )

        val priorityCategory = items.sortedWith(compareBy<RationItem> { it ->
            when (it.feedCategory) {
                in coreCategories -> 0
                FeedCategories.BYPRODUCT -> 1
                FeedCategories.MINERAL -> 2
                FeedCategories.PREMIKS -> 3
                FeedCategories.VITAMIN -> 4
                FeedCategories.ADDITIVE -> 5
                FeedCategories.FAT -> 6
                else -> 7
            }
        }.thenByDescending { it.amountDmKg }
        .thenBy { 
            val feed = feeds.first { f -> f.id == it.feedId }
            if (feed.pricePerKg > 0) feed.pricePerKg / (feed.dm / 100.0) else 0.0 
        }
        ).toMutableList()

        return priorityCategory.take(limit)
    }

    private data class RecalculatedNutrients(
        val actDm: Double,
        val actNel: Double,
        val actMe: Double,
        val actCp: Double,
        val actRdp: Double,
        val actRup: Double,
        val actNdf: Double,
        val actAdf: Double,
        val actCa: Double,
        val actP: Double,
        val actMg: Double,
        val actNa: Double,
        val actK: Double,
        val actLys: Double,
        val actMet: Double,
        val actStarch: Double,
        val actSugar: Double,
        val actFat: Double,
        val actNfc: Double,
        val actDcad: Double,
        val actPeNdf: Double,
        val totalCost: Double
    )

    private fun recalculateNutrientsFromItems(
        items: List<RationItem>,
        feeds: List<Feed>,
        x: DoubleArray,
        totalDm: Double,
        nfcPct: (Feed) -> Double,
        dcadProxy: (Feed) -> Double,
        peNdfProxy: (Feed) -> Double,
        dmCost: (Feed) -> Double
    ): RecalculatedNutrients {
        val remainingFeeds = items.mapNotNull { item ->
            feeds.find { it.id == item.feedId }
        }
        val remainingX = items.map { it.amountDmKg }.toDoubleArray()
        val n = remainingFeeds.size
        if (n == 0 || remainingX.sum() <= 0) {
            return RecalculatedNutrients(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
                0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        }

        val actDm = remainingX.sum().coerceAtLeast(1e-6)
        val actNel = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].nel }
        val actMe = (0 until n).sumOf { i -> remainingX[i] * (if (remainingFeeds[i].me > 0) remainingFeeds[i].me else remainingFeeds[i].nel / 0.62) }
        val actCp = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].cp * 10.0 }
        val actRdp = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].rdp * 10.0 }
        val actRup = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].rup * 10.0 }
        val actNdf = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].ndf } / actDm
        val actAdf = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].adf } / actDm
        val actCa = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].ca * 10.0 }
        val actP = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].p * 10.0 }
        val actMg = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].mg * 10.0 }
        val actNa = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].na * 10.0 }
        val actK = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].k * 10.0 }
        val actLys = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].lys * 10.0 }
        val actMet = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].met * 10.0 }
        val actStarch = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].starch } / actDm
        val actSugar = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].sugar } / actDm
        val actFat = (0 until n).sumOf { i -> remainingX[i] * remainingFeeds[i].fat } / actDm
        val actNfc = (0 until n).sumOf { i -> remainingX[i] * nfcPct(remainingFeeds[i]) } / actDm
        val actDcad = (0 until n).sumOf { i -> remainingX[i] * dcadProxy(remainingFeeds[i]) } / actDm
        val actPeNdf = (0 until n).sumOf { i -> remainingX[i] * peNdfProxy(remainingFeeds[i]) } / actDm
        val totalCost = (0 until n).sumOf { i -> remainingX[i] * dmCost(remainingFeeds[i]) }

        return RecalculatedNutrients(
            actDm, actNel, actMe, actCp, actRdp, actRup, actNdf, actAdf,
            actCa, actP, actMg, actNa, actK, actLys, actMet,
            actStarch, actSugar, actFat, actNfc, actDcad, actPeNdf, totalCost
        )
    }

    private fun emptyNutrient() = NutrientActual(
        dmKg = 0.0, dmTarget = 18.0,
        nelMj = 0.0, nelTarget = 80.0,
        meMj = 0.0, meTarget = 130.0,
        cpG = 0.0, cpTarget = 1500.0,
        rdpG = 0.0, rdpTarget = 0.0,
        rupG = 0.0, rupTarget = 0.0,
        ndfPct = 0.0, ndfMin = 28.0,
        adfPct = 0.0,
        caG = 0.0, caTarget = 80.0,
        pG = 0.0, pTarget = 50.0,
        mgG = 0.0, mgTarget = 25.0,
        naG = 0.0, naTarget = 0.0,
        kG = 0.0, kTarget = 0.0,
        lysG = 0.0, lysTarget = 0.0,
        metG = 0.0, metTarget = 0.0,
        totalCost = 0.0,
        caPRatio = 0.0
    )

    private fun emptyYield() = YieldEstimate(0.0, "-", 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)

    private fun error(msg: String) = RationResult(
        status = "ERROR",
        rationItems = emptyList(),
        nutrient = emptyNutrient(),
        shadow = emptyList(),
        yield = emptyYield(),
        warnings = listOf(msg),
        message = msg
    )
}

