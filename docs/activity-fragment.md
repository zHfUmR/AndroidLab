# Activity、Fragment 与 Navigation 解答

## 一句话结论

- **Activity**：Android 系统能启动的组件，持有 Window，负责系统入口、任务栈和生命周期，也可以承载 Fragment。
- **Fragment**：Activity 内部的页面组件，不能单独启动，负责一块可组合、可复用的 UI。
- **NavHostFragment**：Navigation 组件提供的“导航宿主 Fragment”，不是某个业务页面。
- **NavController**：真正负责页面跳转和返回栈管理的控制器对象。
- **BottomNavigationView**：只负责显示底部 Tab 和发出选中事件，不直接管理四个 Fragment。
- **一个 App 不一定只有一个 Activity**：单 Activity 是常见架构选择，不是强制规定。

## 一、和 iOS UIKit 的对应关系

只能近似对应，不能画等号：

| iOS UIKit | Android | 说明 |
| --- | --- | --- |
| `UIWindow` / Scene | Activity 持有的 Window | Activity 还包含系统入口和生命周期 |
| `UIViewController` | Fragment | Fragment 更接近被容器管理的页面控制器 |
| `UINavigationController` | `NavController` + `NavHostFragment` | 前者管理 ViewController 栈，后者管理 Fragment 栈 |
| `UINavigationController.view` | NavHostFragment 的容器 View | 都只是页面显示区域，不是完整导航实现 |
| `UITabBarController` | `MainActivity` + `BottomNavigationView` + `NavHostFragment` | Tab 页面在 Android 侧通常是 Fragment |
| `pushViewController()` | `NavController.navigate()` | 应用内部页面跳转 |
| `popViewController()` | `NavController.popBackStack()` | 应用内部返回 |
| 全屏 `present` | 启动独立 Activity / DialogFragment | 只是体验近似，底层机制不同 |

注意：

- **Activity ≠ UIViewController**。Activity 还承担 Window、Intent、Task、launchMode、Manifest 入口等系统职责。
- **Fragment ≈ UIViewController**，只适合描述“被容器管理的页面控制器”这一层；Android Fragment 多了一个“视图生命周期”。
- **NavHostFragment 不是导航控制器本身**。`NavController` 才是导航控制器，`NavHostFragment` 是它和页面容器的宿主。

## 二、Activity 和 Fragment 的区别

| 维度 | Activity | Fragment |
| --- | --- | --- |
| 能否单独启动 | 能，通过 Intent、Launcher、深链等 | 不能，必须依附 Activity |
| Manifest | 需要声明 | 不需要 |
| Window | 有独立 Window | 共享宿主 Window |
| 生命周期 | 系统驱动 | 受宿主 Activity 和 FragmentManager 影响 |
| 返回栈 | 系统 Task / Activity Back Stack | FragmentManager 或 NavController 的返回栈 |
| 组合页面 | 一个 Activity 通常占用一个窗口 | 一个 Activity 可同时显示多个 Fragment |
| 跨应用 | 可以作为外部入口 | 不能直接作为外部入口 |
| 配置变更 | 默认可能重建 | Fragment 实例和视图也可能重建 |

理解层次：

```text
Activity = 被系统启动的页面宿主
Fragment = 宿主里面的页面模块
```

Fragment 不是“迷你 Activity”，它和 Activity 也不是父子继承关系。

## 三、NavHostFragment、NavController、NavGraph 的关系

```text
MainActivity
└── FragmentContainerView
    └── NavHostFragment          // 库提供的导航宿主 Fragment
        └── NavController        // 负责 navigate / popBackStack
            └── 当前目标 Fragment
```

在 `activity_main.xml` 中：

```xml
<androidx.fragment.app.FragmentContainerView
    android:id="@+id/nav_host_fragment"
    android:name="androidx.navigation.fragment.NavHostFragment"
    app:defaultNavHost="true"
    app:navGraph="@navigation/nav_graph" />
```

含义：

