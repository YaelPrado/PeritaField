package com.personal.peritafield.features.auth.data.repositories

import com.personal.peritafield.core.network.ApiCaller
import com.personal.peritafield.core.storage.SessionStorage
import com.personal.peritafield.features.auth.data.datasources.remote.api.AuthApi
import com.personal.peritafield.features.auth.data.datasources.remote.mapper.toStoredSession
import com.personal.peritafield.features.auth.data.datasources.remote.models.LoginRequest
import com.personal.peritafield.features.auth.data.datasources.remote.models.RegisterRequest
import com.personal.peritafield.features.auth.domain.entities.User
import com.personal.peritafield.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val apiCaller: ApiCaller,
    private val session: SessionStorage,
) : AuthRepository {

    override val currentUser: Flow<User?> =
        session.session.map { it?.let { s -> User(s.userId, s.name, s.email) } }

    override suspend fun login(email: String, password: String): Result<User> =
        apiCaller.call { api.login(LoginRequest(email, password)) }.persist()

    override suspend fun register(name: String, email: String, password: String): Result<User> =
        apiCaller.call { api.register(RegisterRequest(name, email, password)) }.persist()

    override suspend fun logout() {
        // Si no hay red, igual se cierra la sesión local; el token del servidor caducará solo.
        apiCaller.call { api.logout() }
        session.clear()
        // Los expedientes quedan en el teléfono (están ligados al usuario); no se borran evidencias al salir.
    }

    private suspend fun Result<com.personal.peritafield.features.auth.data.datasources.remote.models.AuthResponse>.persist(): Result<User> =
        mapCatching { response ->
            session.save(response.toStoredSession())
            User(response.user.id, response.user.name, response.user.email)
        }
}
