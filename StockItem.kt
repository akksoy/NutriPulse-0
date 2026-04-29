package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_items")
data class StockItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val feedId: Int = 0,                    // feeds tablosuna referans
    val feedName: String = "",              // hızlı erişim için
    val feedCategory: String = "",

    // Stok miktarı
    val currentStockKg: Double = 0.0,       // mevcut stok kg
    val minStockKg: Double = 0.0,           // kritik alt sınır
    val maxStockKg: Double = 0.0,           // max depo kapasitesi

    // Maliyet
    val avgCostPerKg: Double = 0.0,         // ağırlıklı ortalama maliyet
    val lastPurchasePrice: Double = 0.0,    // son alış fiyatı
    val totalStockValue: Double = 0.0,      // toplam stok değeri TL

    // Tüketim tahmini
    val dailyUsageKg: Double = 0.0,         // günlük tahmini tüketim
    val daysRemaining: Int = 0,             // tahmini kalan gün

    // Tedarik
    val supplierName: String = "",          // tedarikçi adı
    val supplierPhone: String = "",
    val lastOrderDate: Long = 0L,           // son sipariş tarihi
    val lastReceiveDate: Long = 0L,         // son teslim tarihi

    // Depo
    val location: String = "",              // depo konumu (Ambar A, Silo 1...)
    val batchNo: String = "",               // parti numarası
    val expiryDate: Long = 0L,              // son kullanma tarihi

    // Meta
    val notes: String = "",
    val isActive: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)
