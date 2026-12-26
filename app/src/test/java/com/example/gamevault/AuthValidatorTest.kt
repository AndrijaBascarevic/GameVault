package com.example.gamevault

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun testEmailValidation() {
        println("--------------------------------------------------")
        println("[TEST 1/13] Validacija email adrese (AuthValidator)")
        println("[OPIS] Pravilo: Email mora imati ispravan format (username@domain.extension).")

        assertTrue(AuthValidator.isValidEmail("user@example.com"))
        assertTrue(AuthValidator.isValidEmail("test.user@domain.co.rs"))

        assertFalse(AuthValidator.isValidEmail(""))
        assertFalse(AuthValidator.isValidEmail("prazno_bez_domena"))
        assertFalse(AuthValidator.isValidEmail("@bez_korisnika.com"))

        println("[STATUS] USPEŠNO - Format email adrese se ispravno proverava.")
        println("--------------------------------------------------")
    }

    @Test
    fun testPasswordStrength() {
        println("--------------------------------------------------")
        println("[TEST 2/13] Validacija jačine lozinke (AuthValidator)")
        println("[OPIS] Ograničenja za lozinku: Najmanje 8 karaktera, mora sadržati bar jedan broj i bar jedan specijalni simbol.")

        // Važeće lozinke
        assertTrue(AuthValidator.isPasswordStrong("Password123!"))
        assertTrue(AuthValidator.isPasswordStrong("GameVault#2024"))

        // Nevažeće lozinke (ne ispunjavaju uslove)
        assertFalse(AuthValidator.isPasswordStrong("Pass1!"))       // Prekratka (< 8 karaktera)
        assertFalse(AuthValidator.isPasswordStrong("Password!"))     // Nema broj
        assertFalse(AuthValidator.isPasswordStrong("Password123"))   // Nema specijalni znak

        println("[STATUS] USPEŠNO - Ograničenja za lozinku funkcionišu ispravno.")
        println("--------------------------------------------------")
    }

    @Test
    fun testUsernameValidation() {
        println("--------------------------------------------------")
        println("[TEST 3/13] Validacija korisničkog imena (AuthValidator)")
        println("[OPIS] Pravilo: Korisničko ime mora imati bar 2 neprazna karaktera.")

        assertTrue(AuthValidator.isValidUsername("Gamer1"))
        assertTrue(AuthValidator.isValidUsername("AB"))

        assertFalse(AuthValidator.isValidUsername("A"))
        assertFalse(AuthValidator.isValidUsername("   "))

        println("[STATUS] USPEŠNO - Korisničko ime se ispravno validira.")
        println("--------------------------------------------------")
    }
}
