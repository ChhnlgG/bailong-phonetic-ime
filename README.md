# 白珑音拼

支持美式英语音标、离线反查拼写和手动选词。

## 下载 v0.2.4 预发布 · 无需登录 GitHub

- [Android 0.2.4 APK](https://github.com/ChhnlgG/bailong-phonetic-ime/releases/download/v0.2.4/Bailong-IPA-Android-0.2.4.apk)：Android 7.0 及以上，可覆盖同签名旧版，不用先卸载。
- [Windows 小狼毫方案 0.2.2](https://github.com/ChhnlgG/bailong-phonetic-ime/releases/download/v0.2.4/Bailong-IPA-Windows-Rime-0.2.2.zip)：需支持 Lua 的小狼毫，不含 Android 皮肤。
- [完整源码 ZIP](https://github.com/ChhnlgG/bailong-phonetic-ime/releases/download/v0.2.4/Bailong-IPA-Source-0.2.4.zip) · [SHA-256 校验文件](https://github.com/ChhnlgG/bailong-phonetic-ime/releases/download/v0.2.4/SHA256SUMS.txt) · [发布说明](https://github.com/ChhnlgG/bailong-phonetic-ime/releases/tag/v0.2.4) · [上一版 v0.2.3](https://github.com/ChhnlgG/bailong-phonetic-ime/releases/tag/v0.2.3)

## 这版有什么变化

- **补全按前文排序**：只输入 /raɪ/，开启前文后，`turn` 后的补全更偏向 `right`，`please` 后更偏向 `write`。完整匹配读音的词仍然排在补全项前面。
- Android「语境」和 Windows「前词」只控制是否参考已提交的前文；关闭后仍用当前未提交、手动分词的短语进行排序。两端仍离线，未放开任何输入框的读取权限。
- **Android 短提示**：按空格或回车不能上屏时，普通文本栏会短暂提示「近音，请点选」或「没找到，试试退一音」，不会改动已经输入的内容。

沿用 0.2.3 的[简洁白珑键面](皮肤说明.md)：平时的候选栏只显示单词，空格与回车贴纸保留功能符号。Android 的 16 项 Robolectric 模拟测试、Java 核心测试及 librime + Lua 引擎回归通过；未在实体手机或 Windows 前端安装验证。

按音标找英文拼写，再选一个词上屏。支持 Android 系统键盘和 Windows 小狼毫方案，两端使用同一套离线美式英语词典。快速上手请看 [0.2 键位与试打指南](desktop/Bailong-IPA-Guide.pdf)。

## 界面预览

Android 0.2.3 模拟试打，非真机截图。

**320 dp 窄屏对照：** 左为空闲工具栏，右为拼读中的候选栏。空格和回车键上是原版白珑的贴纸。

![白珑音拼 0.2.3 的安卓窄屏模拟试打：左为空闲键盘，右为拼读时的英文候选](tests/results/Bailong-IPA-Preview-0.2.3.png)

**应用内试打页：** 打开应用就能练习，不必先启用系统输入法。

<img src="tests/results/Bailong-IPA-Preview-Practice-0.2.3.png" alt="白珑音拼 0.2.3 安卓模拟试打页，显示音标键盘、英文候选和已选单词" width="360">

## 0.2 新增

- **模糊音标**：拼错、漏掉、多按或颠倒一个音，也能看到部分「近音」候选。比如把 /kæt/ 的 /æ/ 按成 /e/，候选里仍可找 `cat`。精确匹配优先；Windows 保留近音标签。请点击相应候选或在 Windows 用数字键确认，空格不会替你接受近音。开关在 Android 的「模糊」，或 Windows 的方案选单及 `Ctrl+Shift+7`。
- **短语境排序**：开启「语境」后，`I can …` 和 `across the …` 再拼同一个 /siː/，首选分别是 `see` 和 `sea`。只重新排列与读音匹配的候选，不替你改字，也不是联网的整句预测。
- **连拼短语**：在词之间长按空格（Windows 按分号 `;`），最多连拼四词，再选整条候选。例如 `xy;kan;sxi` → `I can see`。不需要开系统键盘就能在 Android 应用内试打；词界不是上屏或空格。

近音仅尝试部分单音素编辑，短音串、专名、词库之外的发音或拼写不保证覆盖。大小写区别和同音词仍由人确认。不做开放式造句、语法改写或口语识别。

## Android

1. Android 7.0 及以上。以前安装同签名 0.1.0 的可直接更新；用其他密钥自行构建的 APK 不能直接覆盖。不要为安装关闭系统安全防护。
2. 打开应用先试打。成功后，从「启用键盘」进入系统设置，启用「白珑音拼」，再点「切换输入法」。右下角「换」可回原键盘。
3. 点候选只上屏所选拼写；短按空格符号提交首选并补空格，首选为近音时须明确点击。普通英文和数字可直接输入。
4. **隐私**：APK 不申请联网权限、不读剪贴板、不存输入历史。「语境」默认开启，可在键盘顶部关掉；开启时只在系统允许的普通文本栏请求光标前最多 64 字符，临时取最近两个英文词。系统正确标记的密码、数字、邮箱、网址及禁止个性化的输入框不读取语境。

源码入口：`android/src/org/bailong/phonime/MainActivity.java` 和 `PhoneticIME.java`；共用 `Board`、`Composer`、`Lexicon`。在 Linux 准备 JDK 17/21、Android SDK Platform 35、Build Tools 35.0.0、zip、openssl，设置 `ANDROID_HOME` 后运行：

```sh
bash build-android.sh
```

不下载构建依赖。成品在源码目录旁的 `build/`。首次构建可生成一把本地测试密钥；正式发布请用自己的发布密钥。**本源码包不包含已有测试私钥或密码。**

## Windows

使用官方[小狼毫](https://rime.im/download/)中支持 Lua 的发行版。0.2 是增量方案，不替换 0.1 的原有文件，也不包含 EXE 或小狼毫本体。

把 `desktop/rime/` 中下列三项复制到小狼毫托盘菜单「用户文件夹」所打开的位置（通常是 `%APPDATA%\Rime`），然后重新部署并选用「白珑音拼 0.2」。不要覆盖个人的 `rime.lua`、`default.custom.yaml` 或其他方案。

- `bailong_ipa_v02.schema.yaml`
- `bailong_ipa_v02_data/`（整个目录）
- `lua/bailong_ipa_v02.lua`（放入用户文件夹的 `lua/`）

键位沿用 0.1；`x` 是扩展前缀，顺序按键，不是组合键。`sxi` → /siː/，分号分词，数字选词；空格选当前非近音候选；Esc 清空拼读和暂存前词。方案选单或 `Ctrl+Shift+8` 可开启默认关闭的「前词」排序。Windows 方案只用当前会话里由本方案提交的最多两词（约 25 秒有效），**不读取其他应用已有的文字**。应用标识变化、切换到 ABC 或按 Esc 时清空。

详细路径和排障见 [Windows 安装说明](desktop/01-安装说明.txt)。`bailong_ipa.schema.yaml`、`bailong_ipa.dict.yaml` 是源码保留的 0.1 参考及原词典映射，不是 0.2 安装所需文件。

## 词典、模型及重建

- 美式读音底本：[CMUdict](https://github.com/cmusphinx/cmudict)；保留 40 个音标键、约 12.5 万种英文拼写。弱读和卷舌对应方式见 PDF，采用便于拼读的宽式标音。
- 拼写频率来自 [wordfreq 3.1.1](https://github.com/rspeer/wordfreq) 派生统计。上游署名和许可见 `dictionary/` 与两端资源中的 `LICENSE-DATA.txt`、`NOTICE.txt`。
- 短语境模型为手写样例和公开英语文本派生的二、三词权重，非聊天模型。来源、范围与重建见 `dictionary/CONTEXT-NOTICE.md`；不打包原书或用户数据。
- 用 `python tools/lexicon.py` 生成音标键、反查表和兼容 0.1 的 Rime 词典。运行 `python tools/context_model.py CORPUS_DIR` 可重建语境数据，目录下需要来源说明列出的 UTF-8 文本（文件名为 pg{编号}.txt）。再运行 `python tools/desktop_v02.py` 同步桌面数据。本源码已含生成的离线资源，普通构建无需下载语料。

## 已做与未做

- Java：检查模糊候选、准确优先、短语、开关、输入回退；遍历 133,893 个读音/拼写对核对原词库映射。
- Android：签名校验、API 29/35 的 Robolectric 启动页与键盘测试。0.2.3 还覆盖 320dp 窄屏的工具条／候选切换、贴纸操作键、真实长按手势和横屏。Windows：librime 1.13.1 + Lua 本地测试会话的真实按键、候选与提交验证。
- 这些测试不等同于在实体 Android 手机或 Windows 桌面安装；键盘仍为测试版。现有输入法建议保留，以便随时切回。
