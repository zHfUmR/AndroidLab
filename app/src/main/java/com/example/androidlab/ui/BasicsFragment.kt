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

        // —— 旧版：enum + type，when(entry.type)（保留对比；sealed class 版本见下方）——
        /*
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
        rv.adapter = LabEntryAdapter(entries) { entry ->
            when (entry.type) {
                LabType.LIFECYCLE -> startActivity(Intent(requireContext(), FirstActivity::class.java))
                LabType.FRAGMENT_MANAGER -> startActivity(Intent(requireContext(), FragmentLabActivity::class.java))
                LabType.NAVIGATION -> findNavController().navigate(R.id.action_nav_basics_to_nav_detail)
            }
        }
        */

        // —— sealed class + ListAdapter(DiffUtil) 版本 ——
        // id 是行的稳定身份；route 决定"去哪"。when 对 sealed class 有穷尽检查：
        // 以后新增一种 LabRoute 却忘了处理，编译会直接报错。
        val baseEntries = listOf(
            LabEntry(1, "Activity 生命周期实验", "观察回调和返回栈", LabRoute.FirstActivity),
            LabEntry(
                2,
                "FragmentManager 基础实验",
                "手动 add / replace / popBackStack",
                LabRoute.FragmentLab
            ),
            LabEntry(3, "Navigation 详情实验", "NavController 管理跳转", LabRoute.NavDetail("basics")),
        )

        val adapter = LabEntryAdapter { entry ->
            when (entry.route) {
                LabRoute.FirstActivity ->
                    startActivity(Intent(requireContext(), FirstActivity::class.java))

                LabRoute.FragmentLab ->
                    startActivity(Intent(requireContext(), FragmentLabActivity::class.java))

                is LabRoute.NavDetail ->
                    // NavDetail 分支携带参数；这里暂时只做跳转
                    findNavController().navigate(R.id.action_nav_basics_to_nav_detail)
            }
        }

        val rv = view.findViewById<RecyclerView>(R.id.rvLabEntries)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter
        // ListAdapter 的新入口：把列表交给 DiffUtil 做对比刷新
        adapter.submitList(baseEntries)

        // 临时实验按钮：连点几次，看新行"滑入"动画 + 旧行纹丝不动（DiffUtil 的最小刷新）。
        // 注意：nextId 是局部状态，Tab 切走视图重建后就归零——这正说明状态需要
        // ViewModel/StateFlow 来持有，后面学协程/Flow 时会接上。
        var nextId = 4
        view.findViewById<View>(R.id.btnAddDemoEntry).setOnClickListener {
            adapter.submitList(
                adapter.currentList + LabEntry(
                    id = nextId,
                    title = "DiffUtil 演示条目 #$nextId",
                    subtitle = "sealed class 分支携带参数，点我打开 Navigation 详情",
                    route = LabRoute.NavDetail("demo#$nextId")
                )
            )
            nextId++
        }
    }
}
