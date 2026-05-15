package com.nimmaguru.app.utils

import android.content.Context
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment

/**
 * Extension function to simplify showing Toast messages in Context.
 */
fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

/**
 * Extension function to simplify showing Toast messages in Fragments.
 */
fun Fragment.toast(message: String) {
    requireContext().toast(message)
}

/**
 * Extension function to show a view.
 */
fun View.show() {
    this.visibility = View.VISIBLE
}

/**
 * Extension function to hide a view.
 */
fun View.hide() {
    this.visibility = View.GONE
}

/**
 * Adds a bouncy click animation to any View.
 */
fun View.applyClickAnimation() {
    this.animate()
        .scaleX(0.95f)
        .scaleY(0.95f)
        .setDuration(100)
        .withEndAction {
            this.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(100)
                .start()
        }
        .start()
}
