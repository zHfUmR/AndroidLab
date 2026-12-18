package com.example.androidlab.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import com.example.androidlab.R
import com.example.androidlab.activity.SecondActivity

// FragmentManager 实验中的首页，不是底部导航的“安卓基础”页。
class HomeFragment : Fragment(R.layout.fragment_home) {
    private val tag = "LabLifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "HomeFragment -> onCreate")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(tag, "HomeFragment -> onViewCreated")

        view.findViewById<View>(R.id.btnOpenDetail).setOnClickListener {
            // 手动替换页面，并把 HomeFragment 加入返回栈。
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DetailFragment())
                .addToBackStack("home_to_detail")
                .commit()
        }
        view.findViewById<View>(R.id.btnOpenSecond).setOnClickListener {
            // Fragment 启动独立 Activity；SecondActivity 调用 finish() 后会回到这里。
            val intent = Intent(requireContext(), SecondActivity::class.java)
            intent.putExtra("userName", "from HomeFragment")
            startActivity(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "HomeFragment -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "HomeFragment -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "HomeFragment -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "HomeFragment -> onStop")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(tag, "HomeFragment -> onDestroyView")
    }
}
