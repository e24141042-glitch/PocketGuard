package com.vic.agora.data

import androidx.room.TypeConverter

object Converters {
    @TypeConverter
    @JvmStatic
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    @JvmStatic
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}