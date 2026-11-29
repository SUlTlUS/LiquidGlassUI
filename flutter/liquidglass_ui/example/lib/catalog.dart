import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

/// Mirrors `IphoneExample` in `sample/.../IphoneExamples.kt`.
class DemoExample {
  const DemoExample({
    required this.key,
    required this.category,
    required this.variant,
    this.isSourceMechanism = false,
  });

  final String key;
  final String category;
  final String variant;
  final bool isSourceMechanism;

  String get displayVariant =>
      variant.contains('=') ? variant.substring(variant.indexOf('=') + 1) : variant;
}

/// Exact Chinese category titles matching `categoryTitle()` in `IphoneExamples.kt`.
const Map<String, String> demoCategoryTitles = {
  '通用演示': '通用演示',
  'Toolbars - Top': '顶部工具栏',
  'Toolbars - Bottom': '底部工具栏',
  'Tab Bar': '标签栏',
  'Listening Mode': '听音模式',
  'Sheets (Modals)': '模态页面',
  'Activity View': '分享面板',
  'Alert': '提示弹窗',
  'Action Sheet': '操作面板',
  'Color Picker': '颜色选择',
  'Menus': '菜单',
  'Context Menu': '上下文菜单',
  'Text Fields': '文本框',
  'Toggles (Switches)': '开关',
  'Slider': '滑块',
  'Steppers': '步进器',
  'Picker': '日期与时间',
  'List': '列表',
  'Empty States': '空状态',
};

String demoCategoryTitle(String category) =>
    demoCategoryTitles[category] ?? category;

/// Exact 5 visible category groups in `IphoneRootBackPreview`.
const List<List<String>> demoCategoryGroupOrder = [
  ['通用演示'],
  [
    'Toolbars - Top',
    'Toolbars - Bottom',
    'Tab Bar',
    'Listening Mode',
    'Sheets (Modals)',
    'Activity View',
  ],
  ['Alert', 'Action Sheet', 'Color Picker'],
  ['Menus', 'Context Menu'],
  [
    'Text Fields',
    'Toggles (Switches)',
    'Slider',
    'Steppers',
    'Picker',
    'List',
    'Empty States',
  ],
];

