package com.istudio.tunify.features.radio.presentation.screens.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {


    init {
        println("INITIALIZING Player VIEWMODEL")
    }


    override fun onCleared() {
        super.onCleared()
        println("CLEARING Player VIEWMODEL")
    }
}