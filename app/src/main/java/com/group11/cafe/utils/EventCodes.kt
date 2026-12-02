package com.group11.cafe.utils

import java.security.SecureRandom

object EventCodes {
    private const val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val random = SecureRandom()

    fun generate() = buildString {
        repeat(6) { append(alphabet[random.nextInt(alphabet.length)]) }
    }

    fun valid(code: String) = code.length == 6 && code.all { it in alphabet }
}
