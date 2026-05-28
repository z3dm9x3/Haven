package com.zedmyx.havenapp.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class JournalWithRows(
    @Embedded
    val journal: Journal,
    @Relation(
        parentColumn = "JournalID",
        entityColumn = "JournalID",
    )
    val rows: List<JournalList>,
)
