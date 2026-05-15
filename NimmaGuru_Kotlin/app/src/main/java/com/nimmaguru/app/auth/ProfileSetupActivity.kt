package com.nimmaguru.app.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nimmaguru.app.MainActivity
import com.nimmaguru.app.R
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.Constants
import com.nimmaguru.app.utils.PreferenceManager

class ProfileSetupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var preferenceManager: PreferenceManager
    private var selectedRole: String = "Student"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_setup)

        auth = Firebase.auth
        db = Firebase.firestore
        preferenceManager = PreferenceManager(this)

        val cardStudent = findViewById<MaterialCardView>(R.id.cardStudent)
        val cardGuru = findViewById<MaterialCardView>(R.id.cardGuru)
        
        val tvSetupGreeting = findViewById<TextView>(R.id.tvSetupGreeting)
        val tvSetupInstructions = findViewById<TextView>(R.id.tvSetupInstructions)
        
        val tilField1 = findViewById<TextInputLayout>(R.id.tilField1)
        val tilField2 = findViewById<TextInputLayout>(R.id.tilField2)
        val tilField3 = findViewById<TextInputLayout>(R.id.tilField3)
        val tilField4 = findViewById<TextInputLayout>(R.id.tilField4)
        
        val etField1 = findViewById<TextInputEditText>(R.id.etField1) 
        val etField2 = findViewById<TextInputEditText>(R.id.etField2)
        val etField3 = findViewById<TextInputEditText>(R.id.etField3)
        val etField4 = findViewById<TextInputEditText>(R.id.etField4)
        
        val btnSaveSetup = findViewById<Button>(R.id.btnSaveSetup)

        fun updateUI() {
            if (selectedRole == "Guru") {
                cardGuru.strokeWidth = 2 * resources.displayMetrics.density.toInt()
                cardGuru.setStrokeColor(ContextCompat.getColorStateList(this, R.color.primary))
                cardStudent.strokeWidth = 0
                
                tilField2.hint = "Community Center Location"
                tilField3.hint = "Skills / Subjects (comma separated)"
                tilField4.hint = "Available Hours (e.g. Weekends 10am-12pm)"
            } else {
                cardStudent.strokeWidth = 2 * resources.displayMetrics.density.toInt()
                cardStudent.setStrokeColor(ContextCompat.getColorStateList(this, R.color.primary))
                cardGuru.strokeWidth = 0
                
                tilField2.hint = "City / Area"
                tilField3.hint = "Age / Grade Level (e.g. 10th Standard)"
                tilField4.hint = "Subjects of Interest (comma separated)"
            }
        }
        
        updateUI()

        cardStudent.setOnClickListener {
            selectedRole = "Student"
            updateUI()
        }

        cardGuru.setOnClickListener {
            selectedRole = "Guru"
            updateUI()
        }

        btnSaveSetup.setOnClickListener {
            btnSaveSetup.isEnabled = false
            val name = etField1.text.toString().trim()
            val field2 = etField2.text.toString().trim()
            val field3 = etField3.text.toString().trim()
            val field4 = etField4.text.toString().trim()

            if (name.isBlank()) {
                Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show()
                btnSaveSetup.isEnabled = true
                return@setOnClickListener
            }

            val uid = auth.currentUser?.uid
            if (uid == null) {
                Toast.makeText(this, "Not authenticated", Toast.LENGTH_SHORT).show()
                btnSaveSetup.isEnabled = true
                return@setOnClickListener
            }

            val email = auth.currentUser?.email ?: ""

            val user = if (selectedRole == "Guru") {
                val skillsList = field3.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                User(
                    uid = uid,
                    fullName = name,
                    email = email,
                    role = selectedRole,
                    location = field2,
                    skills = skillsList,
                    hours = field4,
                    profileCompleted = true
                )
            } else {
                val interestsList = field4.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                User(
                    uid = uid,
                    fullName = name,
                    email = email,
                    role = selectedRole,
                    village = field2,
                    grade = field3,
                    interests = interestsList,
                    profileCompleted = true
                )
            }

            Toast.makeText(this, "Saving Profile...", Toast.LENGTH_SHORT).show()
            
            // DEMO MODE FIX: Save locally and navigate immediately
            // This prevents the app from getting stuck if Firestore backend doesn't exist
            preferenceManager.saveUser(user)
            
            db.collection(Constants.USERS_COLLECTION).document(uid).set(user)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Cloud Sync Successful", Toast.LENGTH_SHORT).show()
                    } else {
                        // Log failure but we already saved locally
                        android.util.Log.e("ProfileSetup", "Firestore Save Failed: ${task.exception?.message}")
                    }
                }
            
            // Navigate regardless of Firestore success to keep the demo moving
            finishSetup()
        }
    }

    private fun finishSetup() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
