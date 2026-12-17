# 白珑音拼 0.2 验证

先进入源码根目录。以下为本地回归，不会向 GitHub 发布，不用用户的现有输入法配置。

- **核心**：JDK 17+。运行 `bash tests/check-core.sh`。覆盖准确／近音／补全分组，短语和拼写对齐，并遍历完整索引。
- **Android**：先用 `ANDROID_HOME` 指定 Android SDK；运行 `bash build-android.sh` 编译测试包。再设置 `ROBOLECTRIC_HOME`，
  其中 `jars/` 含 Robolectric 4.14.1、JUnit 4.13.2 及其运行库，环境根目录有 API 29 / 35 的 instrumented android-all。
  运行 `bash tests/run-robolectric.sh`；覆盖试打、系统键盘的假 InputConnection、语境权限与字段切换。
  Native Graphics Mode 下生成 `build/practice.png`、`build/ime-idle-320.png`、`build/ime-candidates-320.png` 和其他窄屏快照。
  窄屏和横屏测试检查标签文字、字形是否被裁切、候选顺序和实际点击事件。
- **Rime**：原生 C++17、librime 1.13.1（开发包、Rime prelude）与可加载的 librime-lua 模块。
  新建空测试用户目录，拷贝 `desktop/rime/` 中 0.2 方案、`lua/` 与 `bailong_ipa_v02_data/` 三项，启用测试 schema：
  
  ```sh
  dir=$(mktemp -d)
  cp -r desktop/rime/{bailong_ipa_v02.schema.yaml,bailong_ipa_v02_data,lua} "$dir/"
  printf 'patch:\n  schema_list:\n    - schema: bailong_ipa_v02\n' > "$dir/default.custom.yaml"
  g++ -std=c++17 tests/rime_v02_test.cpp -lrime -ldl -o "$dir/test"
  "$dir/test" /usr/share/rime-data "$dir" /path/to/librime-lua.so
  ```
  
  最后一个参数为由系统发行版提供的 Lua 动态模块路径。覆盖近音不自动上屏、标签、按键／排序／密码模式、词界短语。
- `results/` 中随包提供构建时的测试输出和实际测试界面。没有实体 Android 手机或 Windows 小狼毫前端的安装测试。

0.2.4 预览新增：两端补全按前文排序，精确／近音分组保持优先；限制字段和前文开关仍可阻止取前文，当前手动分词短语的排序不受该开关影响；320dp 检查空格、回车不提交时的短暂提示。见 [本次验证记录](results/preview-0.2.4/)。
