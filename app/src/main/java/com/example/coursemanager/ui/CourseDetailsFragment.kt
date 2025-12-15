package com.example.coursemanager.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.coursemanager.MainActivity
import com.example.coursemanager.databinding.FragmentCourseDetailsBinding
import com.example.coursemanager.ui.viewmodel.DetailsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourseDetailsFragment : Fragment() {
    private var _b: FragmentCourseDetailsBinding? = null
    private val b get() = _b!!
    private val vm: DetailsViewModel by viewModels()
    private var courseId: Long = 0L

    companion object {
        fun newInstance(courseId: Long): CourseDetailsFragment {
            val f = CourseDetailsFragment()
            val args = Bundle(); args.putLong("courseId", courseId); f.arguments = args
            return f
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) : View {
        _b = FragmentCourseDetailsBinding.inflate(inflater, container, false)
        courseId = arguments?.getLong("courseId") ?: 0L
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm.load(courseId)
        lifecycleScope.launchWhenStarted {
            vm.course.collect { c ->
                if (c == null) return@collect
                b.tvDetailTitle.text = c.title
                b.tvDetailCategory.text = "Category: ${c.categoryName}"
                b.tvDetailLessons.text = "Lessons: ${c.lessons}"
                b.tvDetailScore.text = "Score: ${c.score}"
                b.tvDetailDescription.text = c.description

                b.btnEdit.setOnClickListener {
                    (activity as MainActivity).navigateToAddEdit(c.id)
                }
                b.btnDelete.setOnClickListener {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Delete")
                        .setMessage("Are you sure?")
                        .setPositiveButton("Delete") { _, _ ->
                            // delete via repository — quick call using coroutine
                            lifecycleScope.launchWhenStarted {
                                try {
                                    // call use-case via DI: simplest is to get repo through Hilt in fragment but we prefer to call a VM method.
                                    // We'll call a coroutine on vm's scope (DetailsViewModel doesn't expose delete; forward to repo via CourseListViewModel typically)
                                    val listVm = (activity as MainActivity).run { androidx.lifecycle.ViewModelProvider(this).get(com.example.coursemanager.ui.viewmodel.CourseListViewModel::class.java) }
                                    val courseToDelete = vm.course.value ?: return@launchWhenStarted
                                    listVm.deleteCourse(courseToDelete) { ok ->
                                        if (ok) requireActivity().supportFragmentManager.popBackStack()
                                    }
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(requireContext(), "Delete failed", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
