package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farm_profile")
data class FarmProfile(
    @PrimaryKey
    val id: Int = 1,                    // Tek kayıt

    // Çiftlik Bilgileri
    val farmName: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "",
    val district: String = "",

    // Üretim Bilgileri
    val farmType: String = "",          // BUYUKBAS / KUCUKBAS / KANATLI / KARMA
    val totalAnimals: Int = 0,
    val milkingCows: Int = 0,
    val dryCoows: Int = 0,
    val heifers: Int = 0,
    val calves: Int = 0,

    // Süt Üretimi
    val dailyMilkKg: Double = 0.0,
    val milkPriceTl: Double = 18.0,
    val milkFatTarget: Double = 3.5,
    val milkProteinTarget: Double = 3.2,

    // Besi
    val beefAnimals: Int = 0,
    val targetDailyGainG: Double = 1200.0,
    val liveweightPriceTl: Double = 85.0,

    // Kümes
    val broilerCount: Int = 0,
    val layerCount: Int = 0,
    val eggPriceTl: Double = 5.0,

    // Lisans & Abonelik
    val licenseKey: String = "",
    val subscriptionType: String = "FREE",   // FREE / PRO / ENTERPRISE
    val subscriptionExpiry: Long = 0L,

    // Uygulama Ayarları
    val currency: String = "TL",
    val weightUnit: String = "KG",
    val language: String = "TR",
    val darkMode: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val criticalStockAlert: Boolean = true,
    val dailyReportEnabled: Boolean = false,
    val autoBackup: Boolean = false,

    // Rasyon Varsayılanları
    val defaultMilkPrice: Double = 18.0,
    val defaultNdfMin: Double = 28.0,
    val defaultNdfMax: Double = 45.0,

    // Meta
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0.0",
    val notes: String = ""
)

object FarmType {
    const val BUYUKBAS = "BÜYÜKBAŞ"
    const val KUCUKBAS = "KÜÇÜKBAŞ"
    const val KANATLI  = "KANATLI"
    const val KARMA    = "KARMA"

    fun all() = listOf(BUYUKBAS, KUCUKBAS, KANATLI, KARMA)
}

object SubscriptionType {
    const val FREE       = "FREE"
    const val PRO        = "PRO"
    const val ENTERPRISE = "ENTERPRISE"

    fun display(t: String) = when(t) {
        PRO       -> "Pro Lisans"
        ENTERPRISE-> "Kurumsal"
        else      -> "Ücretsiz"
    }

    fun color(t: String) = when(t) {
        PRO       -> "#FFC400"
        ENTERPRISE-> "#BF7FFF"
        else      -> "#7ABFA0"
    }
}
