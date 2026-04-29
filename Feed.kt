package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feeds")
data class Feed(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String = "",
    val category: String = "",
    val isCustom: Boolean = false,

    // Temel
    val dm: Double = 0.0,   // % as-fed
    val me: Double = 0.0,   // MJ / kg KM
    val nel: Double = 0.0,  // MJ / kg KM
    val nem: Double = 0.0,  // MJ / kg KM
    val neg: Double = 0.0,  // MJ / kg KM

    // Protein
    val cp: Double = 0.0,   // % KM
    val rdp: Double = 0.0,  // % KM
    val rup: Double = 0.0,  // % KM

    // Lif
    val ndf: Double = 0.0,  // % KM
    val adf: Double = 0.0,  // % KM
    val adl: Double = 0.0,  // % KM

    // Diger
    val fat: Double = 0.0,    // % KM
    val starch: Double = 0.0, // % KM
    val sugar: Double = 0.0,  // % KM
    val ash: Double = 0.0,    // % KM

    // Mineral
    val ca: Double = 0.0,   // % KM
    val p: Double = 0.0,    // % KM
    val mg: Double = 0.0,   // % KM
    val na: Double = 0.0,   // % KM
    val k: Double = 0.0,    // % KM
    val s: Double = 0.0,    // % KM

    // Amino asit
    val lys: Double = 0.0,  // % KM
    val met: Double = 0.0,  // % KM
    val thr: Double = 0.0,  // % KM
    val trp: Double = 0.0,  // % KM

    // Kisitlamalar
    val minDailyKg: Double = 0.0,   // Min gunluk kg (zorunlu yemler icin)
    val maxDailyKg: Double = 0.0,   // Max gunluk kg
    val maxDmPct: Double = 0.0,     // Max KM % orani

    // Fiyat
    val pricePerKg: Double = 0.0,

    // Meta
    val notes: String = ""
)