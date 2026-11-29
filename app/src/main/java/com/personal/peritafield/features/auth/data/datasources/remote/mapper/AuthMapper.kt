package com.personal.peritafield.features.auth.data.datasources.remote.mapper

import com.personal.peritafield.core.storage.StoredSession
import com.personal.peritafield.features.auth.data.datasources.remote.models.AuthResponse
import com.personal.peritafield.features.auth.data.datasources.remote.models.UserDto
import com.personal.peritafield.features.auth.domain.entities.User

fun UserDto.toDomain() = User(id = id, name = name, email = email)

fun AuthResponse.toStoredSession() = StoredSession(
    userId = user.id,
    name = user.name,
    email = user.email,
    accessToken = token,
    refreshToken = refreshToken,
)
