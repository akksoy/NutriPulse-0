package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rations")
data class Ration(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String = "",                  // "Ahir-1 Sabah Rasyonu"
    val animalProfileId: Int = 0,           // bagli hayvan profili
    val animalCategory: String = "",        // hizli erisim icin
    val animalCount: Int = 1,               // bas sayisi
    val totalCostPerDay: Double = 0.0,      // TL/gun (1 hayvan)
    val totalCostHerd: Double = 0.0,        // TL/gun (suru)
    val coveragePct: Double = 0.0,          // ortalama karsilama %
    val limitingNutrient: String = "",      // kisitlayici besin
    val estimatedYield: Double = 0.0,       // tahmini verim (L veya g)
    val netProfitPerDay: Double = 0.0,      // net kar TL/gun
    val solverStatus: String = "PENDING",   // OPTIMAL, INFEASIBLE, PENDING
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)