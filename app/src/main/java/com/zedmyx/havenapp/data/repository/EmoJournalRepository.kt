package com.zedmyx.havenapp.data.repository

import androidx.room.withTransaction
import com.zedmyx.havenapp.data.local.EmoList
import com.zedmyx.havenapp.data.local.EmoListDao
import com.zedmyx.havenapp.data.local.HavenDatabase
import com.zedmyx.havenapp.data.local.Journal
import com.zedmyx.havenapp.data.local.JournalDao
import com.zedmyx.havenapp.data.local.JournalList
import java.util.Locale

class EmoJournalRepository(
    private val database: HavenDatabase,
    private val emoListDao: EmoListDao = database.emoListDao(),
    private val journalDao: JournalDao = database.journalDao(),
) {
    suspend fun seedDefaultEmosIfEmpty() {
        database.withTransaction {
            if (emoListDao.getEmoCount() > 0) {
                return@withTransaction
            }

            defaultEmos.forEach { seedEmo ->
                emoListDao.insertEmo(
                    EmoList(
                        Name = seedEmo.name,
                        NormalizedName = normalizeName(seedEmo.name),
                        Color = seedEmo.colorHex,
                        Active = true,
                    ),
                )
            }
        }
    }

    suspend fun createEmo(name: String, colorHex: String): CreateEmoResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return CreateEmoResult.InvalidName
        }

        val normalizedName = normalizeName(trimmedName)
        val existingEmo = emoListDao.getEmoByNormalizedName(normalizedName)
        if (existingEmo != null) {
            return if (existingEmo.Active) {
                CreateEmoResult.DuplicateActive(existingEmo)
            } else {
                CreateEmoResult.RestoreAvailable(existingEmo)
            }
        }

        val emoId = emoListDao.insertEmo(
            EmoList(
                Name = trimmedName,
                NormalizedName = normalizedName,
                Color = colorHex,
                Active = true,
            ),
        )
        return CreateEmoResult.Created(emoId)
    }

    suspend fun restoreEmo(emoId: Long, newColorHex: String?): Result<Unit> {
        val existingEmo = emoListDao.getEmoById(emoId)
            ?: return Result.failure(EmoNotFoundException(emoId))

        val updatedRows = if (newColorHex != null) {
            emoListDao.restoreEmoWithColor(existingEmo.EmoID, newColorHex)
        } else {
            emoListDao.restoreEmo(existingEmo.EmoID)
        }

        return resultFromUpdatedRows(updatedRows, emoId)
    }

    suspend fun hideEmo(emoId: Long): Result<Unit> {
        emoListDao.getEmoById(emoId)
            ?: return Result.failure(EmoNotFoundException(emoId))

        val updatedRows = emoListDao.hideEmo(emoId)
        return resultFromUpdatedRows(updatedRows, emoId)
    }

    suspend fun createJournal(date: String, time: String): Result<Long> {
        val journalId = database.withTransaction {
            val createdJournalId = journalDao.insertJournal(
                Journal(
                    Date = date,
                    Time = time,
                ),
            )
            val rows = emoListDao.getActiveEmos().map { activeEmo ->
                JournalList(
                    JournalID = createdJournalId,
                    EmoID = activeEmo.EmoID,
                    Value = 0,
                )
            }
            if (rows.isNotEmpty()) {
                journalDao.insertJournalListRows(rows)
            }
            createdJournalId
        }

        return Result.success(journalId)
    }

    suspend fun updateJournalValue(journalId: Long, emoId: Long, value: Int): Result<Unit> {
        val safeValue = value.coerceAtLeast(0)
        val updatedRows = journalDao.updateJournalValue(journalId, emoId, safeValue)
        return if (updatedRows > 0) {
            Result.success(Unit)
        } else {
            Result.failure(JournalListRowNotFoundException(journalId, emoId))
        }
    }

    private fun resultFromUpdatedRows(updatedRows: Int, emoId: Long): Result<Unit> {
        return if (updatedRows > 0) {
            Result.success(Unit)
        } else {
            Result.failure(EmoNotFoundException(emoId))
        }
    }

    companion object {
        fun normalizeName(name: String): String {
            return name.trim().lowercase(Locale.ROOT)
        }

        private val defaultEmos = listOf(
            SeedEmo("Радость", "#FFD166"),
            SeedEmo("Злость", "#EF476F"),
            SeedEmo("Грусть", "#118AB2"),
            SeedEmo("Тоска", "#6D597A"),
            SeedEmo("Тревожность", "#F4A261"),
        )
    }
}

class EmoNotFoundException(emoId: Long) : IllegalArgumentException(
    "Emo with EmoID=$emoId was not found.",
)

class JournalListRowNotFoundException(journalId: Long, emoId: Long) : IllegalArgumentException(
    "JournalList row with JournalID=$journalId and EmoID=$emoId was not found.",
)

private data class SeedEmo(
    val name: String,
    val colorHex: String,
)
