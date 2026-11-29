package com.personal.peritafield.features

import com.personal.peritafield.core.common.GeoPoint
import com.personal.peritafield.core.common.SyncState
import com.personal.peritafield.core.common.ValidationException
import com.personal.peritafield.features.auth.domain.usescases.LoginUseCase
import com.personal.peritafield.features.auth.domain.usescases.RegisterUseCase
import com.personal.peritafield.features.cases.domain.entities.CaseStatus
import com.personal.peritafield.features.cases.domain.entities.NewCase
import com.personal.peritafield.features.cases.domain.usescases.CloseCaseUseCase
import com.personal.peritafield.features.cases.domain.usescases.CreateCaseUseCase
import com.personal.peritafield.features.evidences.domain.entities.NewEvidence
import com.personal.peritafield.features.evidences.domain.usescases.CheckEvidenceLocationUseCase
import com.personal.peritafield.features.evidences.domain.usescases.SaveEvidenceUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun Result<*>.field(): String? = (exceptionOrNull() as? ValidationException)?.field

class AuthUseCasesTest {
    private val repo = FakeAuthRepository()

    @Test fun `login rechaza correo invalido sin llamar al servidor`() = runBlocking {
        val r = LoginUseCase(repo)("no-es-correo", "x")
        assertEquals("email", r.field()); assertEquals(0, repo.loginCalls)
    }

    @Test fun `login limpia espacios del correo`() = runBlocking {
        val r = LoginUseCase(repo)("  perito@correo.com ", "secreto")
        assertEquals("perito@correo.com", r.getOrThrow().email)
    }

    @Test fun `registro valida contrasena corta y confirmacion`() = runBlocking {
        val uc = RegisterUseCase(repo)
        assertEquals("password", uc("Ana", "a@b.com", "corta", "corta").field())
        assertEquals("confirmation", uc("Ana", "a@b.com", "12345678", "87654321").field())
        assertEquals("name", uc("  ", "a@b.com", "12345678", "12345678").field())
        assertEquals(0, repo.registerCalls)
        assertTrue(uc("Ana", "a@b.com", "12345678", "12345678").isSuccess)
    }
}

class CaseUseCasesTest {
    @Test fun `crear exige titulo y recorta textos`() = runBlocking {
        val repo = FakeCaseRepository()
        val uc = CreateCaseUseCase(repo)
        assertEquals("title", uc(NewCase("   ", null, null)).field())
        assertEquals("title", uc(NewCase("x".repeat(151), null, null)).field())
        assertTrue(uc(NewCase("  Robo  ", "   ", null)).isSuccess)
        assertEquals("Robo", repo.created?.title)
        assertNull(repo.created?.description)
    }

    @Test fun `no se cierra con indicios sin sincronizar`() = runBlocking {
        val cases = FakeCaseRepository(listOf(aCase()))
        val evidences = FakeEvidenceRepository(listOf(anEvidence(sync = SyncState.PENDING)))
        val r = CloseCaseUseCase(cases, evidences)("c1")
        assertEquals("case", r.field()); assertNull(cases.closedId)
    }

    @Test fun `no se cierra si el expediente no esta sincronizado`() = runBlocking {
        val cases = FakeCaseRepository(listOf(aCase(sync = SyncState.PENDING)))
        assertTrue(CloseCaseUseCase(cases, FakeEvidenceRepository())("c1").isFailure)
    }

    @Test fun `se cierra cuando todo esta sincronizado`() = runBlocking {
        val cases = FakeCaseRepository(listOf(aCase()))
        val r = CloseCaseUseCase(cases, FakeEvidenceRepository(listOf(anEvidence())))("c1")
        assertTrue(r.isSuccess); assertEquals("c1", cases.closedId)
    }

    @Test fun `no se cierra dos veces`() = runBlocking {
        val cases = FakeCaseRepository(listOf(aCase(status = CaseStatus.CLOSED)))
        assertTrue(CloseCaseUseCase(cases, FakeEvidenceRepository())("c1").isFailure)
    }
}

class EvidenceUseCasesTest {
    private fun input(photos: List<String> = listOf("a.jpg"), audio: String? = null, desc: String? = null) =
        NewEvidence("c1", photos, audio, 0, desc, null, null)

    @Test fun `un indicio vacio se rechaza`() = runBlocking {
        val uc = SaveEvidenceUseCase(FakeCaseRepository(listOf(aCase())), FakeEvidenceRepository())
        assertEquals("photos", uc(input(photos = emptyList())).field())
    }

    @Test fun `solo descripcion o solo audio son validos`() = runBlocking {
        val repo = FakeEvidenceRepository()
        val uc = SaveEvidenceUseCase(FakeCaseRepository(listOf(aCase())), repo)
        assertTrue(uc(input(photos = emptyList(), desc = "  nota ")).isSuccess)
        assertEquals("nota", repo.saved?.description)
        assertTrue(uc(input(photos = emptyList(), audio = "a.m4a")).isSuccess)
    }

    @Test fun `maximo diez fotos`() = runBlocking {
        val uc = SaveEvidenceUseCase(FakeCaseRepository(listOf(aCase())), FakeEvidenceRepository())
        assertEquals("photos", uc(input(photos = List(11) { "$it.jpg" })).field())
        assertTrue(uc(input(photos = List(10) { "$it.jpg" })).isSuccess)
    }

    @Test fun `expediente cerrado o inexistente no admite indicios`() = runBlocking {
        val closed = SaveEvidenceUseCase(FakeCaseRepository(listOf(aCase(status = CaseStatus.CLOSED))), FakeEvidenceRepository())
        assertEquals("case", closed(input()).field())
        val missing = SaveEvidenceUseCase(FakeCaseRepository(), FakeEvidenceRepository())
        assertEquals("case", missing(input()).field())
    }

    @Test fun `la distancia al expediente avisa fuera de 50 m`() = runBlocking {
        val base = GeoPoint(16.7500, -93.1200)
        val uc = CheckEvidenceLocationUseCase(FakeCaseRepository(listOf(aCase(location = base))))
        val near = uc("c1", GeoPoint(16.75020, -93.1200))     // ~22 m
        val far = uc("c1", GeoPoint(16.7510, -93.1200))       // ~111 m
        assertTrue(near.withinRadius); assertNotNull(near.distanceMeters)
        assertFalse(far.withinRadius)
        assertTrue(far.distanceMeters!! in 100.0..120.0)
        assertTrue(uc("c1", null).withinRadius)
    }
}
