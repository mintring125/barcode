package com.naeneun.librarycard.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "library_cards")
data class LibraryCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val libraryName: String,
    val memberName: String,
    val memberNumber: String,
    val themeColorHex: String,
    val accentColorHex: String = "#111111",
    val barcodeFormat: String = "CODE_128"
)
