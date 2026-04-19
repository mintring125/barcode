package com.naeneun.librarycard.data

class LibraryCardRepository(private val dao: LibraryCardDao) {
    val cards = dao.observeAll()

    suspend fun insert(card: LibraryCard) {
        dao.insert(card)
    }
}
