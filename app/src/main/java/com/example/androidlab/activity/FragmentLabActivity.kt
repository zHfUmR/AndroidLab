package com.example.androidlab.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.androidlab.R
import com.example.androidlab.ui.HomeFragment

// 用 FragmentManager 手动管理 HomeFragment / DetailFragment 的实验宿主。
class FragmentLabActivity : AppCompatActivity() {
    private val tag = "LabLifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_fragment_lab)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        // 配置变更后 FragmentManager 会恢复 Fragment，避免重复添加。
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, HomeFragment())
                .commit()
        }
        Log.d(tag, "FragmentLabActivity -> onCreate")
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "FragmentLabActivity -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "FragmentLabActivity -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "FragmentLabActivity -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "FragmentLabActivity -> onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "FragmentLabActivity -> onDestroy")
    }
}
