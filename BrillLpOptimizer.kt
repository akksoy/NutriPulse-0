package com.nutripulse.app.data.solver.impl

import com.nutripulse.app.data.model.AnimalProfile
import com.nutripulse.app.data.model.AnimalSpecies
import com.nutripulse.app.data.model.Feed

/**
 * BrillLpOptimizer — BrillLpModel'i kurar ve SimplexSolver'a iletir.
 *
 * EKLENTİLER:
 * - rdpTargetG  : RDP (rumende yıkılan protein) LP kısıtı için
 * - rupTargetG  : RUP (by-pass protein) LP kısıtı için
 * - lysTargetG  : Lizin LP kısıtı için
 * - metTargetG  : Metiyonin LP kısıtı için
 */
object BrillLpOptimizer {

    data class SolveResult(
        val status: Status,
        val xKgDm: DoubleArray,
        val cost: Double,
        val duals: DoubleArray,
        val message: String,
        val nutrientNames: List<String>,
        val feeds: List<Feed>
    ) {
        enum class Status { OPTIMAL, INFEASIBLE, ERROR }
    }

    fun solveCattleBuffalo(
        animal: AnimalProfile,
        feeds: List<Feed>,
        dmTargetKg: Double,
        dmTolPct: Double = 2.0,
        nutrientTolPct: Double,
        ndfMinPct: Double,
        ndfMaxPct: Double,
        roughageMinPct: Double,
        cpTargetG: Double,
        nelTargetMj: Double,
        caTargetG: Double,
        pTargetG: Double,
        // ── YENİ PARAMETRELER ────────────────────────────────
        rdpTargetG: Double = 0.0,
        rupTargetG: Double = 0.0,
        lysTargetG: Double = 0.0,
        metTargetG: Double = 0.0,
        // ─────────────────────────────────────────────────────
        fatMaxPct: Double,
        starchMaxPct: Double,
        nfcMaxPct: Double,
        maxFeedSharePct: Double,
        includeNelUpperBand: Boolean = true,
        includeCpUpperBand: Boolean = true,
        categoryMinConstraints: List<BrillLpModel.CategoryMinConstraint> = emptyList()
    ): SolveResult {

        if (animal.species != AnimalSpecies.SIGIR && animal.species != AnimalSpecies.MANDA) {
            return SolveResult(
                status          = SolveResult.Status.ERROR,
                xKgDm           = DoubleArray(0),
                cost            = 0.0,
                duals           = DoubleArray(0),
                message         = "BrillLpOptimizer sadece SIGIR / MANDA için aktif.",
                nutrientNames   = emptyList(),
                feeds           = emptyList()
            )
        }

        val model = BrillLpModel.buildForCattleBuffalo(
            animal                  = animal,
            feeds                   = feeds,
            dmTargetKg              = dmTargetKg,
            dmTolPct                = dmTolPct,
            nutrientTolPct          = nutrientTolPct,
            ndfMinPct               = ndfMinPct,
            ndfMaxPct               = ndfMaxPct,
            roughageMinPct          = roughageMinPct,
            cpTargetG               = cpTargetG,
            nelTargetMj             = nelTargetMj,
            caTargetG               = caTargetG,
            pTargetG                = pTargetG,
            rdpTargetG              = rdpTargetG,
            rupTargetG              = rupTargetG,
            lysTargetG              = lysTargetG,
            metTargetG              = metTargetG,
            fatMaxPct               = fatMaxPct,
            starchMaxPct            = starchMaxPct,
            nfcMaxPct               = nfcMaxPct,
            maxFeedSharePct         = maxFeedSharePct,
            includeNelUpperBand     = includeNelUpperBand,
            includeCpUpperBand      = includeCpUpperBand,
            categoryMinConstraints  = categoryMinConstraints
        )

        val inp = SimplexSolver.Input(
            n               = model.n,
            cost            = model.cost,
            A               = model.A,
            b               = model.b,
            feedMin         = model.feedMin,
            feedMax         = model.feedMax,
            nutrientNames   = model.nutrientNames
        )

        val res = SimplexSolver.solve(inp)

        val st = when (res.status) {
            SimplexSolver.Result.Status.OPTIMAL    -> SolveResult.Status.OPTIMAL
            SimplexSolver.Result.Status.INFEASIBLE -> SolveResult.Status.INFEASIBLE
            SimplexSolver.Result.Status.ERROR      -> SolveResult.Status.ERROR
        }

        return SolveResult(
            status          = st,
            xKgDm           = res.x,
            cost            = res.cost,
            duals           = res.duals,
            message         = res.message,
            nutrientNames   = model.nutrientNames,
            feeds           = model.feeds
        )
    }
}
