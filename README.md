# 白珑音拼 0.1.0

安卓原生 InputMethodService 和 Windows 小狼毫/Rime 方案，共享一套美式英语的音标反查表。
主流程是输入音素、查询拼写、手动选同音词。英语词本身才交给目标应用。
手机包含独立练习界面，不必先启用系统键盘；电脑按物理键组合、预编辑区实时显示音标。
快速上手见 desktop/Bailong-IPA-Guide.pdf、desktop/01-安装说明.txt。

## Android

- Android 7.0 / API 24 起。使用 API 35 编译和设定目标。AndroidManifest.xml 里没有 uses-permission；
  服务的 BIND_INPUT_METHOD 是由系统持有的绑定限制，并非给本应用申请联网权限。
- 先打开白珑音拼，点 s、iː、sea 在应用内练习；确认来源和读写范围后再到设置中启用。安装测试 APK 时不要关闭系统的安全防护。
- 选词只提交该单词；成词时按空格提交首项并追加空格。ABC 和数字可直接输入，键盘右下的「换」可以切回常用输入法。
- 读取的编辑器元数据只有输入栏类型和操作类型，不读取周边文本或剪贴板。组合在键盘本地维护；切换输入栏时清空。系统正确标记的密码栏只显示切换入口。
- 源码：android/src/org/bailong/phonime/。主入口 MainActivity 和 PhoneticIME 共用 Board。Composer 管理组合和提交，Lexicon 是纯 Java 排序索引，从资产读取，无运行时网络或后端。
- 在 Linux 上准备 JDK 17/21、Android SDK Platform 35、Build Tools 35.0.0、zip、openssl。把 ANDROID_HOME 设为 SDK 根目录，执行：

      bash build-android.sh

  脚本不下载依赖，成品在当前源码目录的同级 build/。首次构建自动生成本地**测试**密钥；务必保管好它，发布正式版本请改用自己的发布密钥。
  本包不分发原测试私钥。用不同密钥重编译后，不能直接覆盖安装现有测试 APK。

## Windows

- 成品就是 desktop/rime/ 中两个 YAML 源文件。参照 desktop/01-安装说明.txt 放入小狼毫的用户目录，选中并重新部署。
- 小狼毫本体不包含在此包。方案无 exe、无键盘钩子、无后台服务，不自动变更用户的中文输入方案。

## 词典、排序与重建

- 底本：https://github.com/cmusphinx/cmudict ，源文件 dictionary/cmudict.dict。SHA-256：
  81917843c7f44ce2b094ac63873c2c7a4cf802040792c455ba3ca406891c3d22
- 过滤非词条符号和大部分单独字母，保留多数专名；区分弱读 AH0 → ə 和 AH1/2 → ʌ；
  ER0 → ər，ER1/2 → ɜːr；忽略重音数字。现有 40 个点选音素，非严格窄式标音。发音保留原美式词典变体。
- 安卓和桌面共用同一个反查索引：125,088 个不同拼写，133,893 个读音/拼写对，114,993 个读音键串。按词频排序，补全次序因引擎而异。
- 排序由 Robyn Speer 的 wordfreq 3.1.1 英语统计衍生：https://github.com/rspeer/wordfreq 。数据索引采用 CC BY-SA 4.0，
  原始 CMUdict 许可另见 dictionary/LICENSE-CMUDICT.txt，署名和上游数据许可见 desktop/NOTICE.txt 与 desktop/LICENSE-DATA.txt，已同样打包入 APK。
- 已含编译好的词典资产。要从底本重建，在隔离环境安装 Python 3.10+、wordfreq==3.1.1，运行：

      python tools/lexicon.py

  会同时生成 Android 的 Keys.java、二进制词典和 Rime 的两份 YAML。重建速查卡另需 PyMuPDF、ReportLab 与 DejaVu 系统字体，执行 python tools/guide.py。
  改键时只改 tools/lexicon.py 的 rows，更新例词和测试，不要只改某一端的生成物。

## 回归验证

- 纯 Java：安装 JDK 后，执行 bash tests/check-core.sh。它也会遍历所有词条，比对安卓二进制索引和 Rime 源表的精确候选集。
- librime 1.13.1：安装开发包和 Rime prelude，建立专用空白测试目录（不要指向用户自己的 Rime 目录），示例：

      dir=$(mktemp -d)
      cp desktop/rime/*.yaml "$dir/"
      printf 'patch:\n  schema_list:\n    - schema: bailong_ipa\n' > "$dir/default.custom.yaml"
      g++ -std=c++17 tests/rime_test.cpp -lrime -o "$dir/test"
      "$dir/test" /usr/share/rime-data "$dir"

  按键通过 librime C API 注入独立测试会话，检查音标预编辑、候选、同音词选择、提交、退格及 Esc 取消。不是真机 Windows UI 自动化。
- Android：Robolectric 4.14.1 + JUnit 4.13.2，读取已打包资源，在模拟框架里对启动页和原生 IME 的触控、选词、编辑器提交、切换框、密码栏做验证。
  API 29 和 35，各两个测试；另在 API 35 通过原生绘制模式渲染练习界面。测试使用模拟 InputConnection，并未在实体手机上安装。
  测试用源码见 tests/AndroidBoardTest.java、tests/KeyboardRender.java。复跑说明在 tests/README.md。
- 具体输出与截图见 tests/results/。本次构建的源码压缩包不包含私钥、证书密码或第三方 SDK。

## 尚未覆盖

英文按词选取，不做整句预测、不自动学习、不支持所有口音。专名和缩写可能需要通过 ABC 手动处理。用户原有输入法应保留作后备。
Android 各家定制系统的权限页、Windows 的小狼毫前端及第三方应用兼容性尚待实机确认。
