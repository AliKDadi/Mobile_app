package com.example.studentportal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.studentportal.databinding.FragmentCoursesBinding

/**
 * Screen 4: Course List.
 *
 * Contains exactly two views, as the brief requires: a section header
 * TextView and a ListView.
 *
 * Each row shows the course name above a short detail line. Because a row
 * carries two pieces of text, the list is populated with a SimpleAdapter
 * rather than an ArrayAdapter: SimpleAdapter maps named values in a Map onto
 * named view ids in the row layout, whereas an ArrayAdapter can only fill a
 * single TextView per row.
 */
class CoursesFragment : Fragment() {

    private var _binding: FragmentCoursesBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val KEY_NAME = "name"
        private const val KEY_DETAIL = "detail"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCoursesBinding.inflate(inflater, container, false)

        val names = CourseCatalogue.courses(requireContext())
        val details = CourseCatalogue.details(requireContext())

        // Pair each course with its detail line. The two arrays are declared
        // in the same order, so index n of one matches index n of the other.
        val rows = names.indices.map { i ->
            mapOf(
                KEY_NAME to names[i],
                KEY_DETAIL to details.getOrElse(i) { "" }
            )
        }

        binding.listviewCourses.adapter = SimpleAdapter(
            requireContext(),
            rows,
            R.layout.list_item_course,
            arrayOf(KEY_NAME, KEY_DETAIL),
            intArrayOf(R.id.textview_course_row, R.id.textview_course_detail)
        )

        // Make the list interactive: tapping a row reports the selection.
        binding.listviewCourses.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(context, names[position], Toast.LENGTH_SHORT).show()
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
