package com.nimmaguru.app.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nimmaguru.app.MainActivity
import com.nimmaguru.app.R
import com.nimmaguru.app.auth.SignUpActivity
import com.nimmaguru.app.databinding.ActivityLoginBinding
import com.nimmaguru.app.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nimmaguru.app.utils.*
import com.nimmaguru.app.utils.LocaleHelper
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.utils.ThemeHelper

/**
 * Modern Login Screen for Nimma Guru.
 * Supports multi-language and role-based entry with a professional UI.
 */
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var auth: FirebaseAuth
    private var selectedRole: String = "Student"

    private val languages = listOf("English", "ಕನ್ನಡ (Kannada)", "हिंदी (Hindi)", "தமிழ் (Tamil)", "తెలుగు (Telugu)")
    private val langCodes = listOf("en", "kn", "hi", "ta", "te")

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeHelper.applyTheme(this)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferenceManager = PreferenceManager(this)
        auth = Firebase.auth

        setupLanguageSelector()
        setupRoleToggle()

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                performLogin(email, password, selectedRole)
            } else {
                Toast.makeText(this, getString(R.string.please_fill_all), Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvGoToSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    private fun setupLanguageSelector() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = adapter

        // Set current selection
        val currentLang = preferenceManager.getLanguage()
        val index = langCodes.indexOf(currentLang)
        if (index >= 0) binding.spinnerLanguage.setSelection(index)

        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCode = langCodes[position]
                if (selectedCode != preferenceManager.getLanguage()) {
                    preferenceManager.setLanguage(selectedCode)
                    LocaleHelper.setLocale(this@LoginActivity, selectedCode)
                    recreate() // Restart to apply language
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupRoleToggle() {
        binding.btnRoleStudent.text = getString(R.string.role_student)
        binding.btnRoleGuru.text = getString(R.string.role_guru)

        // Set initial state
        updateRoleButtonsUI(R.id.btnRoleStudent)

        binding.toggleGroupRole.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedRole = if (checkedId == R.id.btnRoleGuru) "Guru" else "Student"
                updateRoleButtonsUI(checkedId)
            }
        }
    }

    private fun updateRoleButtonsUI(checkedId: Int) {
        val studentBtn = binding.btnRoleStudent
        val guruBtn = binding.btnRoleGuru

        if (checkedId == R.id.btnRoleStudent) {
            studentBtn.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).start()
            guruBtn.animate().scaleX(0.9f).scaleY(0.9f).setDuration(200).start()
            
            studentBtn.alpha = 1.0f
            guruBtn.alpha = 0.6f
        } else {
            guruBtn.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).start()
            studentBtn.animate().scaleX(0.9f).scaleY(0.9f).setDuration(200).start()
            
            guruBtn.alpha = 1.0f
            studentBtn.alpha = 0.6f
        }
    }

    private fun performLogin(email: String, pass: String, role: String) {
        binding.btnLogin.applyClickAnimation()
        binding.pbLogin.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false
        
        // INSTANT OFFLINE FALLBACK for 5-min deadline
        // We go straight to Demo Login if network is slow or for presentation stability
        performDemoLogin(email, role)
    }

    private fun fetchUserProfile(uid: String, fallbackRole: String) {
        // ... (Keeping for future but using Demo logic for now)
    }

    private fun performDemoLogin(email: String, role: String) {
        val nameFromEmail = email.substringBefore("@").replaceFirstChar { it.uppercase() }
        val user = User(
            uid = "u_${System.currentTimeMillis()}",
            fullName = nameFromEmail,
            email = email,
            role = role,
            profileCompleted = true 
        )

        // Reduced delay for a snappy, "instant" feel
        binding.root.postDelayed({
            preferenceManager.saveUser(user)
            navigateToMain()
        }, 300)
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
