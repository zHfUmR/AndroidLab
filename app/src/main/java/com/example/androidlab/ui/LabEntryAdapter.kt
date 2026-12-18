package com.example.androidlab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.androidlab.R

enum class LabType { LIFECYCLE, FRAGMENT_MANAGER, NAVIGATION }
data class LabEntry(val title: String, val subtitle: String, val type: LabType)

//意思是“给我一个 LabEntry，我没有返回值”。关键：这个 lambda 不是立刻执行的，
// 它像一张“点了怎么办”的字条被存进 Adapter，
// 等某一行被点的时候才被调用 onClick(entry)——并且调用时把那一行的数据当作参数带回去。

//1. Kotlin lambda ≈ Swift 闭包 ≈ OC block？
//对，三者是同一种东西：可以被变量保存、当参数传递、稍后执行、并且捕获定义处上下文的代码块。细节差异主要在捕获语义：
//
//OC block	Swift 闭包	Kotlin lambda
//默认捕获方式	值拷贝（__block 才可改）	引用捕获	引用捕获
//避免“循环引用/泄漏"	手动 block 拷贝到堆、weak 属性	[weak self]、[unowned self]	无 weak 捕获关键字；靠作用域和生命周期控制，长命对象捕获短命页面才泄漏
//隐式单参数	无	$0	it
//尾随语法	^	{ ... } 尾闭包	{ ... } trailing lambda（你刚用的就是）
//函数类型	void (^)(NSInteger)	(Int) -> Int	(Int) -> Int（几乎一样！）
//标记逃逸	copy	@escaping	默认都可捕获；协程场景另有 suspend

//Android 侧的“weak self"问题对应物：Kotlin 靠 GC，没有引用计数循环引用，但当 Adapter/Handler/
// 静态对象持有捕获了 Activity/Fragment 的 lambda、页面已销毁时，
// 会泄漏——排查工具是 LeakCanary。现在 Fragment/Adapter 同生命周期的写法是对的，知道这个坑存在即可。

class LabEntryAdapter(
    private val entries: List<LabEntry>,
    private val onClick: (LabEntry) -> Unit
) : RecyclerView.Adapter<LabEntryAdapter.LabEntryViewHolder>() {

    // ViewHolder：缓存一行里的 view 引用，避免滚动时反复 findViewById。
    class LabEntryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTitle)
        val subtitle: TextView = view.findViewById(R.id.tvSubtitle)
    }

    // 只负责"创建行视图"，相当于 cellForRow 里 dequeue 的那部分。
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LabEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.fragment_lab_item, parent, false)
        return LabEntryViewHolder(view)
    }

    override fun getItemCount() = entries.size

    // 每行显示到屏幕时都会调用，负责绑定数据。
    override fun onBindViewHolder(holder: LabEntryViewHolder, position: Int) {
        //position：当前行号（第几屏的哪一行由 RecyclerView 决定，你不用管滚动）。
        val entry = entries[position]
        //holder：一次 findViewById 的缓存。LabEntryViewHolder 在创建时就把 tvTitle、tvSubtitle 的引用存好了，bind 时直接属性赋值，不再查树——这是和 iOS dequeueReusableCell 一样“避免每次滚动重建/重复查找”的思路。
        //holder.itemView：这一行的根布局（fragment_lab_item.xml 那个 LinearLayout），整行可点。
        holder.subtitle.text = entry.subtitle
        holder.title.text = entry.title
        // 行是复用的，所以每次 bind 都要重新设置回调，否则旧回调会点错行。
        //④ 创建了一个捕获了当前 entry 的小闭包：这一行显示谁的数据，点击回调就带谁的 entry。
        holder.itemView.setOnClickListener { onClick(entry) }
    }
    //为什么点击回调要放在 bind 里“每次重新设置”
    //滚动前：row3 显示 "Navigation 详情实验"，row3 的 listener 捕获 entry3
    //   ↓  row3 滚出屏幕，ViewHolder 进回收池
    //   ↓  新行进入屏幕，复用同一个 ViewHolder
    //bind：onBindViewHolder(holder, position=7)
    //   → holder.title.text = entry7.title      // 文字换成了 entry7
    //   → setOnClickListener { onClick(entry7) } // listener 必须也换成 entry7
    //如果只在 onCreateViewHolder（每屏只发生几次）里 set 一次，listener 就会永远捕获第一个用了这个 holder 的 entry——会出现“点第 7 行，结果跳到了第 3 行”的 bug。每次 bind 重新设置 listener，闭包就永远和屏幕上显示的数据一致。
    //
    //（另一种写法是在 listener 里实时读 holder.bindingAdapterPosition，但要处理 NO_POSITION 的边界，初学先用“每次重设”这版最稳。）

}