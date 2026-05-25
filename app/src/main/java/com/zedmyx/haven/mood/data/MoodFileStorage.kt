package com.zedmyx.haven.mood.data

import android.content.Context
import java.io.File

private const val MOOD_ENTRIES_FILE_NAME = "haven_mood_entries.txt"

private fun moodEntriesFile(context: Context): File {
    return File(context.filesDir, MOOD_ENTRIES_FILE_NAME)
}

fun saveMoodEntries(
    context: Context,
    moodEntries: List<MoodEntry>
) {
    val moodEncodedEntries = moodEntries.joinToString(separator = "\n") { moodEntry ->
        val emoValuesText = moodEntry.emoValues.joinToString(separator = ",") { emoValue ->
            "${emoValue.emoId}:${emoValue.value}"
        }

        "${moodEntry.date}|${moodEntry.time}|$emoValuesText"
    }

    moodEntriesFile(context).writeText(
        text = moodEncodedEntries,
        charset = Charsets.UTF_8
    )
}

fun loadMoodEntries(context: Context): List<MoodEntry> {
    val moodFile = moodEntriesFile(context)

    if (!moodFile.exists()) {
        return emptyList()
    }

    val moodEncodedEntries = moodFile.readText(Charsets.UTF_8)

    if (moodEncodedEntries.isBlank()) {
        return emptyList()
    }

    return moodEncodedEntries
        .lineSequence()
        .mapNotNull { moodLine ->
            val moodParts = moodLine.split("|")

            val moodDate = moodParts.getOrNull(0)
            val moodTime = moodParts.getOrNull(1)
            val emoValuesText = moodParts.getOrNull(2)

            if (moodDate == null || moodTime == null || emoValuesText == null) {
                null
            } else {
                val emoValues = emoValuesText
                    .split(",")
                    .mapNotNull { emoValueText ->
                        val emoValueParts = emoValueText.split(":")

                        val emoId = emoValueParts.getOrNull(0)?.toLongOrNull()
                        val value = emoValueParts.getOrNull(1)?.toIntOrNull()

                        if (emoId == null || value == null) {
                            null
                        } else {
                            EmoValue(
                                emoId = emoId,
                                value = value
                            )
                        }
                    }

                MoodEntry(
                    date = moodDate,
                    time = moodTime,
                    emoValues = emoValues
                )
            }
        }
        .toList()
}