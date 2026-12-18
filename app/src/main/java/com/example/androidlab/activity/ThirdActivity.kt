package com.example.androidlab.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.androidlab.R

class ThirdActivity : AppCompatActivity() {

    private val tag = "LabLifecycle"
    private lateinit var backBtn: Button
    private lateinit var openSecondBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_third)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(tag, "ThirdActivity -> onCreate")
        initView()
        initListener()
    }

    private fun initView() {
        backBtn = findViewById<Button>(R.id.button3)
        openSecondBtn = findViewById<Button>(R.id.button4)
    }

    private fun initListener() {
        backBtn.setOnClickListener {
            finish()
        }
        openSecondBtn.setOnClickListener {
            val intent = Intent(this, SecondActivity::class.java)
            intent.putExtra("userName","BBB")
            startActivity(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "ThirdActivity -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "ThirdActivity -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "ThirdActivity -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "ThirdActivity -> onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "ThirdActivity -> onDestroy")
    }
}
