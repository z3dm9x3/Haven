package com.zedmyx.havenapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Journal")
data class Journal(
    @PrimaryKey(autoGenerate = true)
    val JournalID: Long = 0,
    val Date: String,
    val Time: String,
)
