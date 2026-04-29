package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ration_items")
data class RationItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val rationId: Int = 0,
    val feedId: Int = 0,
    val feedName: String = "",
    val feedCategory: String = "",
    val amountKg: Double = 0.0,         // kg/gun (as fed)
    val amountDmKg: Double = 0.0,       // kg KM/gun
    val dmPct: Double = 0.0,            // rasyon KM icindeki %
    val costPerDay: Double = 0.0,       // TL/gun bu yemden
    val pricePerKg: Double = 0.0,       // o anki fiyat
    val isManual: Boolean = false       // kullanici elle girdiyse true
)
