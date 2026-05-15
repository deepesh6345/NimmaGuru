package com.nimmaguru.app.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.nimmaguru.app.R
import com.nimmaguru.app.activities.LoginActivity
import com.nimmaguru.app.utils.LocaleHelper
import com.nimmaguru.app.utils.PreferenceManager

class LanguageActivity : AppCompatActivity() {
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)
        preferenceManager = PreferenceManager(this)

        findViewById<Button>(R.id.btnEnglish).setOnClickListener { setLangAndNavigate("en") }
        findViewById<Button>(R.id.btnKannada).setOnClickListener { setLangAndNavigate("kn") }
        findViewById<Button>(R.id.btnHindi).setOnClickListener { setLangAndNavigate("hi") }
        findViewById<Button>(R.id.btnTamil).setOnClickListener { setLangAndNavigate("ta") }
        findViewById<Button>(R.id.btnTelugu).setOnClickListener { setLangAndNavigate("te") }
    }

    private fun setLangAndNavigate(langCode: String) {
        preferenceManager.setLanguage(langCode)
        LocaleHelper.setLocale(this, langCode)
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
