import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

import '../catalog.dart';
import 'color_picker_dialog.dart';
import 'list_and_empty_examples.dart';
import 'menu_examples.dart';
import 'picker_and_textfield_examples.dart';
import 'sheet_examples.dart';

/// Mirrors `NativeExamplePage.kt` and all companion iOS 27 native sample pages:
/// Toolbars - Top, Toolbars - Bottom, Sheets (Modals), Activity View, Alert,
/// Action Sheet, Color Picker, Menus, Context Menu, Text Fields, Toggles,
/// Slider, Steppers, Picker, List, Empty States.
class NativeExampleDetailPage extends StatefulWidget {
  const NativeExampleDetailPage({
    super.key,
    required this.entry,
    required this.wallpaper,
    required this.onBack,
  });

  final DemoExample entry;
  final DemoWallpaper wallpaper;
  final VoidCallback onBack;

  @override
  State<NativeExampleDetailPage> createState() =>
      _NativeExampleDetailPageState();
}

class _NativeExampleDetailPageState extends State<NativeExampleDetailPage> {
  String _status = '尚未操作';
  bool _primaryToggle = true;
  bool _secondaryToggle = false;
  final List<double> _sliderDemoValues = [0.0, 0.5, 1.0, 0.0, 0.5, 1.0];
  int _stepperValue = 3;
  String _firstAlertField = 'Value';
  String _secondAlertField = 'Value';
  bool _sheetOpen = false;
  bool _activityOpen = false;
  bool _colorPickerOpen = false;
  bool _collaborate = false;
  int _selectedColorIndex = defaultColorPickerGridIndex;
  int _selectedSwatchIndex = defaultColorPickerSwatchIndex;
  Color? _editedColor;
  double _colorOpacity = 1.0;
  DateTime _pickedDate = DateTime.now();
  TimeOfDay _pickedTime = const TimeOfDay(hour: 9, minute: 41);
  String _editText = 'Hello World';

  static const _wallpaperCategories = {
    'Color Picker',
    'Picker',
    'Toolbars - Bottom',
    'Sheets (Modals)',
    'Action Sheet',
    'Activity View',
    'Alert',
  };

  @override
  void initState() {
    super.initState();
    _sheetOpen = widget.entry.category == 'Sheets (Modals)';
    _activityOpen = widget.entry.category == 'Activity View';
    _colorPickerOpen = widget.entry.category == 'Color Picker';
  }

