package com.zedmyx.havenapp.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "EmoList",
    indices = [
        Index(value = ["NormalizedName"], unique = true),
    ],
)
data class EmoList(
    @PrimaryKey(autoGenerate = true)
    val EmoID: Long = 0,
    val Name: String,
    val NormalizedName: String,
    val Color: String,
    @ColumnInfo(defaultValue = "1")
    val Active: Boolean = true,
)
