package com.example.actividadfsicaysensores

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.actividadfsicaysensores.model.ActivitySession

class ActivityRegistry : AppCompatActivity() {
    private val MAX_ACTIVITY_DURATION_IN_MINUTES = 60

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registry)

        val etActivityName = findViewById<EditText>(R.id.etActivityName)
        val etActivityDuration = findViewById<EditText>(R.id.etActivityDuration)
        val btnSaveActivity = findViewById<Button>(R.id.btnSaveActivity)
        val rvActivitySessionsList = findViewById<RecyclerView>(R.id.rvActivitySessionsList)
        val btnNavigateToOtherView = findViewById<Button>(R.id.btnNavigateToOtherView)
        val btnCloseSession = findViewById<Button>(R.id.btnCloseSession)

        // Setup RecyclerView with adapter
        val activityAdapter = ActivitySessionAdapter()
        rvActivitySessionsList.layoutManager = LinearLayoutManager(this)
        rvActivitySessionsList.adapter = activityAdapter

        // Initial states
        btnSaveActivity.setEnabled(false)

        /**
         * Enables/disables a button based on whether all EditTexts in the list have non-empty text
         */
        fun updateButtonIsEnabledState(etList: List<EditText>, btn: Button) {
            for (et in etList) {
                if (!et.text.toString().trim().isNotEmpty()) {
                    btn.setEnabled(false)
                    return
                }
            }
            btn.setEnabled(true)
        }

        /**
         * Clears text from all EditTexts in the list
         */
        fun clearEditTexts(etList: List<EditText>) {
            etList.forEach { et -> et.setText("")}
        }

        val requiredFields = listOf(etActivityName, etActivityDuration)

        // Text change listener - validates required fields on every text change
        val textChangeListener: (CharSequence?, Int, Int, Int) -> Unit =
            { _, _, _, _ ->
                updateButtonIsEnabledState(requiredFields, btnSaveActivity)
            }

        requiredFields.forEach { editText ->
            editText.doOnTextChanged(textChangeListener)
        }

        // Save activity button click handler
        btnSaveActivity.setOnClickListener {
            val activityName = etActivityName.text.toString().trim()
            val durationText = etActivityDuration.text.toString().trim()
            val duration = durationText.toDoubleOrNull()

            // Validate duration is a valid positive number
            // Note: inputType="numberDecimal" prevents negative input, but this validation
            // remains relevant if inputType changes to "numberSigned"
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

        btnNavigateToOtherView.text = "tiempo real"
        btnNavigateToOtherView.setOnClickListener {
            startActivity(Intent(this, RealtimeSession::class.java))
        }

        btnCloseSession.setOnClickListener {
            // Clear any saved user data
            val sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
            sharedPreferences.edit().clear().apply()

            // Show confirmation message
            Toast.makeText(
                this,
                "Sesión cerrada",
                Toast.LENGTH_SHORT
            ).show()

            // Close all activities and return to login/main
            finishAffinity()

        }
    }
}