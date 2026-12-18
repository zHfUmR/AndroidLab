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

class FirstActivity : AppCompatActivity() {
    private val tag = "LabLifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //让 App 内容可以延伸到屏幕顶部状态栏和底部导航栏区域
        enableEdgeToEdge()
        setContentView(R.layout.activity_first)
        findViewById<Button>(R.id.btnOpenSecond).setOnClickListener {
            // - Activity：页面及其对应的控制器实例。
            //- Intent：告诉 Android 系统，你想执行什么操作，例如打开哪个 Activity、传递什么数据。
            val intent = Intent(this, SecondActivity::class.java)
            intent.putExtra("userName","Tom")
            startActivity(intent)
        }
        //设置一个窗口边距监听器。
        //
        //两个参数：
        //参数	含义
        //v	当前监听的 View
        //insets	系统窗口提供的边距信息
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            //获取系统栏的 Insets
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(tag, "FirstActivity -> onCreate")
    }

    override fun onStart(){
        super.onStart()
        Log.d(tag,"FirstActivity -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "FirstActivity -> onResume")
    }

    override fun onPause(){
        super.onPause()
        Log.d(tag,"FirstActivity -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "FirstActivity -> onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "FirstActivity -> onDestroy")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(tag, "FirstActivity -> onRestart")
    }
}
