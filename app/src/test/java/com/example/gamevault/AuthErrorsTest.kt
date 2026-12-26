package com.example.gamevault

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorsTest {

    @Test
    fun testFirebaseAuthenticationErrorMessages() {
        println("--------------------------------------------------")
        println("[TEST 4/13] Firebase greške: Prijavljivanje i Duplikat naloga (AuthErrors)")
        println("[OPIS] Prevodi Firebase izuzetke za nepostojećeg korisnika, pogrešnu lozinku i već postojeći email u korisničke poruke.")

        val invalidUserEx = FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "User not found")
        val invalidCredsEx = FirebaseAuthInvalidCredentialsException("ERROR_INVALID_CREDENTIALS", "Invalid credentials")
        val collisionEx = FirebaseAuthUserCollisionException("ERROR_EMAIL_EXISTS", "Email in use")

        assertEquals("Wrong email or password.", AuthErrors.message(invalidUserEx))
        assertEquals("Wrong email or password.", AuthErrors.message(invalidCredsEx))
        assertEquals("An account with this email already exists.", AuthErrors.message(collisionEx))

        println("[STATUS] USPEŠNO - Poruke za greške pri prijavi i dupliranom nalogu su ispravno prevedene.")
        println("--------------------------------------------------")
    }

    @Test
    fun testFirebasePasswordAndNetworkErrors() {
        println("--------------------------------------------------")
        println("[TEST 5/13] Firebase greške: Slabija lozinka i Mreža (AuthErrors)")
        println("[OPIS] Prevodi izuzetke za slabu lozinku sa servera i za nedostatak internet konekcije.")

        val weakPasswordEx = FirebaseAuthWeakPasswordException("ERROR_WEAK_PASSWORD", "Weak password", "Short")
        val networkEx = FirebaseNetworkException("No network")

        assertEquals("Password is too weak.", AuthErrors.message(weakPasswordEx))
        assertEquals("No internet connection.", AuthErrors.message(networkEx))

        println("[STATUS] USPEŠNO - Poruke za slabu lozinku i grešku mreže su ispravne.")
        println("--------------------------------------------------")
    }

    @Test
    fun testUnknownAndNullFirebaseErrors() {
        println("--------------------------------------------------")
        println("[TEST 6/13] Firebase greške: Nepoznati i null izuzeci (AuthErrors)")
        println("[OPIS] Proverava fallback mehanizam koji vraća generičku poruku o grešci kada nastane neočekivani izuzetak ili null.")

        val unknownEx = IllegalStateException("Neočekivana sistemska greška")

        assertEquals("Something went wrong. Please try again.", AuthErrors.message(unknownEx))
        assertEquals("Something went wrong. Please try again.", AuthErrors.message(null))

        println("[STATUS] USPEŠNO - Fallback poruka za nepoznate greške radi ispravno.")
        println("--------------------------------------------------")
    }
}
