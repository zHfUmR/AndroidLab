package com.example.androidlab.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.androidlab.R
import com.example.androidlab.activity.FirstActivity
import com.example.androidlab.activity.FragmentLabActivity

class BasicsFragment : Fragment(R.layout.fragment_basics) {
    private val tag = "LabLifecycle"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(tag, "BasicsFragment -> onViewCreated")

//        view.findViewById<View>(R.id.btnOpenFirst).setOnClickListener {
//            startActivity(Intent(requireContext(), FirstActivity::class.java))
//        }
//        view.findViewById<View>(R.id.btnOpenFragmentLab).setOnClickListener {
//            startActivity(Intent(requireContext(), FragmentLabActivity::class.java))
//        }
//        view.findViewById<View>(R.id.btnOpenNavDetail).setOnClickListener {
//            // Navigation 的 Fragment 跳转，返回由 NavController 管理。
//            findNavController().navigate(R.id.action_nav_basics_to_nav_detail)
//        }

        val entries = listOf(
            LabEntry("Activity 生命周期实验", "观察回调和返回栈", LabType.LIFECYCLE),
            LabEntry(
                "FragmentManager 基础实验",
                "手动 add / replace / popBackStack",
                LabType.FRAGMENT_MANAGER
            ),
            LabEntry("Navigation 详情实验", "NavController 管理跳转", LabType.NAVIGATION),
        )

        val rv = view.findViewById<RecyclerView>(R.id.rvLabEntries)
        rv.layoutManager = LinearLayoutManager(requireContext())
        // LabEntryAdapter(entries) { entry -> ... } 的语法
        //这是 Kotlin 的 trailing lambda：构造器最后一个参数是函数时，花括号可以提到括号外面。等价写法：
        //
        //kotlin
        //
        //
        //// 完整写法
        //rv.adapter = LabEntryAdapter(
        //    entries,
        //    onClick = { entry ->
        //        when (entry.title) { ... }
        //    }
        //)
        //Kotlin 对枚举的 when 有穷尽性检查——以后新增一个 LabType，编译器直接指出这里漏了个分支（
        // 配合把 when 用于表达式结果，比如写成 fun openEntry(entry: LabEntry) 返回值的方式，检查更严格）。
        //比 enum 更进一步是 sealed class：分支可以携带参数（比如预生成好的 Intent 或 Navigation 的 destination id），适合你以后 IM 项目里“消息点击跳转多种详情”的场景。
        rv.adapter = LabEntryAdapter(entries) { entry ->
            when (entry.type) {
                LabType.LIFECYCLE -> startActivity(
                    Intent(
                        requireContext(),
                        FirstActivity::class.java
                    )
                )

                LabType.FRAGMENT_MANAGER -> startActivity(
                    Intent(
                        requireContext(),
                        FragmentLabActivity::class.java
                    )
                )

                LabType.NAVIGATION -> findNavController().navigate(R.id.action_nav_basics_to_nav_detail)
            }
        }


    }
}
