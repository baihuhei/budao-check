# 不导打卡 App · 安装到手机指南

本工程是一套**原生 Android（Kotlin）**项目，需要借助 **Android Studio** 编译成 APK 后安装到手机。
本机环境无法编译（无 Gradle / Android SDK），所以编译动作要在你自己的电脑上完成。

下面给你两条路：**路线 A 是正宗的原生安装**（对应你选的工程）；**路线 B 是零安装立刻当 App 用**（网页版一键"添加到主屏幕"，最快）。

---

## 路线 A：用 Android Studio 编译并安装（推荐）

### 1. 准备电脑环境
- 下载安装 **Android Studio**（官网 https://developer.android.com/studio ，国内可走 https://developer.android.google.cn/studio ）。
- 首次启动会引导你下载 **Android SDK** 和 **JDK**，一路点"下一步/Accept"即可（这一步**必须联网**，会下载几百 MB~1GB 左右）。

### 2. 打开工程
- 打开 Android Studio → `File → Open`（或欢迎页 `Open`）→ 选择本目录 `FitCheck/`（即包含 `settings.gradle.kts` 的那个文件夹）。
- 第一次打开会提示 **Gradle 同步（Sync）**：
  - 若右下角提示"Gradle wrapper 缺失/需要下载"，点 **OK / 自动修复**，Android Studio 会帮你下载 Gradle 并生成 `gradlew`。
  - 等待底部的 **Build / Sync** 进度条走完（首次要联网下载 Material3、AndroidX 等依赖，可能几分钟）。

### 3. 连接手机 或 用模拟器
两种选其一：

**方式一：真机（推荐，最接近真实 App）**
1. 手机：设置 → 关于手机 → 连续点"版本号"7 下，开启**开发者选项**。
2. 开发者选项里打开 **USB 调试**。
3. 用数据线连电脑，手机弹窗选"允许 USB 调试"。
4. Android Studio 顶部运行栏的设备下拉里应能看到你的手机（若看不到，换根线 / 重开 USB 调试 / 装手机驱动）。

**方式二：模拟器**
- Android Studio → `Tools → Device Manager → Create Device` → 选一款手机（如 Pixel 6）→ 下载一个系统镜像 → 启动。

### 4. 运行 / 安装
- 顶部点绿色 **▶ Run**（或 `Shift+F10`）。
- 选你的手机/模拟器 → 等待安装完成，手机会自动打开"不导打卡"App。

### 5. 导出可分享的 APK 安装包
- 菜单 `Build → Build Bundle(s) / APK(s) → Build APK(s)`。
- 编译完右下角弹提示，点 **locate**，拿到 `app-debug.apk`。
- 把这个 APK 发给手机，在手机上点击安装（首次需允许"安装未知来源应用"）。

> 提示：此 APK 是 `debug` 版，能正常用、能安装，只是没有正式签名。若以后要上架应用商店，再走 `Generate Signed Bundle / APK` 做正式签名即可——目前自用不需要。

---

## 路线 B：零安装，立刻当 App 用（网页版）

如果你只是想**马上在手机上用**，不想折腾电脑环境，网页版 `preview/index.html` 已经做好了完整功能：

1. 把 `FitCheck/preview/index.html` 传到手机（微信文件传输/邮箱/网盘都行），用手机浏览器打开。
2. 浏览器菜单 → **"添加到主屏幕"**（Add to Home screen），取名"不导打卡"。
3. 桌面会多出一个图标，点开就是全屏 App 体验，数据存在手机浏览器本地，无需联网。

这条路线**无需 Android Studio、无需联网编译**，功能与原生工程一致（双选择打卡、补打卡、日历双色、近 7 天状态柱状图）。

---

## 常见问题排查

| 现象 | 解决 |
|---|---|
| 打开工程后一直卡在 Gradle Sync | 第一次必须联网；检查代理/网络，或把 Android Studio 设为离线模式前先 Sync 一次 |
| 设备列表里找不到手机 | 重开 USB 调试；换数据线；装手机 USB 驱动；确认选了"文件传输"模式而非"仅充电" |
| 提示 `compileSdk` / SDK 未安装 | 打开 SDK Manager（`Tools → SDK Manager`）安装对应的 Android SDK Platform |
| 安装 APK 被拦截 | 手机设置里允许"安装未知来源应用"，或先用 USB 调试的 `Run` 方式装 |
| 想改 App 名字/图标 | 名字在 `app/src/main/res/values/strings.xml` 的 `app_name`；图标在 `app/src/main/res/drawable/ic_launcher.xml` |

---

## 工程结构速览
```
FitCheck/
├─ app/src/main/java/com/example/fitcheck/
│  ├─ MainActivity.kt            # 入口 + 底部三 Tab
│  ├─ data/   CheckInRecord.kt, RecordStore.kt   # 数据模型 + 本机存储
│  ├─ util/   DateUtils.kt, StreakUtils.kt        # 日期 / 连击
│  └─ ui/     HomeFragment / CalendarFragment / StatsFragment
│             CheckInDialog / RecordAdapter / DayBarChartView
├─ app/src/main/res/            # 布局、配色、主题、图标、菜单
├─ build.gradle.kts, settings.gradle.kts   # Gradle 配置
├─ preview/index.html           # 网页版 Demo（路线 B）
└─ GUIDE.md                      # 本文件
```
