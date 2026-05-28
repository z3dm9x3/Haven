package com.zedmyx.havenapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface JournalDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertJournal(journal: Journal): Long

    @Query("SELECT * FROM Journal WHERE JournalID = :journalId LIMIT 1")
    suspend fun getJournalById(journalId: Long): Journal?

    @Query("SELECT * FROM Journal ORDER BY Date DESC, Time DESC, JournalID DESC")
    suspend fun getJournals(): List<Journal>

    @Transaction
    @Query("SELECT * FROM Journal WHERE JournalID = :journalId LIMIT 1")
    suspend fun getJournalWithRows(journalId: Long): JournalWithRows?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalListRows(rows: List<JournalList>)

    @Query("UPDATE JournalList SET Value = :value WHERE JournalID = :journalId AND EmoID = :emoId")
    suspend fun updateJournalValue(journalId: Long, emoId: Long, value: Int): Int

    @Query("SELECT * FROM JournalList WHERE JournalID = :journalId ORDER BY EmoID ASC")
    suspend fun getJournalListRows(journalId: Long): List<JournalList>
}
