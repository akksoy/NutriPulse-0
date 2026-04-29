package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_transactions")
data class StockTransaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val stockItemId: Int = 0,
    val feedName: String = "",
    val feedCategory: String = "",

    // Hareket tipi
    val type: String = TransactionType.PURCHASE,  // PURCHASE / USAGE / ADJUSTMENT / WASTE

    // Miktar
    val amountKg: Double = 0.0,         // + giriş, - çıkış
    val pricePerKg: Double = 0.0,       // alış/satış fiyatı
    val totalCost: Double = 0.0,        // toplam maliyet

    // Stok sonrası
    val stockAfter: Double = 0.0,       // hareket sonrası stok

    // Kaynak
    val referenceNo: String = "",       // fatura/irsaliye no
    val supplierName: String = "",
    val rationId: Int = 0,              // rasyondan kaynaklıysa

    // Zaman & açıklama
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)

object TransactionType {
    const val PURCHASE   = "PURCHASE"   // Satın alma (stok artışı)
    const val USAGE      = "USAGE"      // Rasyon tüketimi (stok azalışı)
    const val ADJUSTMENT = "ADJUSTMENT" // Manuel düzeltme
    const val WASTE      = "WASTE"      // Fire/kayıp

    fun displayName(type: String) = when (type) {
        PURCHASE   -> "Satın Alma"
        USAGE      -> "Tüketim"
        ADJUSTMENT -> "Düzeltme"
        WASTE      -> "Fire/Kayıp"
        else       -> type
    }

    fun emoji(type: String) = when (type) {
        PURCHASE   -> "📥"
        USAGE      -> "📤"
        ADJUSTMENT -> "🔧"
        WASTE      -> "🗑"
        else       -> "📋"
    }

    fun color(type: String) = when (type) {
        PURCHASE   -> "#00FF88"
        USAGE      -> "#FFC400"
        ADJUSTMENT -> "#00D4FF"
        WASTE      -> "#FF7A00"
        else       -> "#C0E8D0"
    }
}
