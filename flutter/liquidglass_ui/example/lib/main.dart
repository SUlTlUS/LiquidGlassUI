import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

import 'catalog.dart';
import 'pages/listening_mode_page.dart';
import 'pages/mechanism_pages.dart';
import 'pages/native_examples.dart';
import 'pages/tabbar_page.dart';

void main() {
  runApp(const LiquidGlassDemoApp());
}

/// Mirrors `MainActivity.kt` + `IphoneExamples.kt` 1-to-1:
/// - Root 3 tabs (`组件` / `说明` / `设置`) with floating bottom [GlassTabBar]
/// - `组件` -> `手机示例` 5-group catalog -> Category variant list -> Live Example
///   (with `标签栏` and `听音模式` opening directly from root)
/// - `说明` -> exact `NotesPage` layout specification & component overview
/// - `设置` -> exact `SettingsPage` controls (theme, color style, drag limit, wallpaper)
class LiquidGlassDemoApp extends StatefulWidget {
  const LiquidGlassDemoApp({super.key});

  @override
  State<LiquidGlassDemoApp> createState() => _LiquidGlassDemoAppState();
}

class _LiquidGlassDemoAppState extends State<LiquidGlassDemoApp> {
  int _tab = 0;
  int _themeMode = 0; // 0: 跟随系统, 1: 浅色, 2: 深色
  GlassColorStyle _colorStyle = GlassColorStyle.vivid;
  Color _accentColor = const Color(0xFF0066D8);
  LiquidGlassQuality _quality = LiquidGlassQuality.ultra;
  GlassSurfacePreset _surfacePreset = GlassSurfacePreset.regular;
  bool _pureBlack = false;
  bool _limitButtonDrag = true;
  DemoWallpaper _wallpaper = DemoWallpaper.none;

  @override
  Widget build(BuildContext context) {
    final platformDark =
        WidgetsBinding.instance.platformDispatcher.platformBrightness ==
        Brightness.dark;
    final dark = switch (_themeMode) {
      1 => false,
      2 => true,
      _ => platformDark,
    };

    return GlassTheme(
      darkTheme: dark,
      accentColor: _accentColor,
      colorStyle: _colorStyle,
      pureBlack: _pureBlack,
      quality: _quality,
      surfacePreset: _surfacePreset,
      limitButtonDrag: _limitButtonDrag,
      child: Ios27PageTheme(
        darkTheme: dark,
        accentColor: _accentColor,
        child: Builder(
          builder: (context) => MaterialApp(
            title: 'LiquidGlass UI · iOS 27',
            debugShowCheckedModeBanner: false,
            theme: Theme.of(context),
            builder: GlassTheme.appBuilder,
            home: _MainShell(
              tab: _tab,
              onTabChanged: (i) => setState(() => _tab = i),
              themeMode: _themeMode,
              onThemeModeChanged: (v) => setState(() => _themeMode = v),
              colorStyle: _colorStyle,
              onColorStyleChanged: (v) => setState(() => _colorStyle = v),
              accentColor: _accentColor,
              onAccentColorChanged: (v) => setState(() => _accentColor = v),
              quality: _quality,
              onQualityChanged: (v) => setState(() => _quality = v),
              surfacePreset: _surfacePreset,
              onSurfacePresetChanged: (v) =>
                  setState(() => _surfacePreset = v),
              pureBlack: _pureBlack,
              onPureBlackChanged: (v) => setState(() => _pureBlack = v),
              limitButtonDrag: _limitButtonDrag,
              onLimitButtonDragChanged: (v) =>
                  setState(() => _limitButtonDrag = v),
              wallpaper: _wallpaper,
              onWallpaperChanged: (v) => setState(() => _wallpaper = v),
            ),
          ),
        ),
      ),
    );
  }
}

class _MainShell extends StatefulWidget {
  const _MainShell({
    required this.tab,
    required this.onTabChanged,
    required this.themeMode,
    required this.onThemeModeChanged,
    required this.colorStyle,
    required this.onColorStyleChanged,
    required this.accentColor,
    required this.onAccentColorChanged,
    required this.quality,
    required this.onQualityChanged,
    required this.surfacePreset,
    required this.onSurfacePresetChanged,
    required this.pureBlack,
    required this.onPureBlackChanged,
    required this.limitButtonDrag,
    required this.onLimitButtonDragChanged,
    required this.wallpaper,
    required this.onWallpaperChanged,
  });

