package com.example.gamevault

import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar

/** Shows a snackbar above the bottom navigation when it is visible. */
fun Fragment.showSnack(text: String, actionLabel: String? = null, action: (() -> Unit)? = null) {
    val root = view ?: return
    val snack = Snackbar.make(root, text, Snackbar.LENGTH_LONG)
    val nav = activity?.findViewById<View>(R.id.bottomNav)
    if (nav != null && nav.isVisible) snack.anchorView = nav
    if (actionLabel != null && action != null) snack.setAction(actionLabel) { action() }
    snack.show()
}
