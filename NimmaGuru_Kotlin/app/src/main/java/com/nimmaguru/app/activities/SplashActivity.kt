package com.nimmaguru.app.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.nimmaguru.app.MainActivity
import com.nimmaguru.app.R
import com.nimmaguru.app.auth.ProfileSetupActivity
import com.nimmaguru.app.databinding.ActivitySplashBinding
import com.nimmaguru.app.utils.LocaleHelper
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.utils.ThemeHelper

/**
 * Splash Screen for Demo Mode.
 * Bypasses Firebase for maximum stability during presentation.
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var preferenceManager: PreferenceManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeHelper.applyTheme(this)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        preferenceManager = PreferenceManager(this)

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.tvAppName.visibility = View.VISIBLE
        binding.tvAppName.startAnimation(fadeIn)
        binding.tvSlogan.visibility = View.VISIBLE
        binding.tvSlogan.startAnimation(fadeIn)

        Handler(Looper.getMainLooper()).postDelayed({
            checkDemoSession()
        }, 2000)
    }

    private fun checkDemoSession() {
        if (preferenceManager.isLoggedIn()) {
            // Local session exists, go to Dashboard
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            // No local session, go to Login
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}
