package com.evaluacion.condominios

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class OperatorDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_dashboard)

        val btnBarrierControl: Button = findViewById(R.id.btnBarrierControl)
        val btnAccessHistory: Button = findViewById(R.id.btnAccessHistory)

        // Recuperar el department_id que nos envió MainActivity
        val departmentId = intent.getIntExtra("department_id", -1)

        btnBarrierControl.setOnClickListener {
            val intent = Intent(this, BarrierControlActivity::class.java)
            intent.putExtra("department_id", departmentId)
            startActivity(intent)
        }

        btnAccessHistory.setOnClickListener {
            val intent = Intent(this, AccessHistoryActivity::class.java)
            intent.putExtra("department_id", departmentId)
            startActivity(intent)
        }
    }
}