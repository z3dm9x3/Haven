package com.zedmyx.havenapp.data.repository

import com.zedmyx.havenapp.data.local.EmoList

sealed interface CreateEmoResult {
    data class Created(val emoId: Long) : CreateEmoResult
    data class DuplicateActive(val emo: EmoList) : CreateEmoResult
    data class RestoreAvailable(val emo: EmoList) : CreateEmoResult
    data object InvalidName : CreateEmoResult
}
