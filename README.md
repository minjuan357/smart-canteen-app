# SmartCanteen-APP

智慧校园食堂点餐 · 原生 Android 期末作品

> 选题：作业要求第（3）项 —— 用 Jetpack Compose 重构整合现有 Web 作业为原生 App。
> Gitee 仓库：https://gitee.com/kly386/smart-canteen-app

## 技术栈

- Kotlin + Jetpack Compose（Material 3）
- MVVM + Repository + Navigation Compose
- Retrofit + OkHttp + Gson | DataStore | Coil
- 后端复用：Spring Boot + MySQL + Redis（详见原 Web 项目）

## 目录结构

```
SmartCanteen-APP/
├── app/src/main/java/com/smartcanteen/app/
│   ├── core/          网络层 / 数据模型 / 本地存储 / 全局配置
│   ├── navigation/    Navigation 路由与登录守卫
│   ├── theme/         Material 3 主题与三端配色
│   └── feature/       按模块划分的界面（login / student / merchant / admin / delivery / common）
├── docs/              项目计划书 / 团队分工 / 需求设计测试文档
└── gradle/            version catalog（依赖版本统一管理）
```

## 当前状态

- [x] M0 工程骨架（Gradle + Compose + 网络层 + 导航 + 主题）
- [ ] M1 网络与登录
- [ ] M2 学生端主线
- [ ] M3 商家端
- [ ] M4 管理与校园配送端（勤工助学 + 跑腿费担保交易）
- [ ] M5 测试与定稿

详见 `docs/项目计划书.md` 与 `docs/团队分工.md`。

## 运行说明

1. 用 Android Studio（Ladybug 或更新版本）打开本项目，等待 Gradle Sync 完成；
2. 启动 Spring Boot 后端（端口 8080）；
3. 修改 `core/AppConfig.kt` 中的 `BASE_URL`：
   - 模拟器：`http://10.0.2.2:8080/`
   - 真机：`http://<电脑局域网IP>:8080/`（手机与电脑需同一 WiFi）
4. 运行 App。

> 应用标题请替换为「姓名+学号」：修改 `res/values/strings.xml` 中的 `app_name`。
