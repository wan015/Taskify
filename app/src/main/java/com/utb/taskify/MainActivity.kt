package com.utb.taskify

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private lateinit var adapter: TaskAdapter
    private val priorityOptions = arrayOf("Tinggi", "Sedang", "Rendah")
    private val filterOptions = arrayOf("Semua", "Tinggi", "Sedang", "Rendah")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val rvTasks = findViewById<RecyclerView>(R.id.rvTasks)
        val spinnerPriorityInput = findViewById<Spinner>(R.id.spinnerPriorityInput)
        val spinnerFilter = findViewById<Spinner>(R.id.spinnerFilter)

        // 1. Inisialisasi Pilihan Dropdown Spinner UI
        spinnerPriorityInput.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, priorityOptions)
        spinnerFilter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, filterOptions)

        // 2. Setup RecyclerView Menggunakan Fitur UPDATE & DELETE Sekaligus
        adapter = TaskAdapter(
            onTaskClick = { task ->
                // AKSI UPDATE STATUS: Mengubah status boolean kebalikannya (True <-> False)
                val updatedTask = task.copy(isCompleted = !task.isCompleted)
                viewModel.update(updatedTask)
            },
            onTaskLongClick = { taskToDelete ->
                // AKSI DELETE DATA
                viewModel.delete(taskToDelete)
                Toast.makeText(this, "Tugas '${taskToDelete.title}' berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
        )
        rvTasks.adapter = adapter
        rvTasks.layoutManager = LinearLayoutManager(this)

        // 3. Setup ViewModel & Real-time LiveData
        viewModel = ViewModelProvider(this)[TaskViewModel::class.java]
        viewModel.allTasks.observe(this) { tasks ->
            adapter.setData(tasks)
        }

        // 4. Aksi Tombol Simpan (CREATE TUGAS BARU)
        btnSave.setOnClickListener {
            val titleText = etTitle.text.toString().trim()
            val selectedPriority = spinnerPriorityInput.selectedItem.toString()

            if (titleText.isNotEmpty()) {
                val newTask = Task(
                    title = titleText,
                    description = "Tugas Kuliah Teknik Informatika",
                    course = "Pemrograman 1",
                    deadline = "Juni 2026",
                    priority = selectedPriority,
                    isCompleted = false
                )
                viewModel.insert(newTask)
                etTitle.text.clear()
                Toast.makeText(this, "Tugas baru dimasukkan!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Judul tugas tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            }
        }

        // 5. Aksi Kolom Cari (PENCARIAN REAL-TIME)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    viewModel.searchTasks(query).observe(this@MainActivity) { tasks ->
                        adapter.setData(tasks)
                    }
                } else {
                    viewModel.allTasks.observe(this@MainActivity) { tasks ->
                        adapter.setData(tasks)
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 6. Aksi Dropdown Spinner (FILTER PRIORITAS)
        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedFilter = filterOptions[position]
                if (selectedFilter == "Semua") {
                    viewModel.allTasks.observe(this@MainActivity) { tasks ->
                        adapter.setData(tasks)
                    }
                } else {
                    viewModel.filterTasks(selectedFilter).observe(this@MainActivity) { filteredTasks ->
                        adapter.setData(filteredTasks)
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
}