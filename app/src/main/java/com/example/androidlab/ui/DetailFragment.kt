package com.example.androidlab.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import com.example.androidlab.R

class DetailFragment : Fragment(R.layout.fragment_detail) {
    private val tag = "LabLifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "DetailFragment -> onCreate")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(tag, "DetailFragment -> onViewCreated")

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            // 从 FragmentManager 的返回栈弹出当前页面。
            parentFragmentManager.popBackStack()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "DetailFragment -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "DetailFragment -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "DetailFragment -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "DetailFragment -> onStop")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(tag, "DetailFragment -> onDestroyView")
    }
}
