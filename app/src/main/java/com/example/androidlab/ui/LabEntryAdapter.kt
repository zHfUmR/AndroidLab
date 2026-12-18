package com.example.androidlab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.androidlab.R

// —— 旧版：enum + type（本版换成 sealed class LabRoute，保留作对比）——
//enum class LabType { LIFECYCLE, FRAGMENT_MANAGER, NAVIGATION }
//data class LabEntry(val title: String, val subtitle: String, val type: LabType)

// sealed class：受约束的类型层次，子类只能写在父类同包里，外面加不进分支。
// 对应 Swift 的"带关联值枚举"：每个分支是独立的类，可以携带不同字段。
// when 分支有穷尽检查：以后加一种路由却忘了处理，编译器直接报错。
sealed class LabRoute {
    // 无参数的路由 → object（单例子类，不占额外内存）
    object FirstActivity : LabRoute()
    object FragmentLab : LabRoute()

    // 有参数的路由 → data class 子类（from 演示分支携带参数）
    data class NavDetail(val from: String) : LabRoute()
}

// id：这一行的"稳定身份"。DiffUtil 靠它判断新旧两条是不是同一条，
// 真实项目里一般由网络/数据库提供。title 改了也只算"内容变了"，身份不变。
data class LabEntry(
    val id: Int,
    val title: String,
    val subtitle: String,
    val route: LabRoute
)

//onClick 的含义："给我一个 LabEntry，我没有返回值"。关键：这个 lambda 不是立刻执行的，
// 它像一张“点了怎么办”的字条被存进 Adapter，
// 等某一行被点的时候才被调用 onClick(entry)——并且调用时把那一行的数据当作参数带回去。

//1. Kotlin lambda ≈ Swift 闭包 ≈ OC block
//三者是同一种东西：可以被变量保存、当参数传递、稍后执行、并且捕获定义处上下文的代码块。细节差异主要在捕获语义：
//
//OC block	Swift 闭包	Kotlin lambda
//默认捕获方式	值拷贝（__block 才可改）	引用捕获	引用捕获
//避免“循环引用/泄漏"	手动 block 拷贝到堆、weak 属性	[weak self]、[unowned self]	无 weak 捕获关键字；靠作用域和生命周期控制，
// 长命对象捕获短命页面才泄漏
//隐式单参数	无	$0	it
//尾随语法	^	{ ... } 尾闭包	{ ... } trailing lambda
//函数类型	void (^)(NSInteger)	(Int) -> Int	(Int) -> Int（几乎一样！）
//标记逃逸	copy	@escaping	默认都可捕获；协程场景另有 suspend

//Android 侧的“weak self"问题对应物：Kotlin 靠 GC，没有引用计数循环引用，但当 Adapter/Handler/
// 静态对象持有捕获了 Activity/Fragment 的 lambda、页面已销毁时，
// 会泄漏——排查工具是 LeakCanary。现在 Fragment/Adapter 同生命周期的写法是对的，知道这个坑存在即可。

//三个使用 ListAdapter 的坑（记下来，面试和实战都会遇到）
//必须每次传“新列表实例”。DiffUtil 比较的是内容；如果你原地改 currentList 再 submit 同一个引用，它会认为“没变”，什么都不刷。
// 我们代码里 adapter.currentList + 新条目 生成新实例，就是规避这个坑。
//submitList 是异步的。diff 在后台算，调用后立刻读 currentList 可能还是旧的。不要接着写依赖“已生效”的逻辑。
//重复 submit 同一实例是 no-op，这是特性不是 bug——但调试时容易以为“没生效”，实际是引用没变。
//什么时候还用手写 RecyclerView.Adapter
//数据不是“一个平面列表”（比如自己管理多板块、需要手动精细控制刷新时机的复杂容器）；或者你已经在外部做 diff、不想让框架再来一遍。
//以后 IM 项目里的会话列表是“消息列表 + 增删改 + 排序”，正是 ListAdapter + DiffUtil 的主场；聊天分页历史就顺理成章用 PagingDataAdapter。
class LabEntryAdapter(
    private val onClick: (LabEntry) -> Unit
    // 旧版构造器还收 entries: List<LabEntry>，数据变了只能整表重建 Adapter。
    // ListAdapter 版：数据改用 submitList() 送入，DiffUtil 负责计算最小刷新。
) : ListAdapter<LabEntry, LabEntryAdapter.LabEntryViewHolder>(LAB_ENTRY_DIFF) {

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

    // 旧版要手写 override fun getItemCount() = entries.size；
    // ListAdapter 自带条数逻辑（由 currentList 决定），不用再写。

    // 每行显示到屏幕时都会调用，负责绑定数据。
    override fun onBindViewHolder(holder: LabEntryViewHolder, position: Int) {
        //position：当前行号（第几屏的哪一行由 RecyclerView 决定，你不用管滚动）。
        // 旧版写 entries[position]；ListAdapter 里用 getItem(position) 取当前列表的这一条。
        val entry = getItem(position)
        //holder：一次 findViewById 的缓存。LabEntryViewHolder 在创建时就把 tvTitle、tvSubtitle 的引用存好了，bind 时直接属性赋值，不再查树——这是和 iOS dequeueReusableCell 一样“避免每次滚动重建/重复查找”的思路。
        //holder.itemView：这一行的根布局（fragment_lab_item.xml 那个 MaterialCardView），整行可点。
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

    companion object {
        // DiffUtil：对比"旧列表 vs 新列表"，算出最小变更（插入/删除/移动/更新），
        // 只刷新变化的行并自带动画。对应 iOS 的 diffable data source: apply(snapshot)。
        // 注意：DiffUtil 不是状态管理——谁持有数据、数据怎么变，是 ViewModel/StateFlow 的事，以后讲。
        private val LAB_ENTRY_DIFF = object : DiffUtil.ItemCallback<LabEntry>() {
            // 身份判断：新旧两条是不是"同一条"（比 id，不比文案）
            override fun areItemsTheSame(oldItem: LabEntry, newItem: LabEntry): Boolean =
                oldItem.id == newItem.id

            // 内容判断：同一条的显示内容变没变（data class 自动生成的 == 直接可用）
            override fun areContentsTheSame(oldItem: LabEntry, newItem: LabEntry): Boolean =
                oldItem == newItem
        }
    }
}
