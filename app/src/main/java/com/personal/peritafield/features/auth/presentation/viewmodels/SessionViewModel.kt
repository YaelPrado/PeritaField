package com.personal.peritafield.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.peritafield.features.auth.domain.entities.User
import com.personal.peritafield.features.auth.domain.usescases.LogoutUseCase
import com.personal.peritafield.features.auth.domain.usescases.ObserveSessionUseCase
import com.personal.peritafield.features.sync.domain.repositories.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val user: User) : SessionState
}

/** Decide si la app muestra Login o el contenido, y enciende/apaga la sincronización según la sesión. */
@HiltViewModel
class SessionViewModel @Inject constructor(
    observeSession: ObserveSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val scheduler: SyncScheduler,
) : ViewModel() {

    val state: StateFlow<SessionState> = observeSession()
        .onEach { user -> if (user != null) { scheduler.schedulePeriodic(); scheduler.syncSoon() } else scheduler.cancelAll() }
        .map { user -> if (user != null) SessionState.LoggedIn(user) else SessionState.LoggedOut }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionState.Loading)

    fun logout() {
        viewModelScope.launch { logoutUseCase() }
    }
}
