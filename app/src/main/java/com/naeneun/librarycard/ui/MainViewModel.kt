package com.naeneun.librarycard.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import com.naeneun.librarycard.data.LibraryCardDatabase
import com.naeneun.librarycard.data.LibraryCardRepository

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LibraryCardRepository(
        LibraryCardDatabase.getInstance(application).libraryCardDao()
    )

    val cards = repository.cards.asLiveData()
}
