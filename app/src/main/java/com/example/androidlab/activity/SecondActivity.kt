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

//几个重要概念：
//1. 启动 Activity：通常相当于向栈顶压入一个新的页面。
//2. finish()：结束当前 Activity，相当于移除栈顶页面。
//3. 返回操作：通常结束当前页面，显示下面的 Activity。
//4. 当前栈顶 Activity：通常是用户当前看到的页面。
//和 iOS 对比
//可以先这样理解：
//iOS UIKit	Android
//UINavigationController	Activity Task / Back Stack（有相似之处）
//pushViewController	startActivity
//popViewController	finish
//Navigation Stack	Back Stack
//但两者不是完全等价的：Android 的 Task 还涉及应用启动入口、跨应用跳转、任务切换和启动模式。
//四种启动模式先认识一下
//Android 有四种常见的 Activity LaunchMode：
//启动模式	核心行为
//standard	每次启动都创建新实例
//singleTop	如果栈顶已经是该 Activity，则复用栈顶实例
//singleTask	如果目标实例已经存在于对应 Task 中，则复用它，并清除它上面的 Activity
//singleInstance	Activity 独占一个 Task，启动行为有特殊限制
//其中：
//- standard：默认模式。
//- singleTop：常见于避免连续创建相同页面。
//- singleTask：常用于需要复用任务中已有页面的特定场景。
//- singleInstance：相对少见，现代应用中一般不作为常规页面导航方案。
//这一阶段你需要理解的面试题
//Q1：Android Activity 默认启动模式是什么？
//
//standard。每次启动都会创建一个新的 Activity 实例。
//
//Q2：singleTop 和 standard 有什么区别？
//
//singleTop 会检查目标 Activity 是否已经处于当前 Task 的栈顶。如果是，则复用已有实例，不会重新调用 onCreate()，
// 而是调用 onNewIntent()。
//
//Q3：什么是 Activity Back Stack？
//
//Activity Back Stack 是 Android 用来管理页面实例及其返回顺序的栈结构，通常遵循后进先出原则。
//
//Q4：finish() 和 startActivity() 有什么区别？
//- startActivity()：启动一个 Activity。
//- finish()：结束当前 Activity。

class SecondActivity : AppCompatActivity() {
    private val tag = "LabLifecycle"

    private lateinit var btnBack: Button
    private lateinit var btnOpenSecAgain: Button
    private lateinit var btnOpenThird: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
        initListener()
        Log.d(tag, "SecondActivity -> onCreate")
        val userName = intent.getStringExtra("userName")
        Log.d(tag, "userName = $userName")
    }

    // 打开 AndroidManifest.xml，找到 SecondActivity：
    // <activity
    //    android:name=".activity.SecondActivity"
    //    android:launchMode="singleTop" />
    // singleTop 会复用栈顶的 B1，而不是创建 B2,
    // 当 singleTop 复用栈顶实例时，会调用 onNewIntent()，而不是重新调用 onCreate()。
    // 如果你希望后续通过 intent 属性获取最新 Intent，可以在 onNewIntent() 中调用：setIntent(intent)
    // 这样就能区分：
    //- onCreate()：首次创建页面时接收数据。
    //- onNewIntent()：复用已有页面时接收新数据。
    // Activity 启动模式
    //实验成功
    //
    //方法	触发时机
    //onCreate()	创建 Activity 实例
    //onNewIntent()	复用已有实例接收新 Intent
    //setIntent()	更新 Activity 持有的 Intent
    //onResume()	Activity 进入前台并获得交互焦点
    // 1. standard：每次启动创建新的 Activity 实例。
    //2. singleTop：目标 Activity 已经在栈顶时，复用现有实例。
    //3. onNewIntent()：复用实例时接收新的 Intent。
    //4. setIntent(intent)：更新 Activity 当前持有的 Intent。
    //5. putExtra() / getStringExtra()：传递和接收数据。
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d(tag, "SecondActivity -> onNewIntent")
        setIntent(intent)
        val userName = intent.getStringExtra("userName")
        Log.d(tag, "onNewIntent -> userName = $userName")
    }

    private fun initView() {
        btnBack = findViewById<Button>(R.id.button2)
        btnOpenSecAgain = findViewById<Button>(R.id.btnOpenSelf)
        btnOpenThird = findViewById<Button>(R.id.btnOpenThird)
    }

    private fun initListener() {
        btnBack.setOnClickListener {
            Log.d(tag, "点击返回上一页")
            finish()
        }
        btnOpenSecAgain.setOnClickListener {
            Log.d(tag, "再次启动 Second Activity")
            val intent = Intent(this, SecondActivity::class.java)
            intent.putExtra("userName", "Jack")
            startActivity(intent)
        }
        btnOpenThird.setOnClickListener {
            Log.d(tag, "open third Activity")
            val intent = Intent(this, ThirdActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "SecondActivity -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "SecondActivity -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "SecondActivity -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "SecondActivity -> onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "SecondActivity -> onDestroy")
    }
}
