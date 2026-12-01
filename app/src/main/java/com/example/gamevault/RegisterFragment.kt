package com.example.gamevault

import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class RegisterFragment : Fragment(R.layout.fragment_register) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val nav = findNavController()
        val auth = FirebaseAuth.getInstance()

        val tilUsername = view.findViewById<TextInputLayout>(R.id.tilUsername)
        val tilEmail = view.findViewById<TextInputLayout>(R.id.tilEmail)
        val tilPassword = view.findViewById<TextInputLayout>(R.id.tilPassword)
        val etUsername = view.findViewById<TextInputEditText>(R.id.etUsername)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val cbTerms = view.findViewById<MaterialCheckBox>(R.id.cbTerms)
        val btn = view.findViewById<MaterialButton>(R.id.btnCreateAccount)

        btn.setOnClickListener {
            tilUsername.error = null
            tilEmail.error = null
            tilPassword.error = null

            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (username.length < 2) {
                tilUsername.error = "Enter at least 2 characters"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Enter a valid email address"
                return@setOnClickListener
            }
            if (!isPasswordStrong(password)) {
                tilPassword.error = "Use at least 8 characters with a number and a symbol"
                return@setOnClickListener
            }
            if (!cbTerms.isChecked) {
                cbTerms.error = "Please accept the terms"
                return@setOnClickListener
            }

            btn.isEnabled = false
            btn.text = "Creating..."
            auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (!isAdded || this.view == null) return@addOnCompleteListener
                if (!task.isSuccessful) {
                    btn.isEnabled = true
                    btn.text = "Create account"
                    tilEmail.error = AuthErrors.message(task.exception)
                    return@addOnCompleteListener
                }
                val update = UserProfileChangeRequest.Builder().setDisplayName(username).build()
                // Go on even if saving the display name fails; the account already exists.
                task.result.user?.updateProfile(update)?.addOnCompleteListener {
                    if (isAdded && this.view != null) {
                        nav.navigate(R.id.action_register_to_discover)
                    }
                } ?: nav.navigate(R.id.action_register_to_discover)
            }
        }

        view.findViewById<View>(R.id.tvLogin).setOnClickListener {
            nav.popBackStack()
        }
    }

    private fun isPasswordStrong(p: String) =
        p.length >= 8 && p.any { it.isDigit() } && p.any { !it.isLetterOrDigit() }
}
