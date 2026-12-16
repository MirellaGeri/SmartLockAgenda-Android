package com.mirellageri.smartlockagenda.activities

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mirellageri.smartlockagenda.R
import com.mirellageri.smartlockagenda.data.Task
import com.mirellageri.smartlockagenda.data.TaskDAO
import com.mirellageri.smartlockagenda.databinding.ActivityTaskBinding
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class TaskActivity : AppCompatActivity() {
    lateinit var binding : ActivityTaskBinding
    lateinit var task: Task
    lateinit var taskDAO: TaskDAO
    private val hourForm = DateTimeFormatter.ofPattern("HH:mm")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        taskDAO = TaskDAO(this)
        //ver si es para editar o crear
        val id = intent.getIntExtra("TASK_ID", -1)
        val hour = intent.getStringExtra("HOUR_ID")!!.format("%02d:00")
        if (id != -1) {
            //EDIT
            task = taskDAO.findById(id)!!
            supportActionBar?.title = getString(R.string.edit_task)
            binding.titleTextField.editText?.setText(task.title)
            //binding.startDateTextField.editText?.setText(task.startTime)
            //binding.endDateTextField.editText?.setText(task.endTime)
            //binding.hour = hour
        }else{
            //CREATE
            supportActionBar?.title = "New Activity"
            task = Task(-1,hour,"","","",false)
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.rgDuration.setOnCheckedChangeListener { _, _ ->
            updateShowView()
        }
        binding.saveButton.setOnClickListener {
            saveTask(task)
        }
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    private fun updateShowView() {
        val startTime = binding.btnStartTime.text.toString().trim()
        val horaInicio = LocalTime.parse(startTime, hourForm)
        val horaFin = horaInicio.plusMinutes(getMinutes())
        binding.previewHoursTextView.text = "$startTime - ${horaFin.format(hourForm)}"
    }
    private fun getMinutes(): Long {
        return if (binding.rb30Min.isChecked) 30L else 60L
    }
    private fun saveTask(task: Task){
        val title = binding.titleTextField.editText?.text.toString().trim()
        val startTime = binding.btnStartTime.text.toString().trim()
        val startHour = LocalTime.parse(startTime,hourForm)
        val endHour = startHour.plusMinutes(getMinutes())
        val isActive = binding.switchIsActive.isChecked
        if (endHour.isBefore(startHour) && endHour != LocalTime.MIDNIGHT) {
            Toast.makeText(this, "La actividad no puede pasar de las 23:59", Toast.LENGTH_SHORT).show()
            return
        }
        if (title.isEmpty()){
            Toast.makeText(this, "Escribe un nombre para la actividad", Toast.LENGTH_SHORT).show()
            return
        }
        val hourPlus = startHour.hour != endHour.hour && endHour.minute > 0
        if (hourPlus){
            val cortHour = LocalTime.of(endHour.hour,0)
            task.parentHour = String.format("%02d:00", startHour.hour)
            task.startTime = startTime
            task.endTime = cortHour.format(hourForm)
            task.title = title
            task.isActive = isActive
            taskDAO.save(task)

            task.parentHour = String.format("%02d:00", endHour.hour)
            task.startTime = cortHour.format(hourForm)
            task.endTime = endHour.format(hourForm)
            task.title = "$title (Cont.)"
            task.isActive = false
            taskDAO.save(task)

        }else {
            task.startTime = startTime
            task.endTime = endHour.format(hourForm)
            task.title = title
            task.isActive = isActive
            taskDAO.save(task)
        }
        finish()
    }
}