  @override
  void didUpdateWidget(covariant NativeExampleDetailPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.entry.key != widget.entry.key) {
      _sheetOpen = widget.entry.category == 'Sheets (Modals)';
      _activityOpen = widget.entry.category == 'Activity View';
      _colorPickerOpen = widget.entry.category == 'Color Picker';
    }
  }

  DemoWallpaper get _effectiveWallpaper =>
      _wallpaperCategories.contains(widget.entry.category)
      ? widget.wallpaper
      : DemoWallpaper.none;

  @override
  Widget build(BuildContext context) {
    final category = widget.entry.category;
    final variant = widget.entry.variant;

    if (category == 'Toolbars - Top') {
      return _buildTopToolbarPage(context, variant);
    }
    if (category == 'Menus') {
      return Ios27MenusPage(
        variant: variant,
        wallpaper: widget.wallpaper,
        onBack: widget.onBack,
      );
    }
    if (category == 'Context Menu') {
      return Ios27ContextMenuPage(
        wallpaper: widget.wallpaper,
        onBack: widget.onBack,
      );
    }
    if (category == 'List') {
      return Ios27ListExamplePage(variant: variant, onBack: widget.onBack);
    }
    if (category == 'Empty States') {
      return Ios27EmptyStatePage(
        variant: variant,
        wallpaper: widget.wallpaper,
        onBack: widget.onBack,
      );
    }

    return DemoSubpageScaffold(
      onBack: widget.onBack,
      title: category == 'Sheets (Modals)' ? null : demoCategoryTitle(category),
      wallpaper: _effectiveWallpaper,
      overlay: _buildOverlay(context),
      bodyBuilder: (context, scroll, topInset) {
        final content = _buildCategoryBody(context, category, variant);
        final bottomPad = category == 'Toolbars - Bottom' ? 120.0 : 32.0;
        return SingleChildScrollView(
          controller: scroll,
          padding: EdgeInsets.only(top: topInset + 60, bottom: bottomPad),
          child: category == 'List' && variant.contains('Full Width')
              ? content
              : Ios27PageContent(children: content is List<Widget> ? content : [content]),
        );
      },
    );
  }

  Widget _buildTopToolbarPage(BuildContext context, String variant) {
    final colors = Ios27PageTheme.of(context);
    final isTitle2LineLeft = variant == 'Type=Title 2 Line Left';
    final isTitle2Line = variant == 'Type=Title 2 Line';
    final isLargeTitle = variant == 'Type=Large Title';
    final isCompactLargeTitle = variant == 'Type=Compact Large Title';
    final isDefault =
        !isTitle2LineLeft &&
        !isTitle2Line &&
        !isLargeTitle &&
        !isCompactLargeTitle;
    final hasBackButton = !isCompactLargeTitle;
    final trailingTinted = isCompactLargeTitle || isDefault;

    void triggerToolbarAction([String label = '工具栏操作（演示）']) {
      setState(() => _status = label);
    }

    Widget actionSymbol(Color color) =>
        Icon(Icons.crop_free_rounded, size: 20, color: color);

    return DemoSubpageScaffold(
      onBack: widget.onBack,
      showTopChrome: false,
      wallpaper: widget.wallpaper,
      bodyBuilder: (context, scroll, topInset) {
        return Stack(
          fit: StackFit.expand,
          children: [
            // Native `NativeExamplePage.kt` L695-697:
            // Toolbar showcase pages keep an empty Content Area; only
            // `Type=Large Title` places its 34sp Bold Title + Subtitle block
            // in the scrollable layer below the 44dp navigation row.
            SingleChildScrollView(
              controller: scroll,
              physics: const AlwaysScrollableScrollPhysics(),
              padding: EdgeInsets.only(
                top: topInset + (isLargeTitle ? 54 : 58),
                bottom: 88,
              ),
              child: isLargeTitle
                  ? Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'Title',
                            style: Ios27Tokens.largeTitle.copyWith(
                              height: 41 / 34,
                              color: colors.label,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            'Subtitle',
                            style: Ios27Tokens.subheadline.copyWith(
                              height: 20 / 15,
                              color: colors.secondaryLabel,
                            ),
                          ),
                          const SizedBox(height: 520),
                        ],
                      ),
                    )
                  : const SizedBox(height: 600),
            ),

            // Top Chrome matching `ExampleNavBar` (`IphoneExamples.kt` L150-248)
            // and the exact 5 Figma JSON specs (`12740-23997` .. `12740-24029`).
            Positioned(
              top: 0,
              left: 0,
              right: 0,
              child: GlassTopChrome(
                blurAlpha: 0.0,
                height: topInset + 54,
                surfaceColor: colors.page,
                child: Padding(
                  padding: EdgeInsets.fromLTRB(16, topInset + 4, 16, 4),
                  child: SizedBox(
                    height: 44,
                    child: GlassButtonGroup(
                      child: Stack(
                        clipBehavior: Clip.none,
                        alignment: Alignment.center,
                        children: [
                          if (hasBackButton)
                            Align(
                              alignment: Alignment.centerLeft,
                              child: Ios27BackButton(onPressed: widget.onBack),
                            ),

                          // Title / Subtitle slot per variant
                          if (isTitle2LineLeft)
                            Positioned(
                              left: 56,
                              right: 60,
                              child: Column(
                                mainAxisSize: MainAxisSize.min,
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    'Title',
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: Ios27Tokens.headline.copyWith(
                                      height: 20 / 17,
                                      color: colors.label,
                                    ),
                                  ),
                                  Text(
                                    'Subtitle',
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: Ios27Tokens.caption1.copyWith(
                                      height: 16 / 12,
                                      color: colors.secondaryLabel,
                                    ),
                                  ),
                                ],
                              ),
                            )
                          else if (isTitle2Line)
                            Padding(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 56,
                              ),
                              child: Column(
                                mainAxisSize: MainAxisSize.min,
                                crossAxisAlignment: CrossAxisAlignment.center,
                                children: [
                                  Text(
                                    'Title',
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: Ios27Tokens.headline.copyWith(
                                      height: 20 / 17,
                                      color: colors.label,
                                    ),
                                  ),
                                  Text(
                                    'Subtitle',
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: Ios27Tokens.caption1.copyWith(
                                      height: 16 / 12,
                                      color: colors.secondaryLabel,
                                    ),
                                  ),
                                ],
                              ),
                            )
                          else if (isCompactLargeTitle)
                            Positioned(
                              left: 0,
                              right: 56,
                              child: Align(
                                alignment: Alignment.centerLeft,
                                child: Text(
                                  'Title',
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: Ios27Tokens.largeTitle.copyWith(
                                    height: 41 / 34,
                                    color: colors.label,
                                  ),
                                ),
                              ),
                            )
                          else if (isDefault)
                            Padding(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 56,
                              ),
                              child: Text(
                                'Title',
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: Ios27Tokens.headline.copyWith(
                                  color: colors.label,
                                ),
                              ),
                            ),

                          // Trailing button group(s) per variant
                          if (isLargeTitle)
                            Align(
                              alignment: Alignment.centerRight,
                              child: Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  GlassButton(
                                    width: 44,
                                    height: 44,
                                    padding: EdgeInsets.zero,
                                    semanticLabel: '工具栏操作 1',
                                    onPressed: () =>
                                        triggerToolbarAction('工具栏操作（演示）'),
                                    child: actionSymbol(colors.label),
                                  ),
                                  const SizedBox(width: 10),
                                  GlassButton(
                                    width: 160,
                                    height: 44,
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 10,
                                    ),
                                    semanticLabel: '工具栏三联操作组',
                                    onPressed: () =>
                                        triggerToolbarAction('工具栏操作（演示）'),
                                    child: Row(
                                      mainAxisAlignment:
                                          MainAxisAlignment.spaceEvenly,
                                      children: [
                                        actionSymbol(colors.label),
                                        actionSymbol(colors.label),
                                        actionSymbol(colors.label),
                                      ],
                                    ),
                                  ),
                                ],
                              ),
                            )
                          else
                            Align(
                              alignment: Alignment.centerRight,
                              child: GlassButton(
                                width: 44,
                                height: 44,
                                padding: EdgeInsets.zero,
                                tint: trailingTinted ? colors.accent : null,
                                semanticLabel: '工具栏操作',
                                onPressed: () =>
                                    triggerToolbarAction('工具栏操作（演示）'),
                                child: actionSymbol(
                                  trailingTinted ? Colors.white : colors.label,
                                ),
                              ),
                            ),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            ),

            // Bottom snackbar feedback matching `NativeExamplePage.kt` L742
            if (_status.isNotEmpty && _status != '尚未操作')
              Positioned(
                left: 16,
                right: 16,
                bottom: MediaQuery.paddingOf(context).bottom + 24,
                child: Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 12,
                  ),
                  decoration: BoxDecoration(
                    color: colors.dark
                        ? const Color(0xFF2C2C2E)
                        : const Color(0xFF1C1C1E),
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: Text(
                    _status,
                    style: Ios27Tokens.subheadline.copyWith(
                      color: Colors.white,
                    ),
                  ),
                ),
              ),
          ],
        );
      },
    );
  }

  Widget? _buildOverlay(BuildContext context) {
    final category = widget.entry.category;
    final variant = widget.entry.variant;
    final colors = Ios27PageTheme.of(context);

    if (category == 'Toolbars - Bottom') {
      return Align(
        alignment: Alignment.bottomCenter,
        child: SafeArea(
          top: false,
          child: Padding(
            padding: const EdgeInsets.fromLTRB(20, 0, 20, 14),
            child: _buildBottomToolbar(colors, variant),
          ),
        ),
      );
    }

    if (category == 'Color Picker') {
      return Ios27ColorPickerDialog(
        visible: _colorPickerOpen,
        selectedGridIndex: _selectedColorIndex,
        selectedSwatchIndex: _selectedSwatchIndex,
        opacity: _colorOpacity,
        editedColor: _editedColor,
        onGridSelected: (index) => setState(() {
          _selectedColorIndex = index;
          _selectedSwatchIndex = -1;
          _editedColor = null;
        }),
        onSwatchSelected: (index) => setState(() {
          _selectedSwatchIndex = index;
          _editedColor = null;
        }),
        onEditedColorChanged: (color) => setState(() => _editedColor = color),
        onOpacityChange: (v) => setState(() => _colorOpacity = v),
        onDismiss: () => setState(() => _colorPickerOpen = false),
      );
    }

    if (category == 'Sheets (Modals)') {
      return Ios27SheetsModalExample(
        visible: _sheetOpen,
        variant: variant,
        onDismiss: () => setState(() {
          _sheetOpen = false;
          _status = '已关闭 ${widget.entry.displayVariant}';
        }),
        onAction: () => setState(() {
          _status = '模态页面操作（演示）';
        }),
      );
    }

    if (category == 'Activity View') {
      return Ios27ActivityViewExample(
        visible: _activityOpen,
        collaborate: _collaborate,
        onToggleCollaborate: () => setState(() {
          _collaborate = !_collaborate;
          _status = '已执行：Collaborate';
        }),
        onAction: (action) => setState(() {
          _status = '已执行：$action';
          if (action == 'Close') _activityOpen = false;
        }),
        onDismiss: () => setState(() {
          _activityOpen = false;
          _status = '已关闭分享面板';
        }),
      );
    }

    return null;
  }

  Widget _buildBottomToolbar(Ios27PageColors colors, String variant) {
    if (variant.contains('Search')) {
      return GlassButtonGroup(
        child: Row(
          children: [
            Expanded(
              child: GlassButton(
                height: 48,
                onPressed: () => setState(() => _status = '点击搜索工具栏'),
                child: Row(
                  children: [
                    GlassGlyphIcon(
                      GlassGlyphs.search,
                      size: 18,
                      color: colors.secondaryLabel,
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        'Search',
                        style: Ios27Tokens.body.copyWith(
                          color: colors.secondaryLabel,
                        ),
                      ),
                    ),
                    GlassGlyphIcon(
                      GlassGlyphs.clearField,
                      size: 18,
                      color: colors.secondaryLabel,
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(width: 12),
            GlassButton(
              width: 48,
              height: 48,
              padding: EdgeInsets.zero,
              onPressed: () => setState(() => _status = '点击清除搜索'),
              child: GlassGlyphIcon(
                GlassGlyphs.compose,
                size: 20,
                color: colors.label,
              ),
            ),
          ],
        ),
      );
    }

    if (variant.contains('Symbols')) {
      return GlassButtonGroup(
        child: Row(
          children: [
            GlassButton(
              width: 48,
              height: 48,
              padding: EdgeInsets.zero,
              onPressed: () => setState(() => _status = '左侧工具栏按钮一'),
              child: GlassGlyphIcon(
                GlassGlyphs.upload,
                size: 20,
                color: colors.label,
              ),
            ),
            const SizedBox(width: 12),
            GlassButton(
              width: 48,
              height: 48,
              padding: EdgeInsets.zero,
              onPressed: () => setState(() => _status = '左侧工具栏按钮二'),
              child: GlassGlyphIcon(
                GlassGlyphs.star,
                size: 20,
                color: colors.label,
              ),
            ),
            const Spacer(),
            GlassButton(
              width: 48,
              height: 48,
              padding: EdgeInsets.zero,
              onPressed: () => setState(() => _status = '右侧工具栏按钮一'),
              child: GlassGlyphIcon(
                GlassGlyphs.delete,
                size: 20,
                color: colors.label,
              ),
            ),
            const SizedBox(width: 12),
            GlassButton(
              width: 48,
              height: 48,
              padding: EdgeInsets.zero,
              tint: colors.accent,
              onPressed: () => setState(() => _status = '右侧工具栏按钮二'),
              child: const GlassGlyphIcon(
                GlassGlyphs.compose,
                size: 20,
                color: Colors.white,
              ),
            ),
          ],
        ),
      );
    }

    return GlassButtonGroup(
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          GlassButton(
            height: 48,
            onPressed: () => setState(() => _status = '点击了 Button'),
            child: const Text('Button'),
          ),
          GlassButton(
            height: 48,
            tint: colors.accent,
            onPressed: () => setState(() => _status = '点击了 Label'),
            child: const Text('Label'),
          ),
        ],
      ),
    );
  }

  dynamic _buildCategoryBody(
    BuildContext context,
    String category,
    String variant,
  ) {
    final colors = Ios27PageTheme.of(context);
    final colorScheme = Theme.of(context).colorScheme;

    switch (category) {
      case 'Toolbars - Bottom':
        return <Widget>[
          Ios27PageHeader(
            title: '底部工具栏',
            subtitle: '变体：${widget.entry.displayVariant} · 独立 48dp 玻璃按钮组',
          ),
          Ios27ListSection(
            title: '操作结果',
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                _status,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
          for (var i = 0; i < 6; i++)
            Ios27ListSection(
              child: Ios27ListRow(
                title: '透视内容卡片 ${i + 1}',
                subtitle: '滚动内容经过底部玻璃工具栏观察折射',
                disclosure: false,
              ),
            ),
        ];

      case 'Sheets (Modals)':
        return <Widget>[
          if (!_sheetOpen) ...[
            Ios27PageHeader(
              title: demoCategoryTitle(category),
              subtitle: '变体：${widget.entry.displayVariant}',
            ),
            Ios27ListSection(
              child: Ios27ListRow(
                title: '状态',
                detail: _status,
                disclosure: false,
              ),
            ),
            GlassButton(
              tint: colorScheme.primary,
              onPressed: () => setState(() => _sheetOpen = true),
              child: const Text('打开模态页面'),
            ),
          ],
          _buildRefractionBackdropCards(),
        ];

      case 'Activity View':
        return <Widget>[
          if (!_activityOpen) ...[
            Ios27ListSection(
              child: Ios27ListRow(
                title: '内容',
                subtitle: _status.isEmpty ? '打开分享面板' : _status,
                disclosure: false,
              ),
            ),
            GlassButton(
              tint: colorScheme.primary,
              onPressed: () => setState(() => _activityOpen = true),
              child: const Text('打开分享面板'),
            ),
          ],
          _buildRefractionBackdropCards(),
        ];

      case 'Alert':
        final stacked = variant == 'Type=Stacked';
        return <Widget>[
          Ios27PageHeader(
            title: '提示弹窗',
            subtitle: '变体：${widget.entry.displayVariant}',
          ),
          DemoRefractionPreviewCard(
            child: GlassButton(
              tint: colorScheme.primary,
              onPressed: () => _openIos27Alert(context, stacked: stacked),
              child: Text(stacked ? '打开堆叠提示弹窗' : '打开并排提示弹窗'),
            ),
          ),
          Ios27ListSection(
            title: '操作结果',
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                _status,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
          _buildRefractionBackdropCards(),
        ];

      case 'Action Sheet':
        return <Widget>[
          const Ios27PageHeader(
            title: '操作面板',
            subtitle: '玻璃操作面板与破坏性确认动作',
          ),
          DemoRefractionPreviewCard(
            child: GlassButton(
              tint: colorScheme.primary,
              onPressed: () => _openActionSheet(context),
              child: const Text('打开操作面板'),
            ),
          ),
          Ios27ListSection(
            title: '操作结果',
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                _status,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
          _buildRefractionBackdropCards(),
        ];

      case 'Color Picker':
        // Matches `NativeExamplePage.kt` L635-645: keeps the real page content
        // behind the sibling refractive glass Color Picker sheet.
        final picked = resolvePickerColor(
          dark: colors.dark,
          gridIndex: _selectedColorIndex,
          swatchIndex: _selectedSwatchIndex,
          editedColor: _editedColor,
        ).withValues(alpha: _colorOpacity);
        return <Widget>[
          Ios27ListSection(
            child: Ios27ListRow(
              title: '颜色',
              detail: '${(_colorOpacity * 100).round()}%',
              disclosure: false,
              trailing: Container(
                width: 32,
                height: 32,
                decoration: BoxDecoration(
                  color: picked,
                  shape: BoxShape.circle,
                ),
              ),
            ),
          ),
          GlassButton(
            tint: colorScheme.primary,
            onPressed: () => setState(() => _colorPickerOpen = true),
            child: const Text('打开颜色选择器'),
          ),
          _buildRefractionBackdropCards(),
        ];

      case 'Menus':
        final isEdit = variant.contains('Edit');
        return <Widget>[
          Ios27PageHeader(
            title: '菜单',
            subtitle: '变体：${widget.entry.displayVariant}',
          ),
          if (isEdit)
            Ios27ListSection(
              title: '编辑对象',
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Text(
                  _editText,
                  style: Ios27Tokens.title2.copyWith(color: colors.label),
                ),
              ),
            ),
          DemoRefractionPreviewCard(
            child: GlassMorphMenu(
              actions: isEdit
                  ? [
                      GlassMenuAction(
                        '拷贝',
                        glyph: GlassGlyphs.copy,
                        onPressed: () =>
                            setState(() => _status = '已拷贝：$_editText'),
                      ),
                      GlassMenuAction(
                        '剪切',
                        glyph: GlassGlyphs.cut,
                        onPressed: () => setState(() {
                          _status = '已剪切：$_editText';
                          _editText = '';
                        }),
                      ),
                      GlassMenuAction(
                        '粘贴',
                        glyph: GlassGlyphs.paste,
                        onPressed: () => setState(() {
                          _editText = 'Hello World';
                          _status = '已粘贴：Hello World';
                        }),
                      ),
                      GlassMenuAction(
                        '全选',
                        glyph: GlassGlyphs.selectAll,
                        onPressed: () => setState(() => _status = '已全选文本'),
                      ),
                    ]
                  : [
                      GlassMenuAction(
                        '新建项目',
                        glyph: GlassGlyphs.add,
                        onPressed: () => setState(() => _status = '新建项目'),
                      ),
                      GlassMenuAction(
                        '编辑名称',
                        glyph: GlassGlyphs.edit,
                        onPressed: () => setState(() => _status = '编辑名称'),
                      ),
                      GlassMenuAction(
                        '分享',
                        glyph: GlassGlyphs.upload,
                        onPressed: () => setState(() => _status = '分享'),
                      ),
                      GlassMenuAction(
                        '删除',
                        glyph: GlassGlyphs.delete,
                        destructive: true,
                        section: const GlassMenuSection(),
                        onPressed: () => setState(() => _status = '删除'),
                      ),
                    ],
              builder: (context, open) => GlassButton(
                tint: colorScheme.primary,
                onPressed: open,
                child: Text(isEdit ? '打开编辑菜单' : '打开标准菜单'),
              ),
            ),
          ),
          Ios27ListSection(
            title: '操作结果',
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                _status,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
        ];

      case 'Context Menu':
        return <Widget>[
          const Ios27PageHeader(
            title: '上下文菜单',
            subtitle: '点击或按压预览卡片展开原地变形上下文玻璃菜单',
          ),
          DemoRefractionPreviewCard(
            child: GlassMorphMenu(
              actions: [
                GlassMenuAction(
                  '置顶卡片',
                  glyph: GlassGlyphs.pin,
                  onPressed: () => setState(() => _status = '已置顶卡片'),
                ),
                GlassMenuAction(
                  '复制内容',
                  glyph: GlassGlyphs.copy,
                  onPressed: () => setState(() => _status = '已复制卡片内容'),
                ),
                GlassMenuAction(
                  '更多操作',
                  glyph: GlassGlyphs.more,
                  subActions: [
                    GlassMenuAction(
                      '导出为图片',
                      glyph: GlassGlyphs.photos,
                      onPressed: () => setState(() => _status = '导出为图片'),
                    ),
                    GlassMenuAction(
                      '打开外链',
                      glyph: GlassGlyphs.openExternal,
                      onPressed: () => setState(() => _status = '打开外链'),
                    ),
                  ],
                ),
                GlassMenuAction(
                  '删除卡片',
                  glyph: GlassGlyphs.delete,
                  destructive: true,
                  section: const GlassMenuSection(),
                  onPressed: () => setState(() => _status = '已删除卡片'),
                ),
              ],
              builder: (context, open) => GestureDetector(
                onTap: open,
                onLongPress: open,
                child: GlassPane(
                  cornerRadius: 22,
                  child: Padding(
                    padding: const EdgeInsets.all(20),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Ios27IconTile(
                              color: colors.accent,
                              tall: true,
                              child: const GlassGlyphIcon(
                                GlassGlyphs.liquidGlass,
                                color: Colors.white,
                                size: 24,
                              ),
                            ),
                            const SizedBox(width: 14),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    '上下文预览目标',
                                    style: Ios27Tokens.headline.copyWith(
                                      color: colors.label,
                                    ),
                                  ),
                                  Text(
                                    '点击或长按唤起玻璃菜单',
                                    style: Ios27Tokens.footnote.copyWith(
                                      color: colors.secondaryLabel,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
          ),
          Ios27ListSection(
            title: '操作结果',
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                _status,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
        ];

      case 'Text Fields':
        return <Widget>[
          Ios27TextFieldsExample(
            onStatusChanged: (next) => setState(() => _status = next),
          ),
          if (_status != '尚未操作')
            Padding(
              padding: const EdgeInsets.only(top: 4),
              child: Text(
                _status,
                style: Ios27Tokens.footnote.copyWith(
                  color: colors.secondaryLabel,
                ),
              ),
            ),
        ];

      case 'Toggles (Switches)':
        return <Widget>[
          const Ios27PageHeader(
            title: '开关',
            subtitle: '默认横向拉长形态（64×28 对齐原生 LiquidToggle），可选紧凑形态',
          ),
          Ios27ListSection(
            title: '横向拉长形态（默认 · 对齐原生）',
            child: Ios27ListRows<Widget>(
              items: [
                Ios27SwitchRow(
                  title: '示例开关一',
                  subtitle: _primaryToggle ? '已开启' : '已关闭',
                  checked: _primaryToggle,
                  onChanged: (v) => setState(() {
                    _primaryToggle = v;
                    _status = '示例开关一：${v ? "开启" : "关闭"}';
                  }),
                ),
                Ios27SwitchRow(
                  title: '示例开关二',
                  subtitle: _secondaryToggle ? '已开启' : '已关闭',
                  checked: _secondaryToggle,
                  onChanged: (v) => setState(() {
                    _secondaryToggle = v;
                    _status = '示例开关二：${v ? "开启" : "关闭"}';
                  }),
                ),
              ],
              itemBuilder: (_, w, _) => w,
            ),
          ),
          Ios27ListSection(
            title: '紧凑形态（GlassSwitchStyle.compact）',
            child: Ios27ListRows<Widget>(
              items: [
                Ios27SwitchRow(
                  title: '紧凑开关一',
                  checked: _primaryToggle,
                  style: GlassSwitchStyle.compact,
                  onChanged: (v) => setState(() {
                    _primaryToggle = v;
                    _status = '紧凑开关一：${v ? "开启" : "关闭"}';
                  }),
                ),
                Ios27SwitchRow(
                  title: '紧凑开关二',
                  checked: _secondaryToggle,
                  style: GlassSwitchStyle.compact,
                  onChanged: (v) => setState(() {
                    _secondaryToggle = v;
                    _status = '紧凑开关二：${v ? "开启" : "关闭"}';
                  }),
                ),
              ],
              itemBuilder: (_, w, _) => w,
            ),
          ),
          Ios27ListSection(
            title: '操作结果',
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                _status,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
        ];

      case 'Slider':
        // Matches `NativeExamplePage.kt` L492-505 & `12740-35186.json` 1-to-1:
        // Group 1: 3 compact 52dp rows (0%, 50%, 100%) with 32x50 min/max
        //          symbol zones + 5 reference tick dots below each track.
        // Group 2: 3 compact 52dp full-width rows (0%, 50%, 100%) with no icons
        //          and no ticks.
        return <Widget>[
          for (var group = 0; group < 2; group++)
            Ios27ListSection(
              child: Ios27ListRows<int>(
                items: const [0, 1, 2],
                itemBuilder: (_, index, _) {
                  final idx = group * 3 + index;
                  final sliderLabel = '滑块 ${idx + 1}';
                  return Ios27SliderRow(
                    title: sliderLabel,
                    showLabel: false,
                    value: _sliderDemoValues[idx],
                    ticks: group == 0,
                    leading: group == 0
                        ? SizedBox(
                            width: 32,
                            height: 50,
                            child: Center(
                              child: Icon(
                                Icons.brightness_low_rounded,
                                size: 20,
                                color: colors.secondaryLabel,
                              ),
                            ),
                          )
                        : null,
                    trailing: group == 0
                        ? SizedBox(
                            width: 32,
                            height: 50,
                            child: Center(
                              child: Icon(
                                Icons.brightness_high_rounded,
                                size: 24,
                                color: colors.secondaryLabel,
                              ),
                            ),
                          )
                        : null,
                    onChanged: (v) =>
                        setState(() => _sliderDemoValues[idx] = v),
                    onChangeEnd: (v) => setState(
                      () => _status = '$sliderLabel 已设为 ${(v * 100).round()}%',
                    ),
                  );
                },
              ),
            ),
          if (_status != '尚未操作')
            Padding(
              padding: const EdgeInsets.only(top: 4),
              child: Text(
                _status,
                style: Ios27Tokens.footnote.copyWith(
                  color: colors.secondaryLabel,
                ),
              ),
            ),
        ];

      case 'Steppers':
        return <Widget>[
          const Ios27PageHeader(
            title: '步进器',
            subtitle: '92×32 胶囊步进器 · 匹配原生 Ios27StepperExample',
          ),
          Ios27ListSection(
            child: Ios27ListRow(
              title: 'Stepper',
              detail: '$_stepperValue',
              disclosure: false,
              trailing: Ios27Stepper(
                value: _stepperValue,
                onChanged: (v) => setState(() {
                  _stepperValue = v;
                  _status = '当前步进值：$v';
                }),
              ),
            ),
          ),
          Ios27ListSection(
            title: '操作结果',
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                _status,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
        ];

      case 'Picker':
        final compact = variant == 'Type=Compact';
        return <Widget>[
          Ios27PickerExample(
            compact: compact,
            date: _pickedDate,
            time: _pickedTime,
            onDateChanged: (d) => setState(() {
              _pickedDate = d;
              _status = '已选择日期：${d.year}-${d.month}-${d.day}';
            }),
            onTimeChanged: (t) => setState(() {
              _pickedTime = t;
              _status =
                  '已选择时间：${t.hour.toString().padLeft(2, '0')}:${t.minute.toString().padLeft(2, '0')}';
            }),
          ),
          if (_status != '尚未操作')
            Padding(
              padding: const EdgeInsets.only(top: 4),
              child: Text(
                _status,
                style: Ios27Tokens.footnote.copyWith(
                  color: colors.secondaryLabel,
                ),
              ),
            ),
        ];

      default:
        return <Widget>[
          Ios27PageHeader(
            title: demoCategoryTitle(category),
            subtitle: widget.entry.displayVariant,
          ),
        ];
    }
  }

  Widget _buildRefractionBackdropCards() {
    const gradients = [
      (Color(0xFF007AFF), Color(0xFF5856D6), '折射参考色带 · 蓝紫'),
      (Color(0xFFFF3B30), Color(0xFFFF9500), '折射参考色带 · 暖橙'),
      (Color(0xFF34C759), Color(0xFF00C7BE), '折射参考色带 · 翠绿'),
      (Color(0xFFAF52DE), Color(0xFFFF2D55), '折射参考色带 · 玫紫'),
    ];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (final (a, b, label) in gradients)
          Padding(
            padding: const EdgeInsets.only(bottom: 10),
            child: Container(
              height: 78,
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(22),
                gradient: LinearGradient(colors: [a, b]),
              ),
              padding: const EdgeInsets.symmetric(horizontal: 18),
              alignment: Alignment.centerLeft,
              child: Text(
                label,
                style: Ios27Tokens.headline.copyWith(color: Colors.white),
              ),
            ),
          ),
      ],
    );
  }

  Future<void> _openIos27Alert(
    BuildContext context, {
    required bool stacked,
  }) async {
    final result = await showGlassDialog<String>(
      context: context,
      builder: (ctx) => GlassDialog(
        title: 'A Short Title Is Best',
        hasFields: true,
        destructive: stacked,
        actions: stacked
            ? [
                GlassDialogAction(
                  'Cancel',
                  onPressed: () => Navigator.of(ctx).pop('Cancel'),
                ),
                GlassDialogAction(
                  'Default',
                  onPressed: () => Navigator.of(ctx).pop('Default'),
                ),
                GlassDialogAction(
                  'Destructive',
                  onPressed: () => Navigator.of(ctx).pop('Destructive'),
                ),
              ]
            : [
                GlassDialogAction(
                  'Cancel',
                  onPressed: () => Navigator.of(ctx).pop('Cancel'),
                ),
                GlassDialogAction(
                  'Default',
                  onPressed: () => Navigator.of(ctx).pop('Default'),
                ),
              ],
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const Text('A message should be a short, complete sentence.'),
            const SizedBox(height: 12),
            GlassDialogTextField(
              initialValue: _firstAlertField,
              placeholder: '第一个输入框',
              onChanged: (v) => _firstAlertField = v,
            ),
            const SizedBox(height: 8),
            GlassDialogTextField(
              initialValue: _secondAlertField,
              placeholder: '第二个输入框',
              onChanged: (v) => _secondAlertField = v,
            ),
          ],
        ),
      ),
    );
    if (!mounted) return;
    setState(
      () => _status =
          '弹窗返回：${result ?? "取消"} ($_firstAlertField / $_secondAlertField)',
    );
  }

  Future<void> _openActionSheet(BuildContext context) async {
    final result = await showGlassDialog<String>(
      context: context,
      builder: (ctx) => GlassDialog(
        title: 'A Short Title Is Best',
        destructive: true,
        actions: [
          for (final label in const ['Action 2', 'Action 3', 'Destructive'])
            GlassDialogAction(
              label,
              onPressed: () => Navigator.of(ctx).pop(label),
            ),
        ],
        child: const Text('A message should be a short, complete sentence.'),
      ),
    );
    if (!mounted) return;
    setState(() => _status = '操作面板返回：${result ?? "取消"}');
  }
}
