package com.example.coursemanager.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.coursemanager.databinding.FragmentAddEditBinding
import com.example.coursemanager.ui.viewmodel.AddEditViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddEditFragment : Fragment() {

    private var _b: FragmentAddEditBinding? = null
    private val b get() = _b!!
    private val vm: AddEditViewModel by viewModels()
    private var editingId: Long? = null

    companion object {
        fun newInstance(courseId: Long?): AddEditFragment {
            val f = AddEditFragment()
            val args = Bundle()
            if (courseId != null) args.putLong("courseId", courseId)
            f.arguments = args
            return f
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) : View {
        _b = FragmentAddEditBinding.inflate(inflater, container, false)
        editingId = arguments?.getLong("courseId")
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // observe categories state and populate spinner when available
        lifecycleScope.launchWhenStarted {
            vm.categories.collect { cats ->
                if (cats.isEmpty()) return@collect
                val names = cats.map { it.name }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                b.spinnerCat.adapter = adapter
            }
        }

        b.btnSave.setOnClickListener {
            val title = b.etTitle.text.toString().trim()
            val desc = b.etDescription.text.toString().trim()
            val lessons = b.etLessons.text.toString().toIntOrNull() ?: 1
            val selectedIndex = b.spinnerCat.selectedItemPosition
            val cats = vm.categories.value
            val cat = if (selectedIndex >= 0 && cats.isNotEmpty()) cats[selectedIndex] else null
            if (title.isEmpty() || cat == null) {
                // show simple error
                android.widget.Toast.makeText(requireContext(), "Title & Category required", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            vm.title.value = title
            vm.description.value = desc
            vm.lessons.value = lessons
            vm.setCategory(cat)
            /*vm.saveCourse(editingId) { ok ->
                if (ok) requireActivity().supportFragmentManager.popBackStack()
                else android.widget.Toast.makeText(requireContext(), "Save failed", android.widget.Toast.LENGTH_SHORT).show()
            }*/
            vm.saveCourse(editingId) { ok ->
                if (ok) {
                    requireActivity()
                        .supportFragmentManager
                        .popBackStack(
                            null,
                            androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE
                        )
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Save failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
