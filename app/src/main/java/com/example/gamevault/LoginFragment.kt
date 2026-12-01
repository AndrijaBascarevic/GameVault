package com.example.gamevault

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment(R.layout.fragment_login) {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val nav = findNavController()

        val tilEmail = view.findViewById<TextInputLayout>(R.id.tilEmail)
        val tilPassword = view.findViewById<TextInputLayout>(R.id.tilPassword)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = view.findViewById<MaterialButton>(R.id.btnLogin)
        val btnGuest = view.findViewById<MaterialButton>(R.id.btnGuest)

        fun setLoading(loading: Boolean) {
            btnLogin.isEnabled = !loading
            btnGuest.isEnabled = !loading
            btnLogin.text = if (loading) "Logging in..." else "Log in"
        }

        btnLogin.setOnClickListener {
            tilEmail.error = null
            tilPassword.error = null
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Enter a valid email address"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                tilPassword.error = "Enter your password"
                return@setOnClickListener
            }

            setLoading(true)
            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (!isAdded || this.view == null) return@addOnCompleteListener
                setLoading(false)
                if (task.isSuccessful) {
                    nav.navigate(R.id.action_login_to_discover)
                } else {
                    tilPassword.error = AuthErrors.message(task.exception)
                }
            }
        }

        view.findViewById<View>(R.id.tvForgot).setOnClickListener {
            tilEmail.error = null
            val email = etEmail.text.toString().trim()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Enter your email first"
                return@setOnClickListener
            }
            auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
                if (!isAdded) return@addOnCompleteListener
                val msg = if (task.isSuccessful) {
                    "If an account exists, a reset link was sent."
                } else {
                    AuthErrors.message(task.exception)
                }
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            }
        }

        btnGuest.setOnClickListener {
            auth.signOut() // guests have no account
            nav.navigate(R.id.action_login_to_discover)
        }
        view.findViewById<View>(R.id.tvCreateAccount).setOnClickListener {
            nav.navigate(R.id.action_login_to_register)
        }
    }
}
