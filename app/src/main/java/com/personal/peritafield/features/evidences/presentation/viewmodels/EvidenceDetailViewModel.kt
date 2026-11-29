package com.personal.peritafield.features.evidences.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.peritafield.features.evidences.domain.entities.Evidence
import com.personal.peritafield.features.evidences.domain.usescases.ObserveEvidenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class EvidenceDetailUiState(val evidence: Evidence? = null, val isLoading: Boolean = true)

@HiltViewModel
class EvidenceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeEvidence: ObserveEvidenceUseCase,
) : ViewModel() {
    private val evidenceId: String = checkNotNull(savedStateHandle[EVIDENCE_ID_ARG]) { "Falta el id del indicio" }

    val state: StateFlow<EvidenceDetailUiState> = observeEvidence(evidenceId)
        .map { EvidenceDetailUiState(it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EvidenceDetailUiState())

    companion object {
        const val EVIDENCE_ID_ARG = "evidenceId"
    }
}
