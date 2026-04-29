package com.nutripulse.app.engine

import com.google.ortools.Loader
import com.google.ortools.linearsolver.MPSolver
import com.google.ortools.linearsolver.MPSolverParameters
import com.google.ortools.linearsolver.MPVariable
import com.google.ortools.linearsolver.MPObjective
import com.nutripulse.app.data.model.AnimalProfile
import com.nutripulse.app.data.model.Feed
import com.nutripulse.app.engine.FeedSelectionConstraints
import com.nutripulse.app.engine.FeedSelectionObjectives

/**
 * Google OR-Tools ile yem seçimi optimizasyonunu yapan yardımcı sınıf.
 */
object OrToolsFeedSelector {
    fun optimize(
        scoredFeeds: List<Pair<Feed, Double>>,
        constraints: FeedSelectionConstraints,
        objectives: FeedSelectionObjectives
    ): List<Feed> {
        if (scoredFeeds.isEmpty()) throw IllegalArgumentException("Optimize edilecek yem yok")

        try {
            Loader.loadNativeLibraries()
        } catch (t: Throwable) {
            throw UnsatisfiedLinkError("OR-Tools native kütüphaneleri yüklenemedi: ${t.message}")
        }

        val solver = MPSolver.createSolver("SCIP") ?: throw IllegalStateException("OR-Tools solver (SCIP) oluşturulamadı")
        val n = scoredFeeds.size
        val variables = Array(n) { i ->
            solver.makeIntVar(0.0, 1.0, "x_$i") // 0 veya 1: yem seçildi mi?
        }
        // Amaç fonksiyonu: toplam puanı maksimize et
        val objective = solver.objective()
        for (i in 0 until n) {
            objective.setCoefficient(variables[i], scoredFeeds[i].second)
        }
        objective.setMaximization()
        // Örnek kısıt: Dinamik olarak en az 1, en fazla min(14, n) yem seç
        val lowerBound = 1.0
        val upperBound = kotlin.math.min(14.0, n.toDouble())
        solver.makeConstraint(lowerBound, upperBound).apply {
            for (i in 0 until n) setCoefficient(variables[i], 1.0)
        }
        // Kullanıcı/sistem kısıtları buraya eklenebilir
        // ...
        // Optimizasyonu çöz
        val resultStatus = solver.solve()
        if (resultStatus != MPSolver.ResultStatus.OPTIMAL) throw IllegalStateException("Optimizasyon optimum sonuç üretemedi: status=$resultStatus")
        // Seçilen yemleri döndür
        return scoredFeeds.indices.filter { variables[it].solutionValue() > 0.5 }.map { scoredFeeds[it].first }
    }
}