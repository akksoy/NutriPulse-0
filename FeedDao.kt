package com.nutripulse.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nutripulse.app.data.model.Feed

@Dao
interface FeedDao {

    @Query("SELECT * FROM feeds ORDER BY category, name")
    fun getAllFeeds(): LiveData<List<Feed>>

    @Query("SELECT * FROM feeds ORDER BY category, name")
    suspend fun getAllFeedsSnapshot(): List<Feed>

    @Query("SELECT * FROM feeds WHERE category = :category ORDER BY name")
    fun getFeedsByCategory(category: String): LiveData<List<Feed>>

    @Query("SELECT * FROM feeds WHERE name LIKE '%' || :query || '%' ORDER BY name")
    fun searchFeeds(query: String): LiveData<List<Feed>>

    @Query("SELECT * FROM feeds WHERE id = :id")
    suspend fun getFeedById(id: Int): Feed?

    @Query("SELECT COUNT(*) FROM feeds")
    fun getFeedCount(): LiveData<Int>

    @Query("UPDATE feeds SET pricePerKg = :price WHERE id = :id")
    suspend fun updatePrice(id: Int, price: Double)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFeed(feed: Feed): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(feeds: List<Feed>)

    @Update
    suspend fun updateFeed(feed: Feed)

    @Delete
    suspend fun deleteFeed(feed: Feed)

    @Query("SELECT COUNT(*) FROM feeds")
    suspend fun getCount(): Int
}