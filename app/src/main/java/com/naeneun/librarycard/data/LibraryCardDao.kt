package com.naeneun.librarycard.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryCardDao {
    @Query("SELECT * FROM library_cards ORDER BY id ASC")
    fun observeAll(): Flow<List<LibraryCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: LibraryCard)

    @Query("SELECT COUNT(*) FROM library_cards")
    suspend fun count(): Int
}
