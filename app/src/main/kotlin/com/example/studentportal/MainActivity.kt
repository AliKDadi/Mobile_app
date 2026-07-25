package com.example.studentportal

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.studentportal.databinding.ActivityMainBinding

/**
 * Main screen after login. Hosts the three fragments (Home, Register, Courses)
 * inside a FrameLayout container, switched by the BottomNavigationView.
 * Also inflates the top app bar options menu (Settings / Logout).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply the saved appearance before the view is created,
        // so the correct colour set is used from the first frame.
        ThemeManager.applySavedMode(this)

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The application theme is NoActionBar, so the Toolbar declared in the
        // layout is registered as the activity's app bar. This is what makes
        // onCreateOptionsMenu inflate into it, and it lets the Toolbar's own
        // popupTheme control the overflow menu's appearance.
        setSupportActionBar(binding.toolbar)

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            // `when` is Kotlin's switch. Each branch returns a value,
            // so the whole expression evaluates to the Boolean the listener needs.
            when (item.itemId) {
                R.id.nav_home -> { loadFragment(HomeFragment()); true }
                R.id.nav_register -> { loadFragment(RegisterFragment()); true }
                R.id.nav_courses -> { loadFragment(CoursesFragment()); true }
                else -> false
            }
        }

        // Show the Home dashboard as the first screen after login
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }
    }

    /** Swap the fragment shown in the container, with a fade transition from res/anim. */
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    /**
     * Settings: lets the user choose the app's appearance.
     *
     * The chosen mode is saved and applied immediately. Changing the night mode
     * recreates the activity, which is how the new colour set is picked up.
     */
    private fun showAppearanceDialog() {
        val options = arrayOf(
            getString(R.string.appearance_system),
            getString(R.string.appearance_light),
            getString(R.string.appearance_dark)
        )
        val current = ThemeManager.getSavedMode(this)

        AlertDialog.Builder(this)
            .setTitle(R.string.appearance)
            .setSingleChoiceItems(options, current) { dialog, which ->
                dialog.dismiss()
                if (which != current) {
                    ThemeManager.setMode(this, which)
                    recreate()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /** Inflate the options menu (top app bar): Settings and Logout. */
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.top_app_bar_menu, menu)
        return true
    }

    /** Handle taps on the options menu items. */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                showAppearanceDialog()
                true
            }
            R.id.action_logout -> {
                // Clear the saved session, then return to the login screen.
                // FLAG_ACTIVITY_CLEAR_TASK prevents the back button from
                // returning into the portal after logging out.
                getSharedPreferences(LoginActivity.PREFS, MODE_PRIVATE)
                    .edit().clear().apply()

                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show()
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
