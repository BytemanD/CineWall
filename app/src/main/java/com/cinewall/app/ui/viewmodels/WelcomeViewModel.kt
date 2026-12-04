package com.cinewall.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinewall.app.repository.ConfigRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WelcomeViewModel(val rep: ConfigRepository) : ViewModel() {
    val completeOnboarding = rep.completeOnboarding.get().stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )

    fun setComplete() {
        viewModelScope.launch { rep.completeOnboarding.set(true) }
    }
}