package com.example.studentportal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.studentportal.databinding.FragmentRegisterBinding

/**
 * Screen 3: Student Registration Form.
 *
 * Exactly five views, as required: a title TextView, three EditText fields
 * (full name, enrolled course, numeric age) and the Register Student button.
 *
 * The course EditText is not typed into. It is marked focusable="false" in the
 * layout and opens a single-choice dialog listing the department catalogue, so
 * the value written to the database always matches a real course.
 */
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper

    /** Index of the currently selected course, or -1 if none chosen yet. */
    private var selectedCourse = -1

    companion object {
        /** Key used to preserve the chosen course across configuration changes. */
        private const val STATE_COURSE = "selected_course"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        db = DatabaseHelper.getInstance(requireContext())

        // Restore the chosen course after a rotation or a theme change, which
        // recreate the fragment. The EditText restores its own text, so without
        // this the field would look filled while the index had reset to -1.
        savedInstanceState?.let {
            selectedCourse = it.getInt(STATE_COURSE, -1)
        }

        binding.edittextCourse.setOnClickListener { showCoursePicker() }
        binding.buttonRegister.setOnClickListener { registerStudent() }

        return binding.root
    }

    /** Single-choice dialog listing the shared course catalogue. */
    private fun showCoursePicker() {
        val courses = CourseCatalogue.courses(requireContext())

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.select_course)
            .setSingleChoiceItems(
                courses, selectedCourse
            ) { dialog, which ->
                selectedCourse = which
                binding.edittextCourse.setText(courses[which])
                binding.edittextCourse.error = null
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun registerStudent() {
        val name = binding.edittextFullName.text.toString().trim()
        val ageText = binding.edittextAge.text.toString().trim()

        if (name.isEmpty()) {
            binding.edittextFullName.error = getString(R.string.err_name)
            binding.edittextFullName.requestFocus()
            return
        }

        // The course can only have been set by the picker, so validating the
        // index is enough — no string matching is required.
        val courses = CourseCatalogue.courses(requireContext())
        if (selectedCourse !in courses.indices) {
            binding.edittextCourse.error = getString(R.string.err_course)
            showCoursePicker()
            return
        }
        val course = courses[selectedCourse]

        if (ageText.isEmpty()) {
            binding.edittextAge.error = getString(R.string.err_age_empty)
            binding.edittextAge.requestFocus()
            return
        }

        // toIntOrNull returns null instead of throwing on invalid input,
        // so no try/catch is needed.
        val age = ageText.toIntOrNull()
        if (age == null) {
            binding.edittextAge.error = getString(R.string.err_age_number)
            binding.edittextAge.requestFocus()
            return
        }
        if (age !in 16..100) {
            binding.edittextAge.error = getString(R.string.err_age_range)
            binding.edittextAge.requestFocus()
            return
        }

        if (db.addStudent(name, course, age)) {
            Toast.makeText(
                context,
                getString(R.string.msg_registered, name, course),
                Toast.LENGTH_LONG
            ).show()

            binding.edittextFullName.setText("")
            binding.edittextCourse.setText("")
            binding.edittextAge.setText("")
            selectedCourse = -1
            binding.edittextFullName.requestFocus()
        } else {
            Toast.makeText(context, R.string.msg_save_failed, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_COURSE, selectedCourse)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
