package com.example.mywishlistapp.data

import android.accessibilityservice.GestureDescription
import androidx.compose.runtime.Composable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mywishlistapp.util.WishCategory


@Entity(tableName = "wish_table")
data class Wish(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name="wish_title")
    val title: String = "",
    @ColumnInfo(name="wish_desc")
    val description: String = "",
    @ColumnInfo(name="wish_category")
    val category: String = "",
    @ColumnInfo(name="wish_Priority")
    val priority: String = "Medium",
    @ColumnInfo(name="wish_dueDate")
    val dueDate : Long = 0L,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "latitude")
    val latitude: Double? = null,
    @ColumnInfo(name = "longitude")
    val longitude: Double? = null,
    @ColumnInfo(name = "radius")
    val radius: Float? = null,
    @ColumnInfo(name = "is-location-reminder")
    val isLocationReminder: Boolean = false



)
