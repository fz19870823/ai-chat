# 构建和测试说明

## 前置条件

1. **Android Studio** (推荐 Hedgehog 或更高版本)
2. **JDK 17** 或更高版本 (已检测到 Java 24，符合要求)
3. **Android SDK** (API 26 到 API 34)

## 方式一：使用 Android Studio 构建 (推荐)

1. **打开项目**:
   - 启动 Android Studio
   - 选择 "Open an Existing Project"
   - 选择 `d:\Github\ai-chat` 目录

2. **同步 Gradle**:
   - Android Studio 会自动检测并同步 Gradle 项目
   - 如果提示下载 Gradle wrapper，点击 "OK"
   - 等待同步完成 (可能需要几分钟)

3. **配置 SDK**:
   - 如果提示缺少 SDK，点击 "Install missing SDK package(s)"
   - 或者通过 `Tools > SDK Manager` 安装需要的 SDK 版本

4. **构建 Debug APK**:
   - 点击菜单 `Build > Build Bundle(s) / APK(s) > Build APK(s)`
   - 等待构建完成
   - APK 文件位置: `app/build/outputs/apk/debug/app-debug.apk`

5. **运行和测试**:
   - 连接 Android 设备或启动模拟器
   - 点击工具栏的 "Run" 按钮 (绿色三角形)
   - 选择目标设备并确认

## 方式二：命令行构建

### 1. 配置 local.properties

在项目根目录创建 `local.properties` 文件：

```properties
sdk.dir=C:\\Users\\你的用户名\\AppData\\Local\\Android\\Sdk
```

将路径替换为你实际的 Android SDK 路径。

### 2. 下载 Gradle Wrapper (如果需要)

在 Android Studio 中打开项目一次会自动下载，或者手动下载。

### 3. 构建命令

```powershell
# Windows PowerShell
cd d:\Github\ai-chat

# 清理构建
.\gradlew.bat clean

# 构建 Debug APK
.\gradlew.bat assembleDebug

# 构建 Release APK
.\gradlew.bat assembleRelease

# 运行测试
.\gradlew.bat test

# 运行 Android 仪器化测试 (需要连接设备)
.\gradlew.bat connectedAndroidTest
```

## 测试说明

### 功能测试清单

1. **设置页面测试**:
   - [ ] 输入聊天 API 地址和密钥
   - [ ] 输入图片 API 地址和密钥
   - [ ] 开启/关闭自动重试开关
   - [ ] 保存配置并验证成功提示

2. **聊天功能测试**:
   - [ ] 发送简单消息
   - [ ] 验证 AI 回复显示
   - [ ] 验证消息历史保存
   - [ ] 测试清空消息功能

3. **图片生成测试**:
   - [ ] 输入图片描述
   - [ ] 选择不同尺寸
   - [ ] 生成图片
   - [ ] 验证图片显示

### 自动重试测试

1. 配置 API 并开启自动重试
2. 发送可能触发拒绝的消息 (视具体 API 而定)
3. 观察是否有重试行为

## 常见问题

### 1. Gradle 同步失败
- 检查网络连接
- 配置 Gradle 镜像源 (在 `gradle.properties` 中)
- 清除缓存: `File > Invalidate Caches / Restart`

### 2. SDK 版本问题
- 通过 SDK Manager 安装 API 34
- 在 `app/build.gradle.kts` 中调整 `compileSdk` 和 `targetSdk`

### 3. 构建缓慢
- 启用离线模式: `File > Settings > Build, Execution, Deployment > Gradle`
- 增加 Gradle 内存: 修改 `gradle.properties` 中的 `org.gradle.jvmargs`

## APK 位置

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release.apk`

## 下一步

构建成功后：
1. 在设备上安装 APK 进行测试
2. 配置你的 API 地址和密钥
3. 开始使用聊天和图片生成功能
