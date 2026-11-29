package com.personal.peritafield.features.cases.domain.entities

import com.personal.peritafield.core.common.GeoPoint
import com.personal.peritafield.core.common.SyncState

enum class CaseStatus { OPEN, CLOSED }

/** Expediente pericial. Las fechas son epoch en milisegundos. */
data class Case(
    val id: String,
    val folio: String,
    val title: String,
    val description: String?,
    val status: CaseStatus,
    val openedAt: Long,
    val closedAt: Long?,
    val location: GeoPoint?,
    val evidenceCount: Int,
    val photoCount: Int,
    val audioCount: Int,
    val syncState: SyncState,
    val syncError: String? = null,
) {
    val isOpen: Boolean get() = status == CaseStatus.OPEN
}

/** Datos que captura el usuario al abrir un expediente. */
data class NewCase(
    val title: String,
    val description: String?,
    val location: GeoPoint?,
)

/** Filtro de la lista: texto (folio o título) y estados a mostrar. */
data class CaseFilter(
    val query: String = "",
    val statuses: Set<CaseStatus> = CaseStatus.entries.toSet(),
)
