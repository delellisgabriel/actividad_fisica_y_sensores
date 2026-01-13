package com.example.actividadfsicaysensores

import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class RealtimeSession : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private lateinit var llRoot: LinearLayout
    private lateinit var tvMovementStatus: TextView
    private lateinit var imgPikachuState: ImageView

    // Thresholds for movement detection
    private val LIGHT_MOVEMENT_THRESHOLD = 1.0f
    private val INTENSE_MOVEMENT_THRESHOLD = 3.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_realtime_session)

        llRoot = findViewById(R.id.llRealtimeSessionRoot)
        tvMovementStatus = findViewById(R.id.tvMovementStatus)
        imgPikachuState = findViewById(R.id.pikachuStatusImage)

        // Setup sensor
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val btnNavigateToOtherView = findViewById<Button>(R.id.btnNavigateToOtherView)
        val btnCloseSession = findViewById<Button>(R.id.btnCloseSession)

        btnNavigateToOtherView.text = "actividades"
        btnNavigateToOtherView.setOnClickListener {
            startActivity(android.content.Intent(this, ActivityRegistry::class.java))
        }

        btnCloseSession.setOnClickListener {
            val sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
            sharedPreferences.edit().clear().apply()

            Toast.makeText(
                this,
                "Sesión cerrada",
                Toast.LENGTH_SHORT
            ).show()

            finishAffinity()
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val acceleration = sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH

            updateMovementStatus(acceleration)

        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    /**
     * Updates the movement status text and background color based on acceleration magnitude
     */
    private fun updateMovementStatus(acceleration: Float) {
        when {
            acceleration < LIGHT_MOVEMENT_THRESHOLD -> {
                imgPikachuState.setImageResource(R.drawable.normal_pikachu)
                tvMovementStatus.text = "Sin movimiento"
                llRoot.setBackgroundColor(Color.parseColor("#E8F5E9")) // Light green
            }
            acceleration < INTENSE_MOVEMENT_THRESHOLD -> {
                imgPikachuState.setImageResource(R.drawable.surprised)
                tvMovementStatus.text = "Movimiento suave"
                llRoot.setBackgroundColor(Color.parseColor("#FFF9C4")) // Light yellow
            }
            else -> {
                imgPikachuState.setImageResource(R.drawable.dizzy_pikachu)
                tvMovementStatus.text = "Movimiento intenso"
                llRoot.setBackgroundColor(Color.parseColor("#FFCDD2")) // Light red
            }
        }
    }
}