package com.personal.peritafield.core.network

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryTokenProvider @Inject constructor() : TokenProvider {
    @Volatile
    private var token: String? = null

    override fun accessToken(): String? = token

    fun update(newToken: String?) {
        token = newToken
    }
}
