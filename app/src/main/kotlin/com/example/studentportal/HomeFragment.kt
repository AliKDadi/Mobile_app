package com.example.studentportal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.studentportal.databinding.FragmentHomeBinding

/**
 * Screen 2: Dashboard Home.
 *
 * Administrator overview of the portal. The layout keeps exactly three views;
 * the two existing TextViews are populated at runtime:
 *
 *   header    - greets the signed-in administrator
 *   paragraph - university motto, the total number of student records held,
 *               and the most recent registrations
 *
 * onResume() is used so the totals refresh the moment the administrator
 * returns to this tab after registering a student.
 */
class HomeFragment : Fragment() {

    companion object {
        private const val RECENT_LIMIT = 10
    }

    // Nullable backing field: fragment views are destroyed before the fragment
    // itself, so the binding must be released in onDestroyView to avoid a leak.
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        db = DatabaseHelper.getInstance(requireContext())
        return binding.root
    }

    override fun onResume() {
        super.onResume()

        val prefs = requireContext().getSharedPreferences(LoginActivity.PREFS, 0)
        val admin = prefs.getString(LoginActivity.KEY_NAME, "Administrator")

        // Hero banner: university name with the motto beneath it, overlaid
        // on the campus photograph.
        binding.textviewSchoolName.text =
            "${getString(R.string.school_name)}\n${getString(R.string.school_motto)}"

        val count = db.getStudentCount()

        // Information panel: a heading, who is signed in, how many student
        // records are held, and a preview of the most recent registrations.
        val body = StringBuilder()
        body.append(getString(R.string.dash_heading))
            .append("\n\n")
            .append(getString(R.string.dash_admin, admin))
            .append("\n")
            .append(
                if (count == 1) getString(R.string.dash_records_one)
                else getString(R.string.dash_records_many, count)
            )

        if (count > 0) {
            body.append("\n\n").append(getString(R.string.dash_recent))
            db.getAllStudents().take(RECENT_LIMIT).forEach { record ->
                body.append("\n\u2022 ").append(record)
            }
        } else {
            body.append("\n\n").append(getString(R.string.dash_empty))
        }

        binding.textviewSchoolMotto.text = body.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