/// Complete catalog mirroring `catalog.json` + `Ios27MechanismExamples` + `Tab Bar` + `Listening Mode`.
const List<DemoExample> demoCatalog = [
  // 通用演示 (Ios27MechanismExample)
  DemoExample(
    key: 'ios27-popup',
    category: '通用演示',
    variant: 'Popup',
    isSourceMechanism: true,
  ),
  DemoExample(
    key: 'ios27-theme',
    category: '通用演示',
    variant: '主题与图标',
    isSourceMechanism: true,
  ),

  // Toolbars - Top (5)
  DemoExample(
    key: 'toolbar-top-title2-left',
    category: 'Toolbars - Top',
    variant: 'Type=Title 2 Line Left',
  ),
  DemoExample(
    key: 'toolbar-top-title2',
    category: 'Toolbars - Top',
    variant: 'Type=Title 2 Line',
  ),
  DemoExample(
    key: 'toolbar-top-large',
    category: 'Toolbars - Top',
    variant: 'Type=Large Title',
  ),
  DemoExample(
    key: 'toolbar-top-compact-large',
    category: 'Toolbars - Top',
    variant: 'Type=Compact Large Title',
  ),
  DemoExample(
    key: 'toolbar-top-default',
    category: 'Toolbars - Top',
    variant: 'Type=Default',
  ),

  // Toolbars - Bottom (3)
  DemoExample(
    key: 'toolbar-bottom-search',
    category: 'Toolbars - Bottom',
    variant: 'Type=Search',
  ),
  DemoExample(
    key: 'toolbar-bottom-symbols',
    category: 'Toolbars - Bottom',
    variant: 'Type=Symbols',
  ),
  DemoExample(
    key: 'toolbar-bottom-text',
    category: 'Toolbars - Bottom',
    variant: 'Type=Text',
  ),

  // Tab Bar (1, direct open)
  DemoExample(
    key: 'melox-tabbar',
    category: 'Tab Bar',
    variant: '标签栏',
    isSourceMechanism: true,
  ),

  // Listening Mode (1, direct open)
  DemoExample(
    key: 'listening-mode',
    category: 'Listening Mode',
    variant: '四档听音模式',
    isSourceMechanism: true,
  ),

  // Sheets (Modals) (3)
  DemoExample(
    key: 'sheets-fullscreen',
    category: 'Sheets (Modals)',
    variant: 'Type=Fullscreen',
  ),
  DemoExample(
    key: 'sheets-fullscreen-stack',
    category: 'Sheets (Modals)',
    variant: 'Type=Fullscreen Stack',
  ),
  DemoExample(
    key: 'sheets-inspector',
    category: 'Sheets (Modals)',
    variant: 'Type=Inspector',
  ),

  // Activity View (1)
  DemoExample(
    key: 'activity-view-default',
    category: 'Activity View',
    variant: 'Default',
  ),

  // Alert (2)
  DemoExample(
    key: 'alert-side-by-side',
    category: 'Alert',
    variant: 'Type=Side-by-side',
  ),
  DemoExample(
    key: 'alert-stacked',
    category: 'Alert',
    variant: 'Type=Stacked',
  ),

  // Action Sheet (1)
  DemoExample(
    key: 'action-sheet-default',
    category: 'Action Sheet',
    variant: 'Default',
  ),

  // Color Picker (1)
  DemoExample(
    key: 'color-picker-default',
    category: 'Color Picker',
    variant: 'Default',
  ),

  // Menus (3)
  DemoExample(
    key: 'menus-edit-medium',
    category: 'Menus',
    variant: 'Type=Edit Medium',
  ),
  DemoExample(
    key: 'menus-default',
    category: 'Menus',
    variant: 'Type=Menu',
  ),
  DemoExample(
    key: 'ios27-menu',
    category: 'Menus',
    variant: '多级菜单',
    isSourceMechanism: true,
  ),

  // Context Menu (1)
  DemoExample(
    key: 'context-menu-default',
    category: 'Context Menu',
    variant: 'Default',
  ),

  // Text Fields (1)
  DemoExample(
    key: 'text-fields-default',
    category: 'Text Fields',
    variant: 'Default',
  ),

  // Toggles (1)
  DemoExample(
    key: 'toggles-default',
    category: 'Toggles (Switches)',
    variant: 'Default',
  ),

  // Slider (1)
  DemoExample(
    key: 'slider-default',
    category: 'Slider',
    variant: 'Default',
  ),

  // Steppers (1)
  DemoExample(
    key: 'steppers-default',
    category: 'Steppers',
    variant: 'Default',
  ),

  // Picker (2)
  DemoExample(
    key: 'picker-inline',
    category: 'Picker',
    variant: 'Type=Inline',
  ),
  DemoExample(
    key: 'picker-compact',
    category: 'Picker',
    variant: 'Type=Compact',
  ),

  // List (3)
  DemoExample(
    key: 'list-inset',
    category: 'List',
    variant: 'Type=Inset',
  ),
  DemoExample(
    key: 'list-full-width',
    category: 'List',
    variant: 'Type=Full Width',
  ),
  DemoExample(
    key: 'list-full-width-headers',
    category: 'List',
    variant: 'Type=Full Width + Section Headers',
  ),

  // Empty States (3)
  DemoExample(
    key: 'empty-title-subtitle',
    category: 'Empty States',
    variant: 'Config=Title and Subtitle',
  ),
  DemoExample(
    key: 'empty-symbol-circle',
    category: 'Empty States',
    variant: 'Config=Symbol in Circle',
  ),
  DemoExample(
    key: 'empty-large-symbol',
    category: 'Empty States',
    variant: 'Config=Large Symbol',
  ),
];

/// Preset wallpaper patterns selectable in Settings (mirrors sample PopupBackground).
enum DemoWallpaper {
  none('未选择'),
  aurora('极光渐变'),
  stripes('几何色带');

  const DemoWallpaper(this.label);
  final String label;
}

class DemoWallpaperLayer extends StatelessWidget {
  const DemoWallpaperLayer({
    super.key,
    required this.wallpaper,
    required this.dark,
  });

  final DemoWallpaper wallpaper;
  final bool dark;

  @override
  Widget build(BuildContext context) {
    if (wallpaper == DemoWallpaper.none) {
      return ColoredBox(color: Ios27PageTheme.of(context).page);
    }
    if (wallpaper == DemoWallpaper.aurora) {
      return DecoratedBox(
        decoration: BoxDecoration(
          gradient: LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: dark
                ? const [
                    Color(0xFF0B1F3A),
                    Color(0xFF28114A),
                    Color(0xFF0A2E2B),
                    Color(0xFF1A1025),
                  ]
                : const [
                    Color(0xFFCDE5FF),
                    Color(0xFFE7D3FF),
                    Color(0xFFCFF6EB),
                    Color(0xFFFFE1C6),
                  ],
          ),
        ),
      );
    }
    return CustomPaint(
      painter: _WallpaperStripesPainter(dark: dark),
      child: const SizedBox.expand(),
    );
  }
}

class _WallpaperStripesPainter extends CustomPainter {
  const _WallpaperStripesPainter({required this.dark});
  final bool dark;

