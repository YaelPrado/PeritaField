package com.personal.peritafield.features.cases.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.peritafield.features.cases.domain.entities.Case
import com.personal.peritafield.features.cases.domain.entities.CaseFilter
import com.personal.peritafield.features.cases.domain.entities.CaseStatus
import com.personal.peritafield.features.cases.domain.usescases.ObserveCasesUseCase
import com.personal.peritafield.features.sync.domain.entities.PendingSummary
import com.personal.peritafield.features.sync.domain.usescases.ObservePendingUseCase
import com.personal.peritafield.features.sync.domain.usescases.RetryFailedUseCase
import com.personal.peritafield.features.sync.domain.usescases.SyncNowUseCase
import com.personal.peritafield.core.common.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CasesUiState(
    val cases: List<Case> = emptyList(),
    val query: String = "",
    val statuses: Set<CaseStatus> = CaseStatus.entries.toSet(),
    val pending: PendingSummary = PendingSummary(0, 0),
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    /** Mensaje de una sola vez (la pantalla lo muestra y llama [messageShown]). */
    val message: String? = null,
)

/** Dashboard "Mis expedientes": lista (desde Room), búsqueda, filtro por estado, estado de sincronización. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CasesViewModel @Inject constructor(
    observeCases: ObserveCasesUseCase,
    observePending: ObservePendingUseCase,
    private val syncNow: SyncNowUseCase,
    private val retryFailed: RetryFailedUseCase,
) : ViewModel() {

    private val filter = MutableStateFlow(CaseFilter())
    private val transient = MutableStateFlow(Pair(false, null as String?))   // (sincronizando, mensaje)

    val state: StateFlow<CasesUiState> = combine(
        filter.flatMapLatest { f -> observeCases(f) },
        filter,
        observePending(),
        transient,
    ) { cases, f, pending, (syncing, message) ->
        CasesUiState(cases, f.query, f.statuses, pending, isLoading = false, isSyncing = syncing, message = message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CasesUiState())

    fun onQueryChange(q: String) = filter.update { it.copy(query = q) }

    fun toggleStatus(status: CaseStatus) = filter.update {
        val next = if (status in it.statuses) it.statuses - status else it.statuses + status
        it.copy(statuses = next)
    }

    fun refresh() {
        if (transient.value.first) return
        transient.value = true to null
        viewModelScope.launch {
            val result = syncNow()
            val message = result.fold(
                onSuccess = { r -> if (r.stoppedOffline) "Sin conexión: se sincronizará al volver la red." else null },
                onFailure = { it.userMessage() },
            )
            transient.value = false to message
        }
    }

    fun retryFailedItems() {
        viewModelScope.launch { retryFailed() }
    }

    fun messageShown() = transient.update { it.first to null }
}