  final int tab;
  final ValueChanged<int> onTabChanged;
  final int themeMode;
  final ValueChanged<int> onThemeModeChanged;
  final GlassColorStyle colorStyle;
  final ValueChanged<GlassColorStyle> onColorStyleChanged;
  final Color accentColor;
  final ValueChanged<Color> onAccentColorChanged;
  final LiquidGlassQuality quality;
  final ValueChanged<LiquidGlassQuality> onQualityChanged;
  final GlassSurfacePreset surfacePreset;
  final ValueChanged<GlassSurfacePreset> onSurfacePresetChanged;
  final bool pureBlack;
  final ValueChanged<bool> onPureBlackChanged;
  final bool limitButtonDrag;
  final ValueChanged<bool> onLimitButtonDragChanged;
  final DemoWallpaper wallpaper;
  final ValueChanged<DemoWallpaper> onWallpaperChanged;

  @override
  State<_MainShell> createState() => _MainShellState();
}

class _MainShellState extends State<_MainShell> {
  final _rootScroll = ScrollController();
  final _notesScroll = ScrollController();
  final _settingsScroll = ScrollController();
  double _rootBlur = 0.0;
  double _notesBlur = 0.0;
  double _settingsBlur = 0.0;

  @override
  void initState() {
    super.initState();
    _rootScroll.addListener(() => _syncBlur(_rootScroll, 0));
    _notesScroll.addListener(() => _syncBlur(_notesScroll, 1));
    _settingsScroll.addListener(() => _syncBlur(_settingsScroll, 2));
  }

  void _syncBlur(ScrollController ctrl, int page) {
    final alpha = (ctrl.offset / 30.0).clamp(0.0, 1.0);
    if (page == 0 && (alpha - _rootBlur).abs() > 0.02) {
      setState(() => _rootBlur = alpha);
    } else if (page == 1 && (alpha - _notesBlur).abs() > 0.02) {
      setState(() => _notesBlur = alpha);
    } else if (page == 2 && (alpha - _settingsBlur).abs() > 0.02) {
      setState(() => _settingsBlur = alpha);
    }
  }

  @override
  void dispose() {
    _rootScroll.dispose();
    _notesScroll.dispose();
    _settingsScroll.dispose();
    super.dispose();
  }

  void _openCategory(String category) {
    if (category == 'Tab Bar') {
      _pushPage(TabBarExamplePage(onBack: () => Navigator.of(context).pop()));
      return;
    }
    if (category == 'Listening Mode') {
      _pushPage(
        ListeningModeExamplePage(onBack: () => Navigator.of(context).pop()),
      );
      return;
    }
    _pushPage(
      _CategoryListPage(
        category: category,
        onBack: () => Navigator.of(context).pop(),
        onSelectExample: _openExample,
      ),
    );
  }

  void _openExample(DemoExample entry) {
    if (entry.key == 'melox-tabbar') {
      _pushPage(TabBarExamplePage(onBack: () => Navigator.of(context).pop()));
      return;
    }
    if (entry.key == 'listening-mode') {
      _pushPage(
        ListeningModeExamplePage(onBack: () => Navigator.of(context).pop()),
      );
      return;
    }
    if (entry.key == 'ios27-menu' ||
        entry.key == 'ios27-popup' ||
        entry.key == 'ios27-theme') {
      _pushPage(
        Ios27MechanismPage(
          exampleKey: entry.key,
          onBack: () => Navigator.of(context).pop(),
          colorStyle: widget.colorStyle,
          onColorStyleChanged: widget.onColorStyleChanged,
        ),
      );
      return;
    }
    _pushPage(
      NativeExampleDetailPage(
        entry: entry,
        wallpaper: widget.wallpaper,
        onBack: () => Navigator.of(context).pop(),
      ),
    );
  }