  @override
  void paint(Canvas canvas, Size size) {
    final palette = dark
        ? const [
            Color(0xFF101929),
            Color(0xFF1F3B73),
            Color(0xFF4A256B),
            Color(0xFF184C46),
            Color(0xFF5A2B1C),
            Color(0xFF17233B),
          ]
        : const [
            Color(0xFFF2F6FF),
            Color(0xFFBBD7FF),
            Color(0xFFDEC3FF),
            Color(0xFFB3EDD9),
            Color(0xFFFFD1A8),
            Color(0xFFE9F0FF),
          ];
    final band = size.width / palette.length;
    for (var i = 0; i < palette.length; i++) {
      canvas.drawRect(
        Rect.fromLTWH(i * band, 0, band + 1, size.height),
        Paint()..color = palette[i],
      );
    }
  }

  @override
  bool shouldRepaint(_WallpaperStripesPainter oldDelegate) =>
      oldDelegate.dark != dark;
}

/// Shared secondary page scaffold with single-capture [GlassScene],
/// scroll-driven [GlassTopChrome], and floating top-left [Ios27BackButton].
class DemoSubpageScaffold extends StatefulWidget {
  const DemoSubpageScaffold({
    super.key,
    required this.onBack,
    required this.bodyBuilder,
    this.title,
    this.trailing,
    this.overlay,
    this.wallpaper = DemoWallpaper.none,
    this.showTopChrome = true,
  });

  final VoidCallback onBack;
  final Widget Function(
    BuildContext context,
    ScrollController scrollController,
    double topInset,
  )
  bodyBuilder;
  final String? title;
  final Widget? trailing;
  final Widget? overlay;
  final DemoWallpaper wallpaper;
  final bool showTopChrome;

  @override
  State<DemoSubpageScaffold> createState() => _DemoSubpageScaffoldState();
}

class _DemoSubpageScaffoldState extends State<DemoSubpageScaffold> {
  final _scroll = ScrollController();
  double _blurAlpha = 0.0;

  @override
  void initState() {
    super.initState();
    _scroll.addListener(_onScroll);
  }

  void _onScroll() {
    final next = (_scroll.offset / 30.0).clamp(0.0, 1.0);
    if ((next - _blurAlpha).abs() > 0.02) {
      setState(() => _blurAlpha = next);
    }
  }

  @override
  void dispose() {
    _scroll
      ..removeListener(_onScroll)
      ..dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final topInset = MediaQuery.paddingOf(context).top;

    return Scaffold(
      backgroundColor: colors.page,
      body: GlassScene(
        background: DemoWallpaperLayer(
          wallpaper: widget.wallpaper,
          dark: colors.dark,
        ),
        child: Stack(
          fit: StackFit.expand,
          children: [
            widget.bodyBuilder(context, _scroll, topInset),
            if (widget.showTopChrome)
              Positioned(
                top: 0,
                left: 0,
                right: 0,
                child: GlassTopChrome(
                  blurAlpha: _blurAlpha,
                  height: topInset + 56,
                  surfaceColor: colors.page,
                  child: Padding(
                    padding: EdgeInsets.fromLTRB(16, topInset + 4, 16, 4),
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        Align(
                          alignment: Alignment.centerLeft,
                          child: Ios27BackButton(onPressed: widget.onBack),
                        ),
                        if (widget.title != null)
                          Padding(
                            padding: const EdgeInsets.symmetric(horizontal: 56),
                            child: Text(
                              widget.title!,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: Ios27Tokens.headline.copyWith(
                                color: colors.label,
                              ),
                            ),
                          ),
                        if (widget.trailing != null)
                          Align(
                            alignment: Alignment.centerRight,
                            child: widget.trailing!,
                          ),
                      ],
                    ),
                  ),
                ),
              ),
            ?widget.overlay,
          ],
        ),
      ),
    );
  }
}

/// Non-glass striped preview card matching `Ios27ExamplePreview` in `Ios27NativeExamples.kt`.
class DemoRefractionPreviewCard extends StatelessWidget {
  const DemoRefractionPreviewCard({super.key, required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return ClipRRect(
      borderRadius: BorderRadius.circular(Ios27Tokens.groupRadius),
      child: Stack(
        children: [
          Positioned.fill(
            child: CustomPaint(
              painter: _PreviewBandPainter(
                group: colors.group,
                accentTint: colors.accent.withValues(alpha: 0.12),
                page: colors.page,
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 16),
            child: child,
          ),
        ],
      ),
    );
  }
}

class _PreviewBandPainter extends CustomPainter {
  const _PreviewBandPainter({
    required this.group,
    required this.accentTint,
    required this.page,
  });

  final Color group;
  final Color accentTint;
  final Color page;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawRect(Offset.zero & size, Paint()..color = page);
    final band = size.width / 6;
    for (var i = 1; i <= 4; i++) {
      canvas.drawRect(
        Rect.fromLTWH(i * band, 0, band / 2, size.height),
        Paint()..color = i.isEven ? group : accentTint,
      );
    }
  }

  @override
  bool shouldRepaint(_PreviewBandPainter oldDelegate) =>
      oldDelegate.group != group ||
      oldDelegate.accentTint != accentTint ||
      oldDelegate.page != page;
}
