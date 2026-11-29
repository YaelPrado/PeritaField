package com.personal.peritafield.features.cases.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.peritafield.core.common.userMessage
import com.personal.peritafield.core.navigation.NavArgs
import com.personal.peritafield.features.cases.domain.entities.Case
import com.personal.peritafield.features.cases.domain.usescases.CloseCaseUseCase
import com.personal.peritafield.features.cases.domain.usescases.ObserveCaseUseCase
import com.personal.peritafield.features.evidences.domain.entities.Evidence
import com.personal.peritafield.features.evidences.domain.usescases.ObserveEvidencesUseCase
import com.personal.peritafield.features.sync.domain.usescases.RetryFailedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CaseDetailUiState(
    val case: Case? = null,
    val evidences: List<Evidence> = emptyList(),
    val isLoading: Boolean = true,
    val isClosing: Boolean = false,
    val error: String? = null,
) {
    val notFound: Boolean get() = !isLoading && case == null
    /** Se puede capturar solo si está abierto. */
    val canCapture: Boolean get() = case?.isOpen == true
    val canClose: Boolean get() = case?.isOpen == true && !isClosing
}

@HiltViewModel
class CaseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCase: ObserveCaseUseCase,
    observeEvidences: ObserveEvidencesUseCase,
    private val closeCase: CloseCaseUseCase,
    private val retryFailed: RetryFailedUseCase,
) : ViewModel() {

    private val caseId: String = checkNotNull(savedStateHandle[NavArgs.CASE_ID]) { "Falta el id del expediente" }
    private val transient = MutableStateFlow(Pair(false, null as String?))   // (cerrando, error)

    val state: StateFlow<CaseDetailUiState> = combine(
        observeCase(caseId), observeEvidences(caseId), transient,
    ) { case, evidences, (closing, error) ->
        CaseDetailUiState(case, evidences, isLoading = false, isClosing = closing, error = error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CaseDetailUiState())

    fun close() {
        if (transient.value.first) return
        transient.value = true to null
        viewModelScope.launch {
            val error = closeCase(caseId).exceptionOrNull()?.userMessage()
            transient.value = false to error
        }
    }

    fun retryFailedItems() {
        viewModelScope.launch { retryFailed() }
    }

    fun errorShown() = transient.update { it.first to null }
}
