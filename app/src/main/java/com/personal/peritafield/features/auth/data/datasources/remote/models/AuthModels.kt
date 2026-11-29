package com.personal.peritafield.features.auth.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable data class LoginRequest(val email: String, val password: String)
@Serializable data class RegisterRequest(val name: String, val email: String, val password: String)
@Serializable data class LogoutRequest(val refreshToken: String? = null)

@Serializable data class UserDto(val id: String, val name: String, val email: String)

@Serializable
data class AuthResponse(val token: String, val refreshToken: String, val user: UserDto)
