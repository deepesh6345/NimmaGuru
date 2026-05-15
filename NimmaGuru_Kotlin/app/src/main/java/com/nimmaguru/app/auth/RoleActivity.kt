package com.nimmaguru.app.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.nimmaguru.app.R

class RoleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role)

        val btnGuru = findViewById<Button>(R.id.btnGuru)
        val btnStudent = findViewById<Button>(R.id.btnStudent)

        btnGuru.setOnClickListener { navigateToProfileSetup("Guru") }
        btnStudent.setOnClickListener { navigateToProfileSetup("Student") }
    }

    private fun navigateToProfileSetup(role: String) {
        val intent = Intent(this, ProfileSetupActivity::class.java)
        intent.putExtra("USER_ROLE", role)
        startActivity(intent)
        finish()
    }
}