1. `FragmentContainerView` 是布局容器。
2. `android:name` 表示在容器里创建 `NavHostFragment`。
3. `app:navGraph` 指定导航图。
4. `findFragmentById(R.id.nav_host_fragment)` 拿到的是 `NavHostFragment`。
5. `navHostFragment.navController` 才是导航控制器。

为什么不自己写一个 `NavigationFragment`？

因为官方已经提供了 `NavHostFragment`。自己写的话，需要重新实现页面添加、返回栈、状态保存、参数传递、深链和多返回栈。除非要加特殊的外层 UI 或共享逻辑，否则没必要再包一层。

底部导航的配合关系：

```text
BottomNavigationView  →  setupWithNavController(navController)
                       →  NavController 跳转
                       →  NavHostFragment 显示目标 Fragment
```

`BottomNavigationView` 不承载 Fragment；它只负责 Tab 显示和选中事件。

## 四、为什么一个 App 会有多个 Activity？

`Single Activity` 指的是“应用内部的普通页面尽量用 Fragment 承载”，不是 Android 强制规定。

保留多个 Activity 的常见原因：

1. **系统入口**：Launcher 只能启动 Activity，不能直接启动 Fragment。
2. **跨应用 / 深链**：其他应用或系统通过 Intent 打开一个 Activity。
3. **独立窗口或任务**：Activity 有独立 Window，可配置主题、`singleTop` / `singleTask`、Task。
4. **独立功能**：登录、扫码、音视频通话、WebView、支付流程等。
5. **系统回调**：相机、文件选择、权限等结果可以通过 Activity 或 Activity Result API 返回。
6. **学习目的**：Activity 生命周期、Intent、Back Stack、launchMode 必须用真实 Activity 观察。

本项目的结构是混合架构：

```text
MainActivity                  // 最终外壳、Launcher
└── NavHostFragment
    ├── BasicsFragment        // 安卓基础 Tab
    ├── UiFragment            // UI Tab
    ├── SystemFragment        // 系统功能 Tab
    └── NetworkFragment       // 网络数据 Tab

BasicsFragment
    → FirstActivity           // 原 MainActivity 的测试页
        → SecondActivity
            → ThirdActivity

BasicsFragment
    → FragmentLabActivity     // 纯 FragmentManager 实验
        → HomeFragment
            → DetailFragment
```

从 Tab 打开 `FirstActivity` 后，底部导航栏会消失，因为它是新的 Activity，不是当前 Activity 里的 Fragment。这是正常现象。

## 五、Activity 和 Fragment 之间怎么跳转

| 当前 | 目标 | 方式 |
| --- | --- | --- |
| Activity | Activity | `startActivity(Intent(...))` |
| Fragment | Activity | `startActivity(Intent(requireContext(), ...))` |
| Fragment | Fragment | `NavController.navigate(...)` 或 FragmentManager |
| Activity | Fragment | 通过 NavHost/NavController，或 FragmentManager 添加 |

示例：

```kotlin
// Fragment → Fragment，Navigation
findNavController().navigate(R.id.action_nav_basics_to_nav_detail)
findNavController().popBackStack()

// Fragment → Activity
startActivity(Intent(requireContext(), SecondActivity::class.java))

// Activity → Activity
startActivity(Intent(this, SecondActivity::class.java))

// Activity 手动添加 Fragment
supportFragmentManager.beginTransaction()
    .replace(R.id.fragment_container, HomeFragment())
    .addToBackStack(null)
    .commit()
```

常见场景：

- Tab 切换、列表到详情、向导步骤：Fragment → Fragment。
- 从页面打开相机、文件选择器、系统设置：Fragment → Activity。
- 登录、独立功能模块、跨应用页面：Activity → Activity。
- Activity 作为壳，加载初始 Fragment：Activity → Fragment。

不要用 `startActivity()` 切换底部 Tab，否则底部栏会消失，页面状态也不容易保留。

## 六、已经在项目中实现的实验

### 实验 1：FragmentLabActivity + HomeFragment

文件：

- `activity/FragmentLabActivity.kt`
- `ui/HomeFragment.kt`
- `res/layout/activity_fragment_lab.xml`

