# 模拟框架验证复跑

请在 Linux 上使用构建脚本生成的 classes 和签名 APK。单元与 Rime 验证命令见顶层 README.md。

Android 集成验证使用 JUnit 4.13.2、Robolectric 4.14.1 和同版本运行依赖。推荐在本地 Android Gradle 测试项目中使用
testOptions.unitTests.includeAndroidResources = true，并把本项目 android/{AndroidManifest.xml,res,assets,src} 作为主 source set，
两个 Android 测试作为 test source set。运行测试时，先在工作目录下创建 build/ 供 KeyboardRender 写入结果。

本次验证使用不依赖 Gradle 的 Shell 配置；可复用 run-robolectric.sh。外部测试库不打入应用或本源码包。
1. 用 Maven 或 Gradle 解析 JUnit、Robolectric 和运行时依赖到单一目录，其中 AAR 解包提供 classes.jar，避免同名冲突。
2. 在该目录的同级准备官方 Robolectric 的 android-all-instrumented-10-robolectric-5803371-i7.jar 和
   android-all-instrumented-15-robolectric-12650502-i7.jar。依赖集合放在该目录的 jars/ 下。
3. export ROBOLECTRIC_HOME=上述目录，ANDROID_HOME=Android SDK 根目录。
4. 在源码目录执行 bash tests/run-robolectric.sh。套件使用程序的模拟输入框，无须真实用户数据、权限或在线服务。
终端的 Invalid ID 0x00000000 是此模拟环境对无资源 ID 视图的诊断信息。请以 JUnit 输出和实际截图为准。
