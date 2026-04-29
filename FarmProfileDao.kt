package com.nutripulse.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nutripulse.app.data.model.FarmProfile

@Dao
interface FarmProfileDao {

    @Query("SELECT * FROM farm_profile WHERE id=1 LIMIT 1")
    fun getProfile(): LiveData<FarmProfile?>

    @Query("SELECT * FROM farm_profile WHERE id=1 LIMIT 1")
    suspend fun getProfileSync(): FarmProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: FarmProfile)

    @Query("UPDATE farm_profile SET notificationsEnabled=:enabled WHERE id=1")
    suspend fun setNotifications(enabled: Boolean)

    @Query("UPDATE farm_profile SET criticalStockAlert=:enabled WHERE id=1")
    suspend fun setCriticalAlert(enabled: Boolean)

    @Query("UPDATE farm_profile SET darkMode=:enabled WHERE id=1")
    suspend fun setDarkMode(enabled: Boolean)

    @Query("UPDATE farm_profile SET autoBackup=:enabled WHERE id=1")
    suspend fun setAutoBackup(enabled: Boolean)

    @Query("UPDATE farm_profile SET defaultMilkPrice=:price WHERE id=1")
    suspend fun setMilkPrice(price: Double)
}
