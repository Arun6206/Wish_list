package com.example.mywishlistapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WishDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addAWish(wish: Wish)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addAWishAndReturnId(wish: Wish): Long

    @Query("SELECT * FROM `wish_table`")
    fun getAllWish(): Flow<List<Wish>>

    @Update
    suspend fun updateAWish(wish: Wish)

    @Delete
    suspend fun deleteAWish(wish: Wish)

    @Query("SELECT * FROM `wish_table` WHERE id = :id")
    fun getAWishesById(id: Long): Flow<Wish>
}
