package com.nutripulse.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nutripulse.app.data.model.AnimalProfile

@Dao
interface AnimalProfileDao {

    @Query("SELECT * FROM animal_profiles ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<AnimalProfile>>

    @Query("SELECT * FROM animal_profiles ORDER BY createdAt DESC")
    suspend fun getAllSync(): List<AnimalProfile>

    @Query("SELECT * FROM animal_profiles WHERE species = :species ORDER BY profileName")
    fun getBySpecies(species: String): LiveData<List<AnimalProfile>>

    @Query("SELECT * FROM animal_profiles WHERE id = :id")
    suspend fun getById(id: Int): AnimalProfile?

    @Query("SELECT COUNT(*) FROM animal_profiles")
    fun getCount(): LiveData<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: AnimalProfile): Long

    @Update
    suspend fun update(profile: AnimalProfile)

    @Delete
    suspend fun delete(profile: AnimalProfile)
}
