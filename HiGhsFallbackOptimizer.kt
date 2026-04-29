package com.nutripulse.app.data.solver

import com.nutripulse.app.data.FeedPriceDefaults
import com.nutripulse.app.data.model.Feed
import com.nutripulse.app.data.solver.impl.RationOptimizer
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object HiGhsFallbackOptimizer {

    fun tryOptimize(inp: RationOptimizer.OptimizationInput): RationOptimizer.RationResult? {
        return try {
            val script = File("scripts/highs_solver/bridge_cli.py")
            if (!script.exists()) return null

            val totalDm = inp.dmTargetOverrideKg.takeIf { it > 0.1 } ?: inp.animal.reqDmKg
            if (totalDm <= 0.1) return null

            val payload = JSONObject().apply {
                put("ingredients", JSONArray(inp.feeds.map { it.toJsonIngredient(totalDm) }))
                put("targets", buildTargets(inp, totalDm))
                put("total_dm_kg", totalDm)
            }

            val process = ProcessBuilder("python3", script.absolutePath)
                .redirectErrorStream(true)
                .start()

            process.outputStream.bufferedWriter().use { out ->
                out.write(payload.toString())
            }

            val output = process.inputStream.bufferedReader().use { it.readText() }
            val exitCode = process.waitFor()
            if (exitCode != 0 || output.isBlank()) return null

            val json = JSONObject(output)
            val status = json.optString("status", "")
            if (status.equals("ERROR", ignoreCase = true)) return null

            val usedMap = mutableMapOf<String, Double>()
            val used = json.optJSONArray("ingredients_used") ?: JSONArray()
            for (i in 0 until used.length()) {
                val row = used.optJSONObject(i) ?: continue
                usedMap[row.optString("name")] = row.optDouble("kg", 0.0)
            }
            if (usedMap.isEmpty()) return null

            val manualInput = RationOptimizer.ManualInput(
                animal = inp.animal,
                feeds = inp.feeds.mapNotNull { feed ->
                    val dmKg = usedMap[feed.name] ?: return@mapNotNull null
                    val asFed = if (feed.dm > 0.0) dmKg / (feed.dm / 100.0) else 0.0
                    if (asFed <= 0.0) return@mapNotNull null
                    RationOptimizer.ManualFeedInput(feed = feed, amountKg = asFed)
                },
                milkPrice = inp.milkPrice
            )

            if (manualInput.feeds.isEmpty()) return null
            val manualRes = RationOptimizer.evaluateManual(manualInput)

            val shadowRows = mutableListOf<RationOptimizer.ShadowRow>()
            val shadow = json.optJSONObject("shadow_prices") ?: JSONObject()
            val keys = shadow.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                shadowRows += RationOptimizer.ShadowRow(
                    name = key,
                    price = shadow.optDouble(key, 0.0),
                    unit = "unit",
                    note = "HiGHS constraint.pi"
                )
            }

            val mappedStatus = if (status.equals("Optimal", ignoreCase = true)) "OPTIMAL_HIGHS" else "APPROXIMATE_HIGHS"
            manualRes.copy(
                status = mappedStatus,
                shadow = if (shadowRows.isNotEmpty()) shadowRows else manualRes.shadow,
                warnings = manualRes.warnings + "HiGHS fallback (PuLP + HiGHS_CMD) kullanildi",
                message = "HiGHS fallback sonucu: $status"
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun Feed.toJsonIngredient(totalDm: Double): JSONObject = JSONObject().apply {
        val feed = this@toJsonIngredient
        put("name", feed.name)
        put("price", FeedPriceDefaults.getPricePerKgDm(feed))
        put("min_kg", if (feed.minDailyKg > 0) feed.minDailyKg * (feed.dm / 100.0) else 0.0)
        put("max_kg", when {
            feed.maxDailyKg > 0 -> feed.maxDailyKg * (feed.dm / 100.0)
            feed.maxDmPct > 0 -> totalDm * (feed.maxDmPct / 100.0)
            else -> 0.0
        })
        put("nutrients", JSONObject().apply {
            put("ME", feed.me)
            put("NEL", feed.nel)
            put("HP", feed.cp * 10.0)
            put("Ca", feed.ca * 10.0)
            put("P", feed.p * 10.0)
            put("Mg", feed.mg * 10.0)
            put("NDF", feed.ndf)
            put("KM", 1.0)
        })
    }

    private fun buildTargets(inp: RationOptimizer.OptimizationInput, totalDm: Double): JSONObject {
        val animal = inp.animal
        val ndfMin = inp.customNdfMin.takeIf { it > 0 } ?: animal.reqNdfPct.takeIf { it > 0 } ?: 28.0
        val ndfMax = inp.customNdfMax.takeIf { it > 0 }

        return JSONObject().apply {
            put("KM", totalDm)
            put("ME", if (animal.reqMeMj > 0.0) animal.reqMeMj else 0.0)
            put("NEL", if (animal.reqNelMj > 0.0) animal.reqNelMj else 0.0)
            put("HP", if (animal.reqCpG > 0.0) animal.reqCpG else 0.0)
            put("Ca", if (animal.reqCaG > 0.0) animal.reqCaG else 0.0)
            put("P", if (animal.reqPG > 0.0) animal.reqPG else 0.0)
            put("Mg", if (animal.reqMgG > 0.0) animal.reqMgG else 0.0)
            put("NDF", JSONObject().apply {
                put("min", ndfMin * totalDm)
                if (ndfMax != null) put("max", ndfMax * totalDm)
            })
        }
    }
}