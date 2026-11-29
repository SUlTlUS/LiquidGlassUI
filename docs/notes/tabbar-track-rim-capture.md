# 27 底栏拖动胶囊的底栏高光采样

2026-11-06，用户反馈：拖动选中胶囊变成玻璃后，采样背景中没有底栏自身的高光。

隐藏捕获层原先在启用 27 高光时关闭默认高光，也未接入 27 的 Track 高光，因此传入移动胶囊的背景缺少底栏边缘。仅给小胶囊增加自身高光不能解决这个问题。

按用户“外面加高光，里面没拖动的时候不要高光”的最新要求，外层底栏继续使用原有常态 Track 高光。隐藏捕获层仅在现有按压／拖动进度 `p > 0.001f` 时通过 `surfaceLayerBlock` 绘制 Track 高光；静止时不注入，避免内层胶囊采到高光。高光仍与逆采样变换分离。额外的捕获高度与按压缩放修改已撤回，`MeloXBottomChrome.kt` 和 `DockHighlight.kt` 已恢复本轮修改前内容。

此修复替代历史文档中“隐藏捕获层不注入高光”的 27 路径约束。材质与高光覆盖仍独立：是否捕获 Track 高光只由实际高光提供者决定。

回归源码补充于 `Ios27DockBodyTest.kt`，仅覆盖捕获层交互时加入 Track 高光、静止时关闭、外层高光保持，以及未加入额外变换。按项目当前要求只构建并编译测试源码，不运行测试、Lint、验证脚本或真机交互。视觉效果由用户验收。

本次调整后已通过 `:sample:assembleDebug :liquidglass-ios27:compileDebugUnitTestKotlin`（BUILD SUCCESSFUL）。APK 为 `sample/build/outputs/apk/debug/sample-debug.apk`。未运行测试；ADB 无连接设备，未安装或进行视觉验收。
