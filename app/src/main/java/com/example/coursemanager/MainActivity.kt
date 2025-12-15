package com.example.coursemanager

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.coursemanager.databinding.ActivityMainBinding
import com.example.coursemanager.ui.AddEditFragment
import com.example.coursemanager.ui.CourseDetailsFragment
import com.example.coursemanager.ui.CourseListFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), Navigator {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(binding.container.id, CourseListFragment(), "CourseList")
                .commit()
        }
    }

    override fun navigateToAddEdit(courseId: Long?) {
        val frag = AddEditFragment.newInstance(courseId)
        supportFragmentManager.beginTransaction()
            .replace(binding.container.id, frag)
            .addToBackStack("AddEdit")
            .commit()
    }

    override fun navigateToDetails(courseId: Long) {
        val frag = CourseDetailsFragment.newInstance(courseId)
        supportFragmentManager.beginTransaction()
            .replace(binding.container.id, frag)
            .addToBackStack("Details")
            .commit()
    }
}

interface Navigator {
    fun navigateToAddEdit(courseId: Long? = null)
    fun navigateToDetails(courseId: Long)
}