package com.example.actividadfsicaysensores

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.actividadfsicaysensores.model.ActivitySession


val MAX_ACTIVITY_DURATION_IN_MINUTES = 60

class ActivityRegistry : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registry)

        val etActivityName = findViewById<EditText>(R.id.etActivityName)
        val etActivityDuration = findViewById<EditText>(R.id.etActivityDuration)
        val btnSaveActivity = findViewById<Button>(R.id.btnSaveActivity)
        // recycler view that will hold the added activities
        val rvActivitySessionsList = findViewById<RecyclerView>(R.id.rvActivitySessionsList)
        val activityAdapter = ActivitySessionAdapter()
        rvActivitySessionsList.layoutManager = LinearLayoutManager(this)
        rvActivitySessionsList.adapter = activityAdapter
        btnSaveActivity.setEnabled(false)

        // Keeps submit activity button disabled if any of the required fields is empty
        fun updateButtonIsEnabledState(etList: List<EditText>, btn: Button) {
            for (et in etList) {
                if (!et.text.toString().trim().isNotEmpty()) {
                    btn.setEnabled(false)
                    return
                }
            }

            btn.setEnabled(true)
        }

        fun clearEditTexts(etList: List<EditText>) {
            etList.forEach { et -> et.setText("")}
        }

        val requiredFields = listOf(etActivityName, etActivityDuration)

        val textChangeListener: (CharSequence?, Int, Int, Int) -> Unit =
            { _, _, _, _ ->
                updateButtonIsEnabledState(requiredFields, btnSaveActivity)
            }

        requiredFields.forEach { editText ->
            editText.doOnTextChanged(textChangeListener)
        }

        btnSaveActivity.setOnClickListener {
            val activityName = etActivityName.text.toString().trim()
            val durationText = etActivityDuration.text.toString().trim()

            val duration = durationText.toDoubleOrNull()

            // Right now it's not possible for the user to add negative numbers as I've defined the ET as numberDecimal
            // if this type is ever changed to numberSigned then this validation is relevant.
            if (duration == null || duration <= 0) {
                Toast.makeText(
                    this,
                    "Por favor ingrese una duración válida mayor a 0",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            if (duration > MAX_ACTIVITY_DURATION_IN_MINUTES) {
                val errorMessage = "La duración no puede exceder 1 hora ($MAX_ACTIVITY_DURATION_IN_MINUTES minutos)"
                etActivityDuration.error = errorMessage
                Toast.makeText(
                    this,
                    errorMessage,
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val createdSession = ActivitySession(
                activityName,
                duration,
            )

            activityAdapter.addActivity(createdSession)

            Toast.makeText(
                this,
                "Actividad guardada: ${createdSession.name} - ${createdSession.duration} min",
                Toast.LENGTH_LONG
            ).show()

            clearEditTexts(requiredFields)
        }

    }

}