`FragmentLabActivity` 是手动 FragmentManager 实验的宿主，在 `onCreate` 中：

```kotlin
if (savedInstanceState == null) {
    supportFragmentManager.beginTransaction()
        .add(R.id.fragment_container, HomeFragment())
        .commit()
}
```

`savedInstanceState == null` 是为了避免旋转屏幕后重复添加 Fragment。

### 实验 2：Fragment → Fragment

**FragmentManager 版**：`HomeFragment` → `DetailFragment`

```kotlin
parentFragmentManager.beginTransaction()
    .replace(R.id.fragment_container, DetailFragment())
    .addToBackStack("home_to_detail")
    .commit()
```

`DetailFragment` 中返回：

```kotlin
parentFragmentManager.popBackStack()
```

**Navigation 版**：`BasicsFragment` → `BasicsDetailFragment`

```kotlin
findNavController().navigate(R.id.action_nav_basics_to_nav_detail)
findNavController().popBackStack()
```

进入 Navigation 详情页时底部导航栏隐藏，返回后恢复。

### 实验 3：MainActivity + 四个 Tab

文件：

- `MainActivity.kt`
- `res/navigation/nav_graph.xml`
- `res/menu/menu_bottom_nav.xml`

Tab 和导航图通过相同 ID 对应：

```text
nav_basics  -> BasicsFragment
nav_ui      -> UiFragment
nav_system  -> SystemFragment
nav_network -> NetworkFragment
```

`MainActivity` 中只需一行完成绑定：

```kotlin
bottomNav.setupWithNavController(navHost.navController)
```

### 实验 4：Fragment → Activity

`HomeFragment` 中有一个按钮，直接打开 `SecondActivity`：

```kotlin
startActivity(Intent(requireContext(), SecondActivity::class.java))
```

进入 `SecondActivity` 后，`FragmentLabActivity` 和 `HomeFragment` 会经历 `onPause`、`onStop`；按返回或调用 `finish()` 后回到原 Fragment。

### 实验 5：生命周期观察

所有实验日志统一使用 Tag：

```text
LabLifecycle
```

Logcat 过滤：

```text
tag:LabLifecycle
```

观察重点：

- Fragment 的 `onCreate`、`onStart`、`onResume`、`onPause`、`onStop` 受宿主 Activity 影响。
- 打开 `DetailFragment` 时，`HomeFragment` 的视图会销毁，观察 `onDestroyView`。
- 返回 `HomeFragment` 时，视图重新创建，观察 `onViewCreated` 再次出现。
- 打开 `SecondActivity` 时，宿主 Activity 和 Fragment 会暂停、停止。
- 旋转屏幕或打开开发者选项“不保留活动”，观察 Activity 重建和 Fragment 状态恢复。

不必死背回调顺序，重点理解“为什么这个回调会发生”。

## 七、两个容易混淆的点

1. **导航页不是 MainActivity 本身。**
   `MainActivity` 只负责外壳；四个分类页是 Fragment。
2. **NavHostFragment 是容器，不是业务页面。**
   它内部还有一层 FragmentManager，所以页面层级是 `MainActivity → NavHostFragment → BasicsFragment`。

另外，Navigation 组件可以支持每个 Tab 各自的返回栈，但那要在导航图中继续加入子页面和嵌套图；当前项目先保持四个 Tab 各一个页面，避免把“单 Activity 外壳”和“多返回栈”一次讲完。

## 八、如何运行验证

1. 启动 App，确认底部有“安卓基础 / UI / 系统功能 / 网络数据”。
2. 进入“安卓基础”，打开“FragmentManager 基础实验”。
3. 在 `HomeFragment` 点击“打开 DetailFragment”，再返回。
4. 点击“打开 SecondActivity”，在 SecondActivity 点击返回。
5. 回到“安卓基础”，打开“Navigation 详情实验”，再返回。
6. 用 Logcat 过滤 `tag:LabLifecycle` 观察生命周期。

构建命令：

```bash
./gradlew :app:assembleDebug
```
