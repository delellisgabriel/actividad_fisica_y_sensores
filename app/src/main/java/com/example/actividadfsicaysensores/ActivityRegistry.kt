package com.example.actividadfsicaysensores

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged

class ActivityRegistry : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registry)

        val etActivityName = findViewById<EditText>(R.id.etActivityName)
        val etActivityDuration = findViewById<EditText>(R.id.etActivityDuration)
        val btnSaveActivity = findViewById<Button>(R.id.btnSaveActivity)
        btnSaveActivity.setEnabled(false)

        fun updateButtonIsEnabledState(etList: List<EditText>, btn: Button) {
            for (et in etList) {
                if (!et.text.toString().trim().isNotEmpty()) {
                    return btn.setEnabled(false)
                }
            }

            return btn.setEnabled(true)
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
            clearEditTexts(requiredFields)
        }

    }

}