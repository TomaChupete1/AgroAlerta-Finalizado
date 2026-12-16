package com.example.agroalerta.data

import java.security.MessageDigest
import java.util.UUID

fun nuevaSal(): String = UUID.randomUUID().toString()

fun hashClave(clave: String, sal: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest((sal + clave).toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}