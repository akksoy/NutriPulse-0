package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ration_constraints")
data class RationConstraint(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val rationId: Int = 0,
    val nutrientCode: String = "",   // "NEL", "CP", "NDF", "CA" ...
    val nutrientName: String = "",   // Gösterim adı
    val minValue: Double = 0.0,      // Alt sınır (0 = yok)
    val maxValue: Double = -1.0,     // Üst sınır (-1 = yok)
    val unit: String = "",           // "MJ/kg", "%KM", "g/kg"
    val isActive: Boolean = true,
    val isUserDefined: Boolean = false // kullanıcı mı koydu, NRC mi?
)
