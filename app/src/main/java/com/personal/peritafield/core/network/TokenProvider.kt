package com.personal.peritafield.core.network

/** Fuente del token JWT de la sesión. La feature de auth la implementará de forma persistente. */
interface TokenProvider {
    fun accessToken(): String?
}
