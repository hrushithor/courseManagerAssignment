package com.example.coursemanager.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coursemanager.MainActivity
import com.example.coursemanager.R
import com.example.coursemanager.data.local.entities.CategoryEntity
import com.example.coursemanager.databinding.FragmentCourseListBinding
import com.example.coursemanager.ui.adapter.CourseAdapter
import com.example.coursemanager.ui.viewmodel.CourseListViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CourseListFragment : Fragment() {
    private var _b: FragmentCourseListBinding? = null
    private val b get() = _b!!
    private val vm: CourseListViewModel by viewModels()
    private lateinit var adapter: CourseAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) : View {
        _b = FragmentCourseListBinding.inflate(inflater, container, false)
        return b.root
    }

    @SuppressLint("UnsafeRepeatOnLifecycleDetector")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = CourseAdapter { course ->
            (activity as MainActivity).navigateToDetails(course.id)
        }
        b.rvCourses.layoutManager = LinearLayoutManager(requireContext())
        b.rvCourses.adapter = adapter

        b.fabAdd.setOnClickListener {
            (activity as MainActivity).navigateToAddEdit(null)
        }

        b.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                vm.setQuery(newText ?: "")
                return true
            }
        })

        // categories spinner: we'll show "All" only for now; full wiring below
        lifecycleScope.launchWhenStarted {
            // fetch categories from repository via use-case quick call
            val names = arrayListOf("All")
            // For a quick UX: try to fetch categories from AddEditViewModel or repository - simplified here
            val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            b.spinnerCategories.adapter = spinnerAdapter
            b.spinnerCategories.setSelection(0)
            b.spinnerCategories.setOnItemSelectedListener(object: android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    vm.setCategoryFilter(null) // All
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            })
        }

        /*lifecycleScope.launchWhenStarted {
            vm.uiState.collectLatest { list ->
                adapter.submitList(list)
                b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }*/

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(
                androidx.lifecycle.Lifecycle.State.STARTED
            ) {
                vm.uiState.collectLatest { list ->
                    android.util.Log.d(
                        "COURSE_DEBUG",
                        "UI received list size=${list.size}"
                    )
                    adapter.submitList(list)
                    b.tvEmpty.visibility =
                        if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }


        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.uiState.collect { list ->
                    Log.d("COURSE_DEBUG", "UI received list size=${list.size}")
                    adapter.submitList(list)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView(); _b = null
    }
}