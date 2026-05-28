package com.zedmyx.havenapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EmoListDao {
    @Query("SELECT * FROM EmoList ORDER BY EmoID ASC")
    suspend fun getAllEmos(): List<EmoList>

    @Query("SELECT * FROM EmoList WHERE Active = 1 ORDER BY EmoID ASC")
    suspend fun getActiveEmos(): List<EmoList>

    @Query("SELECT * FROM EmoList WHERE Active = 0 ORDER BY EmoID ASC")
    suspend fun getHiddenEmos(): List<EmoList>

    @Query("SELECT * FROM EmoList WHERE EmoID = :emoId LIMIT 1")
    suspend fun getEmoById(emoId: Long): EmoList?

    @Query("SELECT * FROM EmoList WHERE NormalizedName = :normalizedName LIMIT 1")
    suspend fun getEmoByNormalizedName(normalizedName: String): EmoList?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEmo(emo: EmoList): Long

    @Query("UPDATE EmoList SET Name = :name, NormalizedName = :normalizedName WHERE EmoID = :emoId")
    suspend fun updateName(emoId: Long, name: String, normalizedName: String): Int

    @Query("UPDATE EmoList SET Color = :colorHex WHERE EmoID = :emoId")
    suspend fun updateColor(emoId: Long, colorHex: String): Int

    @Query("UPDATE EmoList SET Active = 0 WHERE EmoID = :emoId")
    suspend fun hideEmo(emoId: Long): Int

    @Query("UPDATE EmoList SET Active = 1 WHERE EmoID = :emoId")
    suspend fun restoreEmo(emoId: Long): Int

    @Query("UPDATE EmoList SET Active = 1, Color = :colorHex WHERE EmoID = :emoId")
    suspend fun restoreEmoWithColor(emoId: Long, colorHex: String): Int

    @Query("SELECT COUNT(*) FROM EmoList")
    suspend fun getEmoCount(): Int
}