  void _pushPage(Widget page) {
    Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => page));
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final topInset = MediaQuery.paddingOf(context).top;
    final activeBlur = switch (widget.tab) {
      0 => _rootBlur,
      1 => _notesBlur,
      _ => _settingsBlur,
    };

    return GlassTabBarScaffold(
      backgroundColor: colors.page,
      items: const [
        GlassTab('组件', glyph: GlassGlyphs.appsList),
        GlassTab('说明', glyph: GlassGlyphs.info),
        GlassTab('设置', glyph: GlassGlyphs.settings),
      ],
      selectedIndex: widget.tab,
      onSelectedIndexChange: widget.onTabChanged,
      layout: const GlassTabBarLayout(
        compact: true,
        avoidNavigationBar: true,
      ),
      overlay: Positioned(
        top: 0,
        left: 0,
        right: 0,
        child: GlassTopChrome(
          blurAlpha: activeBlur,
          height: topInset + 16,
          surfaceColor: colors.page,
        ),
      ),
      body: IndexedStack(
        index: widget.tab,
        children: [
          _buildPhoneExamplesRoot(context, topInset),
          _buildNotesPage(context, topInset),
          _buildSettingsPage(context, topInset),
        ],
      ),
    );
  }

  /// Mirrors `IphoneRootBackPreview` in `IphoneExamples.kt`.
  Widget _buildPhoneExamplesRoot(BuildContext context, double topInset) {
    final grouped = <String, List<DemoExample>>{};
    for (final item in demoCatalog) {
      grouped.putIfAbsent(item.category, () => []).add(item);
    }
    final variantCount = demoCatalog.where((e) => !e.isSourceMechanism).length;
    final sourceCount = demoCatalog.where((e) => e.isSourceMechanism).length;

    return SingleChildScrollView(
      controller: _rootScroll,
      padding: EdgeInsets.only(top: topInset, bottom: 120),
      child: Ios27PageContent(
        children: [
          Ios27PageHeader(
            title: '手机示例',
            subtitle: '当前标准：iOS 27 (Flutter)\n$variantCount 个交互变体 · $sourceCount 个源码示例',
          ),
          for (final group in demoCategoryGroupOrder)
            Ios27ListSection(
              child: Ios27ListRows<String>(
                items: group.where((c) => grouped.containsKey(c)).toList(),
                itemBuilder: (context, category, _) {
                  final items = grouped[category]!;
                  return Ios27ListRow(
                    title: demoCategoryTitle(category),
                    detail: '${items.length}',
                    onTap: () => _openCategory(category),
                  );
                },
              ),
            ),
          const SizedBox(height: 16),
        ],
      ),
    );
  }

  /// Mirrors `NotesPage()` in `MainActivity.kt`.
  Widget _buildNotesPage(BuildContext context, double topInset) {
    final colors = Ios27PageTheme.of(context);
    return SingleChildScrollView(
      controller: _notesScroll,
      padding: EdgeInsets.only(top: topInset, bottom: 120),
      child: Ios27PageContent(
        children: [
          const Ios27PageHeader(title: '使用说明', subtitle: '布局层与玻璃层保持独立'),
          Ios27ListSection(
            child: Ios27ListRow(
              title: '界面与显示',
              subtitle: '统一底色、文字与内容间距',
              disclosure: false,
              leading: Ios27IconTile(
                color: colors.accent,
                tall: true,
                child: const GlassGlyphIcon(
                  GlassGlyphs.settings,
                  color: Colors.white,
                  size: 24,
                ),
              ),
            ),
          ),
          Ios27ListSection(
            title: '内容布局',
            emphasis: Ios27SectionEmphasis.prominent,
            footer: '列表使用实色背景；玻璃导航和交互控件直接复用 FlClash iOS 27 引擎。',
            child: Ios27ListRows<(String, String)>(
              items: const [
                ('标准列表', '52 dp'),
                ('双行列表', '68 dp'),
                ('页面边距', '16 dp'),
                ('分组间距', '10 dp'),
                ('分组圆角', '26 dp'),
              ],
              itemBuilder: (_, item, _) => Ios27ListRow(
                title: item.$1,
                detail: item.$2,
                subtitle: item.$1 == '双行列表' ? '说明文字与标题自然分层' : null,
                disclosure: false,
              ),
            ),
          ),
          Ios27ListSection(
            title: '阅读体验',
            emphasis: Ios27SectionEmphasis.extraProminent,
            child: Ios27ListRow(
              title: '大字体支持',
              subtitle: '行高随内容增长，保持完整显示；长标题与多行中文不会被固定高度截断。',
              disclosure: false,
              leading: Ios27IconTile(
                color: colors.accent,
                child: Text(
                  'Aa',
                  style: Ios27Tokens.footnote.copyWith(color: Colors.white),
                ),
              ),
            ),
          ),
          Ios27ListSection(
            title: '布局层',
            child: Ios27ListRows<(String, String)>(
              items: const [
                ('Ios27PageTheme', '只向页面和列表提供颜色，不覆盖 MaterialTheme。'),
                ('Ios27ListSection', '整组圆角、连续行与内缩分隔线；无需为每行单独画胶囊。'),
                ('Ios27ListRow', '支持标题、说明、详情、前置图标和现有交互控件。'),
              ],
              itemBuilder: (_, item, _) => Ios27ListRow(
                title: item.$1,
                subtitle: item.$2,
                disclosure: false,
              ),
            ),
          ),
          Ios27ListSection(
            title: '玻璃层',
            footer: 'Flutter iOS 27 引擎移植自 FlClash（GPL-3.0），供 Android < 13 及跨平台 Flutter 使用。',
            child: Ios27ListRows<(String, String)>(
              items: const [
                ('iOS 27 玻璃渲染', '基于 FlClash liquid_glass.frag 与 LiquidGlassHost 单次离屏捕获，最低支持 API 24。'),
                ('组件一一对应', 'GlassTheme、GlassScene、GlassButton、GlassButtonGroup、GlassSwitch、GlassSlider、GlassTabBar、GlassMorphMenu、GlassPopupBox、GlassDialog、GlassModal 与 124 图标。'),
              ],
              itemBuilder: (_, item, _) => Ios27ListRow(
                title: item.$1,
                subtitle: item.$2,
                disclosure: false,
              ),
            ),
          ),
        ],
      ),
    );
  }

  /// Mirrors `SettingsPage()` in `MainActivity.kt`.
  Widget _buildSettingsPage(BuildContext context, double topInset) {
    final colors = Ios27PageTheme.of(context);
    final accents = const [
      ('系统蓝', Color(0xFF0066D8)),
      ('珊瑚红', Color(0xFFFF383C)),
      ('翡翠绿', Color(0xFF34C759)),
      ('琥珀橙', Color(0xFFFF8D28)),
      ('靛紫', Color(0xFF6F42C1)),
    ];

    return SingleChildScrollView(
      controller: _settingsScroll,
      padding: EdgeInsets.only(top: topInset, bottom: 120),
      child: Ios27PageContent(
        children: [
          const Ios27PageHeader(title: '设置', subtitle: '页面与列表的设计参考'),
          Ios27ListSection(
            title: '整体标准',
            footer: 'Flutter 版固定采用 FlClash iOS 27 引擎，兼容 Android 13 以下系统（API 24+）。',
            child: Ios27ListRow(
              title: 'iOS 27 (Flutter)',
              disclosure: false,
              trailing: GlassGlyphIcon(
                GlassGlyphs.check,
                color: colors.accent,
                size: 20,
              ),
            ),
          ),
          Ios27ListSection(
            title: '按钮拖拽',
            footer: '开启后位移和扭曲共同受限；关闭后取消附加幅度限制，保留弹性形变样式。',
            child: Ios27SwitchRow(
              title: '限制拖拽幅度',
              checked: widget.limitButtonDrag,
              onChanged: widget.onLimitButtonDragChanged,
            ),
          ),
          Ios27ListSection(
            title: '玻璃材质预设',
            footer: '统一应用于标签栏、迷你播放器、搜索按钮与玻璃按钮，可在通透高光与柔雾胶囊两套预设间自由切换。',
            child: Ios27ListRows<(GlassSurfacePreset, String, String)>(
              items: const [
                (
                  GlassSurfacePreset.regular,
                  '通透高光（regular）',
                  '轻磨砂 + 聚焦亮边高光，清透锐利',
                ),
                (
                  GlassSurfacePreset.pill,
                  '柔雾胶囊（pill）',
                  'FlClash 底栏大半径雾化玻璃，柔和低反差',
                ),
              ],
              itemBuilder: (_, item, _) => Ios27ListRow(
                title: item.$2,
                subtitle: item.$3,
                disclosure: false,
                onTap: () => widget.onSurfacePresetChanged(item.$1),
                trailing: widget.surfacePreset == item.$1
                    ? GlassGlyphIcon(
                        GlassGlyphs.check,
                        color: colors.accent,
                        size: 20,
                      )
                    : null,
              ),
            ),
          ),
          Ios27ListSection(
            title: '渲染与深色表面',
            child: Ios27ListRows<Widget>(
              items: [
                Ios27SwitchRow(
                  title: '高画质折射（Ultra）',
                  subtitle: '关闭后切换为 Standard 以减轻老旧机型负载',
                  checked: widget.quality == LiquidGlassQuality.ultra,
                  onChanged: (v) => widget.onQualityChanged(
                    v ? LiquidGlassQuality.ultra : LiquidGlassQuality.standard,
                  ),
                ),
                Ios27SwitchRow(
                  title: '深色纯黑表面（Pure Black）',
                  checked: widget.pureBlack,
                  onChanged: widget.onPureBlackChanged,
                ),
              ],
              itemBuilder: (_, w, _) => w,
            ),
          ),
          Ios27ListSection(
            title: '配色',
            footer: '“跟随系统”自动适应系统深浅色。',
            child: Ios27ListRows<(int, String)>(
              items: const [(0, '跟随系统'), (1, '浅色'), (2, '深色')],
              itemBuilder: (_, item, _) => Ios27ListRow(
                title: item.$2,
                disclosure: false,
                onTap: () => widget.onThemeModeChanged(item.$1),
                trailing: widget.themeMode == item.$1
                    ? GlassGlyphIcon(
                        GlassGlyphs.check,
                        color: colors.accent,
                        size: 20,
                      )
                    : null,
              ),
            ),
          ),
          Ios27ListSection(
            title: '色彩风格',
            child: Ios27ListRows<GlassColorStyle>(
              items: GlassColorStyle.values,
              itemBuilder: (_, style, _) => Ios27ListRow(
                title: style.name,
                disclosure: false,
                onTap: () => widget.onColorStyleChanged(style),
                trailing: widget.colorStyle == style
                    ? GlassGlyphIcon(
                        GlassGlyphs.check,
                        color: colors.accent,
                        size: 20,
                      )
                    : null,
              ),
            ),
          ),
          Ios27ListSection(
            title: '强调色',
            child: Padding(
              padding: const EdgeInsets.all(14),
              child: Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final (name, color) in accents)
                    GlassButton(
                      height: 40,
                      tint: color,
                      onPressed: () => widget.onAccentColorChanged(color),
                      child: Text(
                        widget.accentColor == color ? '✓ $name' : name,
                        style: const TextStyle(fontSize: 13),
                      ),
                    ),
                ],
              ),
            ),
          ),
          Ios27ListSection(
            title: '背景图片',
            footer: '应用到支持背景采样的示例页面和液态玻璃弹窗。',
            child: Ios27ListRows<DemoWallpaper>(
              items: DemoWallpaper.values,
              itemBuilder: (_, wp, _) => Ios27ListRow(
                title: wp.label,
                disclosure: false,
                onTap: () => widget.onWallpaperChanged(wp),
                trailing: widget.wallpaper == wp
                    ? GlassGlyphIcon(
                        GlassGlyphs.check,
                        color: colors.accent,
                        size: 20,
                      )
                    : null,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

/// Mirrors `IphoneCategoryBackPreview` in `IphoneExamples.kt`.
class _CategoryListPage extends StatelessWidget {
  const _CategoryListPage({
    required this.category,
    required this.onBack,
    required this.onSelectExample,
  });

  final String category;
  final VoidCallback onBack;
  final ValueChanged<DemoExample> onSelectExample;

  @override
  Widget build(BuildContext context) {
    final entries =
        demoCatalog.where((e) => e.category == category).toList();
    return DemoSubpageScaffold(
      onBack: onBack,
      bodyBuilder: (context, scroll, topInset) => SingleChildScrollView(
        controller: scroll,
        padding: EdgeInsets.only(top: topInset + 54, bottom: 28),
        child: Ios27PageContent(
          children: [
            Ios27PageHeader(title: demoCategoryTitle(category)),
            Ios27ListSection(
              child: Ios27ListRows<DemoExample>(
                items: entries,
                itemBuilder: (_, example, _) => Ios27ListRow(
                  title: example.displayVariant,
                  onTap: () => onSelectExample(example),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
