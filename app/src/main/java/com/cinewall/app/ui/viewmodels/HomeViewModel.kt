package com.cinewall.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinewall.app.repository.ConfigRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(rep: ConfigRepository) : ViewModel() {
    val autoScrollDelay =
        rep.autoScrollDelay.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.autoScrollDelay.default,
        )
}
