package com.resqai

import com.resqai.core.security.PasswordHasher
import org.junit.Assert.*
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun `hashPassword produces salted PBKDF2 hash and verifies cleanly`() {
        val raw = "ResqTest#2026"
        val hashed = PasswordHasher.hashPassword(raw)

        assertFalse(hashed.contains(raw))
        assertEquals(3, hashed.split(":").size)
        assertTrue(PasswordHasher.verifyPassword(raw, hashed))
        assertFalse(PasswordHasher.verifyPassword("WrongPass", hashed))
    }
}
