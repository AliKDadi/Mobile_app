package com.example.studentportal

import android.content.Intent
import android.annotation.SuppressLint
import android.os.Bundle
import android.graphics.Typeface
import android.text.InputType
import android.util.Patterns
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentportal.databinding.ActivityLoginBinding

/**
 * Screen 1: Login Page (entry point).
 *
 * Behaviour:
 *  - Validates all three fields, including a real email format check
 *    and a minimum password length.
 *  - If the email has no account yet, an administrator account is created
 *    (first-run sign up).
 *  - If the email exists, the password is verified against the database.
 *  - On success the signed-in name is saved to SharedPreferences and
 *    MainActivity is opened.
 *  - Cancel clears all three fields.
 */
class LoginActivity : AppCompatActivity() {

    companion object {
        const val PREFS = "portal_prefs"
        const val KEY_NAME = "signed_in_name"
    }

    // View Binding replaces findViewById: the generated class exposes each view
    // by its XML id, already cast to the correct type and null-checked.
    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        // The launcher activity applies the saved appearance first,
        // so the app opens in the mode the user last chose.
        ThemeManager.applySavedMode(this)

        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // No app bar to hide: the application theme is NoActionBar and the
        // login screen deliberately declares no Toolbar, so it opens clean.

        db = DatabaseHelper.getInstance(this)

        setUpPasswordToggle()

        binding.buttonSubmit.setOnClickListener { attemptLogin() }

        binding.buttonCancel.setOnClickListener {
            binding.textfieldName.setText("")
            binding.textfieldEmail.setText("")
            binding.textfieldPassword.setText("")
            binding.textfieldName.requestFocus()
        }
    }

    /**
     * Show/hide the password in place.
     *
     * The eye icon is the password field's own `drawableEnd`, not a separate
     * view, so the screen still holds exactly six views as the brief requires.
     * A touch listener checks whether the tap landed on that drawable and, if
     * so, flips the inputType between masked and visible text.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun setUpPasswordToggle() {
        var visible = false

        binding.textfieldPassword.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {

                // compoundDrawables[2] is drawableEnd. Work out where it starts.
                val icon = binding.textfieldPassword.compoundDrawables[2]
                if (icon != null) {
                    val iconStart = binding.textfieldPassword.width -
                        binding.textfieldPassword.paddingEnd - icon.bounds.width()

                    if (event.x >= iconStart) {
                        visible = !visible

                        binding.textfieldPassword.inputType =
                            if (visible) {
                                InputType.TYPE_CLASS_TEXT or
                                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                            } else {
                                InputType.TYPE_CLASS_TEXT or
                                    InputType.TYPE_TEXT_VARIATION_PASSWORD
                            }

                        // Setting inputType in code resets the typeface to
                        // monospace, so the sans-serif face is reapplied.
                        binding.textfieldPassword.typeface =
                            Typeface.create("sans-serif", Typeface.NORMAL)

                        binding.textfieldPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            0, 0,
                            if (visible) R.drawable.ic_eye_open else R.drawable.ic_eye_closed,
                            0
                        )

                        // Changing inputType resets the cursor, so send it back to the end.
                        binding.textfieldPassword.setSelection(
                            binding.textfieldPassword.text?.length ?: 0
                        )
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }
    }

    private fun attemptLogin() {
        val name = binding.textfieldName.text.toString().trim()
        val email = binding.textfieldEmail.text.toString().trim()
        val password = binding.textfieldPassword.text.toString().trim()

        // --- validation ---
        if (name.isEmpty()) {
            binding.textfieldName.error = getString(R.string.err_login_name)
            binding.textfieldName.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.textfieldEmail.error = getString(R.string.err_login_email)
            binding.textfieldEmail.requestFocus()
            return
        }
        if (password.length < 4) {
            binding.textfieldPassword.error = getString(R.string.err_login_password)
            binding.textfieldPassword.requestFocus()
            return
        }

        // --- authenticate or create ---
        if (db.userExists(email)) {
            if (!db.checkLogin(email, password)) {
                binding.textfieldPassword.error = getString(R.string.err_wrong_password)
                binding.textfieldPassword.requestFocus()
                Toast.makeText(this, R.string.msg_login_failed, Toast.LENGTH_SHORT).show()
                return
            }
            Toast.makeText(this, getString(R.string.msg_welcome_back, name), Toast.LENGTH_SHORT).show()
        } else {
            if (!db.createUser(name, email, password)) {
                Toast.makeText(this, R.string.msg_account_failed, Toast.LENGTH_SHORT).show()
                return
            }
            Toast.makeText(this, getString(R.string.msg_account_created, name),
                Toast.LENGTH_SHORT).show()
        }

        // Remember who signed in, so the dashboard can greet them
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
            .putString(KEY_NAME, name)
            .apply()

        startActivity(Intent(this, MainActivity::class.java))
        overridePendingTransition(R.anim.slide_in_right, R.anim.fade_out)
        finish()
    }
}
