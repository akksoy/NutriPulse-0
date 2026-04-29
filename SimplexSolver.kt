package com.nutripulse.app.data.solver.impl

/**
 * NutriPulse — Simplex LP (Big-M metodu, düzeltilmiş)
 *
 * Tüm kısıtlar <= formunda gelir. Negatif RHS olan satırlar
 * >= kısıtından dönüştürülmüştür; bunlar için surplus (-1) kullanılır.
 *
 * Satır türleri:
 *   b[i] >= 0 → sıradan <= kısıt → slack  = +1
 *   b[i] <  0 → >= kısıttan gelen → çevrilir, surplus = -1
 * Her iki durumda da artificial = +1 eklenir.
 */
object SimplexSolver {

    data class Input(
        val n: Int,
        val cost: DoubleArray,          // TL/kg KM [n]
        val A: Array<DoubleArray>,      // kısıt matrisi [m][n]  (Ax <= b formunda)
        val b: DoubleArray,             // RHS [m]  (>= kısıtları negatif RHS olarak gelir)
        val feedMin: DoubleArray,
        val feedMax: DoubleArray,
        val nutrientNames: List<String>
    )

    data class Result(
        val status: Status,
        val x: DoubleArray,
        val cost: Double,
        val duals: DoubleArray,         // gölge fiyatlar [m]
        val message: String
    ) {
        enum class Status { OPTIMAL, INFEASIBLE, ERROR }
    }

    private const val BIG_M  = 1e6
    private const val EPS    = 1e-9
    private const val MAX_IT = 3000

    fun solve(inp: Input): Result {
        val n = inp.n
        val m = inp.b.size
        if (n == 0 || m == 0) return err(n, m, "Boş girdi")

        // Kopyala, negatif RHS satırlarını işaretle
        val A = Array(m) { i -> inp.A[i].copyOf() }
        val b = inp.b.copyOf()
        // slackSign[i] = +1 (slack) veya -1 (surplus)
        val slackSign = DoubleArray(m) { 1.0 }

        for (i in 0 until m) {
            if (b[i] < 0) {
                // >= kısıtından gelen negatif RHS: satırı çevir
                for (j in 0 until n) A[i][j] = -A[i][j]
                b[i] = -b[i]
                slackSign[i] = -1.0   // surplus değişkeni
            }
        }

        // Tableau: n (karar) + m (slack/surplus) + m (artificial)
        val cols = n + m + m
        val T = Array(m + 1) { DoubleArray(cols + 1) }

        // Kısıt satırları
        for (i in 0 until m) {
            for (j in 0 until n) T[i][j] = A[i][j]
            T[i][n + i]     = slackSign[i]   // slack (+1) veya surplus (-1)
            T[i][n + m + i] = 1.0             // artificial (+1)
            T[i][cols]      = b[i]
        }

        // Başlangıç amaç satırı: cost[j] + BIG_M * artificial
        for (j in 0 until n)  T[m][j]         = inp.cost[j]
        for (i in 0 until m)  T[m][n + m + i] = BIG_M

        // Artificial'lar başlangıçta bazal → amaç satırını güncelle
        for (i in 0 until m) {
            for (j in 0..cols) T[m][j] -= BIG_M * T[i][j]
        }

        val basis = IntArray(m) { i -> n + m + i }

        // Simplex iterasyonları
        var it = 0
        while (it++ < MAX_IT) {
            // Pivot sütun: en negatif indirgenmiş maliyet
            var pc = -1; var minC = -EPS
            for (j in 0 until cols) {
                if (T[m][j] < minC) { minC = T[m][j]; pc = j }
            }
            if (pc < 0) break  // optimal

            // Min-ratio testi
            var pr = -1; var minR = Double.MAX_VALUE
            for (i in 0 until m) {
                val e = T[i][pc]
                if (e > EPS) {
                    val r = T[i][cols] / e
                    if (r < minR - EPS) { minR = r; pr = i }
                }
            }
            if (pr < 0) return err(n, m, "Sınırsız çözüm")

            // Pivot
            basis[pr] = pc
            val piv = T[pr][pc]
            for (j in 0..cols) T[pr][j] /= piv
            for (i in 0..m) {
                if (i == pr) continue
                val f = T[i][pc]
                if (kotlin.math.abs(f) < EPS) continue
                for (j in 0..cols) T[i][j] -= f * T[pr][j]
            }
        }

        // Çözüm oku
        val x = DoubleArray(n)
        for (i in 0 until m) if (basis[i] < n) x[basis[i]] = maxOf(0.0, T[i][cols])

        // Artificial bazada mı? → INFEASIBLE
        for (i in 0 until m) {
            if (basis[i] >= n + m && T[i][cols] > 1e-4)
                return Result(Result.Status.INFEASIBLE, x, 0.0, DoubleArray(m),
                    "Kısıtlamalar karşılanamadı. Yem çeşitini artırın veya sınırları gevşetin.")
        }

        val totalCost = (0 until n).sumOf { j -> x[j] * inp.cost[j] }
        // Gölge fiyatlar: slack sütunlarındaki amaç satırı katsayıları
        val duals = DoubleArray(m) { i ->
            // slack/surplus sütunu: n + i
            // dual = -(amaç satırındaki katsayı) * slackSign (yön düzeltmesi)
            -T[m][n + i] * slackSign[i]
        }

        return Result(Result.Status.OPTIMAL, x, totalCost, duals, "Optimal ($it iterasyon)")
    }

    private fun err(n: Int, m: Int, msg: String) =
        Result(Result.Status.ERROR, DoubleArray(n), 0.0, DoubleArray(m), msg)
}