package com.nimmaguru.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.firebase.messaging.FirebaseMessaging
import com.nimmaguru.app.databinding.ActivityMainBinding
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.fragments.*
import com.nimmaguru.app.utils.Constants
import com.nimmaguru.app.utils.LocaleHelper
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.utils.ThemeHelper
import com.nimmaguru.app.utils.toast

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var preferenceManager: PreferenceManager
    private var userRole: String = "Student"

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean -> }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeHelper.applyTheme(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferenceManager = PreferenceManager(this)

        askNotificationPermission()
        
        // Load initial dashboard based on local session
        setupRoleBasedNavigation()
    }

    private fun setupRoleBasedNavigation() {
        val cachedUser = preferenceManager.getUser()
        if (cachedUser != null) {
            applyNavigation(cachedUser.role)
        } else {
            // Default to Home if somehow reached without user
            applyNavigation("Student")
        }
    }

    private fun applyNavigation(role: String) {
        userRole = role
        binding.bottomNavigation.menu.clear()
        
        if (role.equals("Guru", ignoreCase = true)) {
            binding.bottomNavigation.inflateMenu(R.menu.guru_nav_menu)
            loadFragment(GuruDashboardFragment()) 
        } else {
            binding.bottomNavigation.inflateMenu(R.menu.student_nav_menu)
            loadFragment(HomeFragment())
        }
        
        setupNavigationListeners()
    }

    private fun setupNavigationListeners() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                // Student Nav
                R.id.nav_home -> loadFragment(HomeFragment())
                R.id.nav_search -> loadFragment(SearchFragment())
                R.id.nav_calendar -> loadFragment(CalendarFragment())
                R.id.nav_enrolled -> loadFragment(EnrolledClassesFragment())
                R.id.nav_profile -> loadFragment(ProfileFragment())
                
                // Guru Nav
                R.id.nav_guru_dashboard -> loadFragment(GuruDashboardFragment())
                R.id.nav_guru_students -> loadFragment(StudentRequestsFragment())
                R.id.nav_guru_classes -> loadFragment(CalendarFragment()) 
                R.id.nav_guru_earnings -> loadFragment(EarningsFragment())
                R.id.nav_guru_profile -> loadFragment(GuruProfileFragment())
            }
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
