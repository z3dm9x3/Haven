package com.zedmyx.havenapp.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.ColumnInfo

@Entity(
    tableName = "JournalList",
    primaryKeys = ["JournalID", "EmoID"],
    foreignKeys = [
        ForeignKey(
            entity = Journal::class,
            parentColumns = ["JournalID"],
            childColumns = ["JournalID"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = EmoList::class,
            parentColumns = ["EmoID"],
            childColumns = ["EmoID"],
        ),
    ],
    indices = [
        Index(value = ["JournalID"]),
        Index(value = ["EmoID"]),
    ],
)
data class JournalList(
    val JournalID: Long,
    val EmoID: Long,
    @ColumnInfo(defaultValue = "0")
    val Value: Int = 0,
)
