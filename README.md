# AI 聊天 Android 应用

一个功能完整的 Android AI 聊天应用，支持自定义 API 配置、对话功能和图片生成。

## 功能特点

- 📝 **对话功能**: 与 AI 进行自然语言对话
- 🖼️ **图片生成**: 生成自定义图片
- ⚙️ **API 配置**: 可自定义聊天和图片 API 的地址和密钥
- 🔄 **自动重试**: 可选的自动重试功能，当 API 返回拒绝信息时自动重新发送
- 💾 **数据持久化**: 聊天历史和图片历史自动保存
- 🎨 **现代化 UI**: 使用 Jetpack Compose 和 Material Design 3

## 技术栈

- **语言**: Kotlin
- **UI 框架**: Jetpack Compose + Material Design 3
- **架构**: MVVM
- **依赖注入**: Hilt
- **数据库**: Room
- **数据存储**: DataStore Preferences
- **网络**: Retrofit + OkHttp
- **图片加载**: Coil
- **导航**: Navigation Compose

## 项目结构

```
com.aichat.app/
├── data/
│   ├── database/          # Room 数据库相关
│   │   ├── entity/        # 数据实体
│   │   ├── dao/           # 数据访问对象
│   │   └── AppDatabase.kt
│   ├── datastore/         # DataStore 配置
│   ├── api/               # API 相关
│   │   ├── ChatRequest.kt
│   │   ├── ChatResponse.kt
│   │   ├── ImageGenerationRequest.kt
│   │   ├── ImageGenerationResponse.kt
│   │   ├── ChatApiService.kt
│   │   ├── ImageApiService.kt
│   │   └── RetryInterceptor.kt
│   └── repository/        # 数据仓库
├── di/                    # Hilt 依赖注入模块
├── ui/
│   ├── chat/              # 聊天界面
│   ├── settings/          # 设置界面
│   ├── imagegen/          # 图片生成界面
│   ├── navigation/        # 导航
│   └── theme/             # 主题
├── MainActivity.kt
└── AIChatApplication.kt
```

## 使用说明

1. **配置 API**: 首次使用时，点击右上角的设置图标，输入你的 API 地址和密钥
2. **开始聊天**: 在聊天界面输入消息，点击发送
3. **生成图片**: 点击右上角的图片图标，输入描述生成图片
4. **启用自动重试**: 在设置中开启自动重试功能（可选）

## 构建项目

1. 使用 Android Studio 打开项目
2. 同步 Gradle
3. 连接 Android 设备或启动模拟器
4. 点击运行按钮

## 最低系统要求

- Android 8.0 (API 26) 或更高版本
