package com.personal.peritafield.features.evidences.domain.usescases

import com.personal.peritafield.core.common.GeoPoint
import com.personal.peritafield.core.common.ValidationException
import com.personal.peritafield.features.cases.domain.repositories.CaseRepository
import com.personal.peritafield.features.evidences.domain.entities.Evidence
import com.personal.peritafield.features.evidences.domain.entities.LocationCheck
import com.personal.peritafield.features.evidences.domain.entities.NewEvidence
import com.personal.peritafield.features.evidences.domain.repositories.EvidenceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

const val MAX_PHOTOS_PER_EVIDENCE = 10          // mismo límite que la API
const val EVIDENCE_DESCRIPTION_MAX = 5000
const val CASE_RADIUS_METERS = 50.0             // supuesto: ver README

class ObserveEvidencesUseCase @Inject constructor(private val repository: EvidenceRepository) {
    operator fun invoke(caseId: String): Flow<List<Evidence>> = repository.observeEvidences(caseId)
}

class ObserveEvidenceUseCase @Inject constructor(private val repository: EvidenceRepository) {
    operator fun invoke(evidenceId: String): Flow<Evidence?> = repository.observeEvidence(evidenceId)
}

/** Avisa si el usuario está lejos del lugar del expediente. Es una advertencia, no bloquea la captura. */
class CheckEvidenceLocationUseCase @Inject constructor(private val cases: CaseRepository) {
    suspend operator fun invoke(caseId: String, current: GeoPoint?): LocationCheck {
        val caseLocation = cases.observeCase(caseId).first()?.location
        if (caseLocation == null || current == null) return LocationCheck(distanceMeters = null, withinRadius = true)
        val distance = caseLocation.distanceTo(current)
        return LocationCheck(distance, distance <= CASE_RADIUS_METERS)
    }
}

class SaveEvidenceUseCase @Inject constructor(
    private val cases: CaseRepository,
    private val evidences: EvidenceRepository,
) {
    suspend operator fun invoke(input: NewEvidence): Result<Evidence> {
        val description = input.description?.trim()?.takeIf { it.isNotEmpty() }
        val case = cases.observeCase(input.caseId).first()
            ?: return fail("case", "El expediente no existe.")
        if (!case.isOpen) return fail("case", "El expediente está cerrado y no admite más indicios.")
        if (input.photoPaths.isEmpty() && input.audioPath == null && description == null) {
            return fail("photos", "Agrega al menos una foto, un audio o una descripción.")
        }
        if (input.photoPaths.size > MAX_PHOTOS_PER_EVIDENCE) {
            return fail("photos", "Máximo $MAX_PHOTOS_PER_EVIDENCE fotos por indicio.")
        }
        if (description != null && description.length > EVIDENCE_DESCRIPTION_MAX) {
            return fail("description", "La descripción admite máximo $EVIDENCE_DESCRIPTION_MAX caracteres.")
        }
        return evidences.saveEvidence(input.copy(description = description))
    }

    private fun fail(field: String, message: String) = Result.failure<Evidence>(ValidationException(field, message))
}
