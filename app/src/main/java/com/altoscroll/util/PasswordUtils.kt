package com.altoscroll.util
import java.security.MessageDigest
object PasswordUtils {
    fun sha256(v: String): String = MessageDigest.getInstance("SHA-256").digest(v.toByteArray()).joinToString("") { "%02x".format(it) }
}
