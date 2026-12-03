package com.cinewall.app.ui.viewmodels

import androidx.compose.ui.focus.FocusRequester
import androidx.lifecycle.ViewModel
import com.cinewall.app.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DetailViewModel(rep: MediaRepository) : ViewModel() {
    private val _rootFocus = MutableStateFlow(FocusRequester())
    val rootFocus = _rootFocus.asStateFlow()
}
