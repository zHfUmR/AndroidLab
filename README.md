# AndroidLab

Android 原生开发学习项目。

当前已包含 Activity / Fragment / Navigation 基础实验，以及一个单 Activity 底部导航外壳；UI、系统功能、网络数据等模块先保留占位页，后续按学习进度补充。

## 项目结构

```text
AndroidLab/
├── app/
│   └── src/main/
│       ├── java/com/example/androidlab/
│       │   ├── MainActivity.kt # 单 Activity 外壳
│       │   ├── activity/       # Activity 实验、FragmentManager 宿主
│       │   ├── ui/             # Fragment 页面
│       │   ├── data/           # Repository、数据模型
│       │   ├── network/        # Retrofit、OkHttp
│       │   ├── database/       # Room
│       │   └── ble/            # BLE 实验
│       └── res/
│           ├── layout/
│           ├── menu/
│           ├── navigation/
│           ├── values/
│           └── drawable/
├── docs/
│   └── activity-fragment.md    # Activity / Fragment 学习解答
└── README.md
```

## 学习文档

- [Activity、Fragment 与 Navigation 解答](docs/activity-fragment.md)
