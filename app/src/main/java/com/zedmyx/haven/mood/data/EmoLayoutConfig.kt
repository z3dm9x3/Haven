package com.zedmyx.haven.mood.data

data class PizzaSlotConfig(
    val pizzaSlotId: Int,
    val emoId: Long,
    val maxValue: Int
)

data class ExtraEmoSlotConfig(
    val extraSlotId: Int,
    val emoId: Long,
    val maxValue: Int
)

data class EmoLayoutConfig(
    val pizzaSlotCount: Int,
    val pizzaSlots: List<PizzaSlotConfig>,
    val extraSlotCount: Int,
    val extraSlots: List<ExtraEmoSlotConfig>
)