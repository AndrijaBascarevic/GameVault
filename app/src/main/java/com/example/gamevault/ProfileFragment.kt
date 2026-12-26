package com.example.gamevault

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindUser(view)
        syncSwitch()

        view.findViewById<View>(R.id.btnLogout).setOnClickListener { confirmLogout() }
        view.findViewById<View>(R.id.btnTune).setOnClickListener { showThemeDialog() }
        view.findViewById<View>(R.id.rowAccount).setOnClickListener { showAccountSettings() }
        view.findViewById<View>(R.id.rowHelp).setOnClickListener { showHelp() }

        // The cloud vault finished loading after this screen opened.
        VaultSync.changes.observe(viewLifecycleOwner) { updateStats() }
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }

    private fun updateStats() {
        val root = view ?: return
        val items = WishlistStore(requireContext()).getAll()
        root.findViewById<TextView>(R.id.tvStatVault).text = items.size.toString()
        root.findViewById<TextView>(R.id.tvStatWishlist).text =
            items.count { it.status == GameStatus.WISHLIST }.toString()
        root.findViewById<TextView>(R.id.tvStatCompleted).text =
            items.count { it.status == GameStatus.COMPLETED }.toString()
    }

    private fun bindUser(view: View) {
        val user = auth.currentUser
        val name = user?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.email?.substringBefore('@')
            ?: "Guest"

        view.findViewById<TextView>(R.id.tvName).text = name
        view.findViewById<TextView>(R.id.tvEmail).text = user?.email ?: "Not signed in"
        view.findViewById<TextView>(R.id.tvInitials).text = name
            .split(' ', '.', '_', '-')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "G" }

        val created = user?.metadata?.creationTimestamp
        view.findViewById<TextView>(R.id.tvSince).text = if (created != null) {
            "Player since " + SimpleDateFormat("MMMM yyyy", Locale.US).format(Date(created))
        } else {
            "Browsing as a guest"
        }
    }

    // ---- Theme ----

    private fun syncSwitch() {
        val switch = view?.findViewById<MaterialSwitch>(R.id.switchDark) ?: return
        switch.setOnCheckedChangeListener(null)
        switch.isChecked = ThemeManager.isNight(requireContext())
        switch.setOnCheckedChangeListener { _, checked ->
            ThemeManager.set(
                requireContext(),
                if (checked) ThemeManager.DARK else ThemeManager.LIGHT
            )
        }
    }

    private fun showThemeDialog() {
        val ctx = requireContext()
        MaterialAlertDialogBuilder(ctx)
            .setTitle("Appearance")
            .setSingleChoiceItems(ThemeManager.labels, ThemeManager.get(ctx)) { dialog, which ->
                ThemeManager.set(ctx, which)
                dialog.dismiss()
                view?.post { if (isAdded) syncSwitch() }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---- Log out ----

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Log out?")
            .setMessage("Your vault stays saved on this device and in your account.")
            .setPositiveButton("Log out") { _, _ ->
                auth.signOut()
                findNavController().navigate(R.id.action_profile_to_login)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---- Account settings ----

    private fun showAccountSettings() {
        val user = auth.currentUser
        if (user == null) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("You're browsing as a guest")
                .setMessage("Log in or create an account to manage your account settings.")
                .setPositiveButton("Log in") { _, _ ->
                    findNavController().navigate(R.id.action_profile_to_login)
                }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }
        val items = arrayOf("Change username", "Send password reset email", "Delete account")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Account settings")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> changeUsername(user)
                    1 -> sendPasswordReset(user)
                    2 -> confirmDelete(user)
                }
            }
            .show()
    }

    private fun changeUsername(user: FirebaseUser) {
        val (box, input) = inputBox("Username", initial = user.displayName)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Change username")
            .setView(box)
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString().trim()
                if (name.length < 2) {
                    toast("Enter at least 2 characters.")
                    return@setPositiveButton
                }
                val update = UserProfileChangeRequest.Builder().setDisplayName(name).build()
                user.updateProfile(update).addOnCompleteListener { task ->
                    if (!isAdded || view == null) return@addOnCompleteListener
                    if (task.isSuccessful) {
                        bindUser(requireView())
                        toast("Username updated.")
                    } else {
                        toast(AuthErrors.message(task.exception))
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun sendPasswordReset(user: FirebaseUser) {
        val email = user.email
        if (email == null) {
            toast("This account has no email address.")
            return
        }
        auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (!isAdded) return@addOnCompleteListener
            toast(if (task.isSuccessful) "Reset link sent to $email." else AuthErrors.message(task.exception))
        }
    }

    private fun confirmDelete(user: FirebaseUser) {
        val email = user.email
        if (email == null) {
            toast("This account type can't be deleted here.")
            return
        }
        val (box, password) = inputBox("Password", password = true)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete account?")
            .setMessage(
                "This permanently deletes your account and your saved games. " +
                        "Enter your password to confirm."
            )
            .setView(box)
            .setPositiveButton("Delete") { _, _ ->
                val pw = password.text.toString()
                if (pw.isEmpty()) {
                    toast("Enter your password.")
                    return@setPositiveButton
                }
                // Bound to this account's storage, so it can be cleared after the account is gone.
                val vault = WishlistStore(requireContext())
                user.reauthenticate(EmailAuthProvider.getCredential(email, pw))
                    .addOnCompleteListener { reauth ->
                        if (!isAdded) return@addOnCompleteListener
                        if (!reauth.isSuccessful) {
                            toast(AuthErrors.message(reauth.exception))
                            return@addOnCompleteListener
                        }
                        // Remove the cloud copy first, while the account can still write to it.
                        VaultSync.deleteAll {
                            user.delete().addOnCompleteListener { deleted ->
                                if (!isAdded) return@addOnCompleteListener
                                if (deleted.isSuccessful) {
                                    vault.clear()
                                    toast("Account deleted.")
                                    findNavController().navigate(R.id.action_profile_to_login)
                                } else {
                                    toast(AuthErrors.message(deleted.exception))
                                }
                            }
                        }
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---- Help & feedback ----

    private fun showHelp() {
        val items = arrayOf("Send feedback", "About GameVault")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Help & feedback")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> sendFeedback()
                    1 -> showAbout()
                }
            }
            .show()
    }

    private fun sendFeedback() {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(FEEDBACK_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, "GameVault feedback")
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            toast("No email app found.")
        }
    }

    private fun showAbout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("GameVault")
            .setMessage(
                "Version ${BuildConfig.VERSION_NAME}\n\n" +
                        "Track the games you want to play, are playing and have finished.\n\n" +
                        "Game data provided by RAWG (rawg.io)."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    // ---- Helpers ----

    private fun inputBox(
        hintText: String,
        password: Boolean = false,
        initial: String? = null
    ): Pair<FrameLayout, EditText> {
        val ctx = requireContext()
        val pad = (20 * resources.displayMetrics.density).toInt()
        val edit = EditText(ctx).apply {
            setHint(hintText)
            setSingleLine()
            inputType = if (password) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            }
            setText(initial)
        }
        val box = FrameLayout(ctx).apply {
            setPadding(pad, pad / 2, pad, 0)
            addView(
                edit,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        return box to edit
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    private companion object {
        // Change this to the address feedback should go to.
        const val FEEDBACK_EMAIL = "bascarevic.andrija22@gmail.com"
    }
}
