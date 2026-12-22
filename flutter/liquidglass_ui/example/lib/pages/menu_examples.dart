import 'dart:ui' show lerpDouble;

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';
import 'package:liquidglass_ui/primitives.dart';

import '../catalog.dart';

const Color _iosDestructiveRed = Color(0xFFFF383C);

List<BoxShadow> _menuShadows(ColorScheme colorScheme) {
  final strength = colorScheme.brightness == Brightness.dark ? 1.5 : 1.0;
  return [
    BoxShadow(
      color: colorScheme.shadow.withValues(alpha: 0.118 * strength),
      blurRadius: 29,
      offset: const Offset(0, 8),
    ),
  ];
}

/// Mirrors `NativeExamplePage.kt` L244-281 + `Ios27MenuExamples.kt` L164-638:
/// - Full-page editable text page (`Ios27MenuEditablePage`) with `Title 2 Line Left`
///   top chrome (`12740-23997.json`).
/// - Custom iOS 27 refractive glass text-selection menu:
///   - `Type=Edit Medium`: `238×44` horizontal glass pill (`剪切 | 复制 | 粘贴 | 全选 | ›`)
///     whose trailing `36×36` circle smoothly morphs the single glass surface into
///     the `250×338` expanded regular menu (`Ios27QweaLiquidSelectionMenu`).
///   - `Type=Menu`: `250×338` expanded glass menu with 3-button `QuickActions`
///     (`剪切` / `复制` / `粘贴`), separators, `粘贴并匹配样式`, `添加链接`,
///     `替换… ›`, `写作工具`, and `自动填充 ›`.
/// - Selecting text inside the full-page editor also invokes the same iOS 27
///   glass selection menu via `TextField.contextMenuBuilder`.
class Ios27MenusPage extends StatefulWidget {
  const Ios27MenusPage({
    super.key,
    required this.variant,
    required this.wallpaper,
    required this.onBack,
  });

  final String variant;
  final DemoWallpaper wallpaper;
  final VoidCallback onBack;

  @override
  State<Ios27MenusPage> createState() => _Ios27MenusPageState();
}

class _Ios27MenusPageState extends State<Ios27MenusPage> {
  late final TextEditingController _textController = TextEditingController(
    text: 'Hello World\n长按或选择文本可弹出液态玻璃编辑菜单，点击右侧按钮也可重新展开。',
  );
  bool _menuVisible = true;
  bool _expanded = false;
  String _clipboard = 'Hello World';
  String _status = '';

  @override
  void initState() {
    super.initState();
    _expanded = widget.variant != 'Type=Edit Medium';
  }

  @override
  void didUpdateWidget(covariant Ios27MenusPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.variant != widget.variant) {
      _menuVisible = true;
      _expanded = widget.variant != 'Type=Edit Medium';
    }
  }

  @override
  void dispose() {
    _textController.dispose();
    super.dispose();
  }

  void _runAction(String action) {
    final text = _textController.text;
    final sel = _textController.selection;
    final hasSelection = sel.isValid && !sel.isCollapsed;
    final selectedText = hasSelection
        ? text.substring(sel.start, sel.end)
        : text;

    switch (action) {
      case '剪切':
        if (selectedText.isNotEmpty) {
          _clipboard = selectedText;
          Clipboard.setData(ClipboardData(text: selectedText));
          if (hasSelection) {
            final next = text.replaceRange(sel.start, sel.end, '');
            _textController.value = TextEditingValue(
              text: next,
              selection: TextSelection.collapsed(offset: sel.start),
            );
          } else {
            _textController.clear();
          }
        }
        setState(() {
          _menuVisible = false;
          _status = '已剪切文本';
        });
      case '复制':
        if (selectedText.isNotEmpty) {
          _clipboard = selectedText;
          Clipboard.setData(ClipboardData(text: selectedText));
        }
        setState(() {
          _menuVisible = false;
          _status = '已复制文本';
        });
      case '粘贴':
      case '粘贴并匹配样式':
        final insert = _clipboard.isNotEmpty ? _clipboard : 'Hello World';
        final offset = sel.isValid ? sel.start : text.length;
        final end = sel.isValid ? sel.end : text.length;
        final next = text.replaceRange(offset, end, insert);
        _textController.value = TextEditingValue(
          text: next,
          selection: TextSelection.collapsed(offset: offset + insert.length),
        );
        setState(() {
          _menuVisible = false;
          _status = '已执行：$action';
        });
      case '全选':
        _textController.selection = TextSelection(
          baseOffset: 0,
          extentOffset: _textController.text.length,
        );
        setState(() => _status = '已全选文本');
      default:
        setState(() {
          _menuVisible = false;
          _status = '已执行：$action';
        });
    }
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final pageSurface = colors.dark ? Colors.black : colors.group;
    final topInset = MediaQuery.paddingOf(context).top;

    return Scaffold(
      backgroundColor: pageSurface,
      body: GlassScene(
        background: DemoWallpaperLayer(
          wallpaper: widget.wallpaper,
          dark: colors.dark,
        ),
        child: Stack(
          fit: StackFit.expand,
          children: [
            // 1. Full-page editable text (`Ios27MenuEditablePage`)
            Positioned.fill(
              child: Padding(
                padding: EdgeInsets.fromLTRB(16, topInset + 74, 16, 24),
                child: TextField(
                  controller: _textController,
                  maxLines: null,
                  expands: true,
                  textAlignVertical: TextAlignVertical.top,
                  style: Ios27Tokens.body.copyWith(color: colors.label),
                  cursorColor: colors.accent,
                  decoration: InputDecoration(
                    border: InputBorder.none,
                    hintText: 'Hello World',
                    hintStyle: Ios27Tokens.body.copyWith(
                      color: colors.secondaryLabel.withValues(alpha: 0.36),
                    ),
                  ),
                  contextMenuBuilder: (ctx, editableState) {
                    final anchors = editableState.contextMenuAnchors;
                    final top = (anchors.primaryAnchor.dy - 64).clamp(
                      topInset + 64,
                      MediaQuery.sizeOf(ctx).height - 360,
                    );
                    return Stack(
                      children: [
                        Positioned(
                          left: 16,
                          top: top,
                          child: _MorphingSelectionGlassMenu(
                            expanded: false,
                            onCut: () {
                              editableState.cutSelection(
                                SelectionChangedCause.toolbar,
                              );
                              editableState.hideToolbar();
                            },
                            onCopy: () {
                              editableState.copySelection(
                                SelectionChangedCause.toolbar,
                              );
                              editableState.hideToolbar();
                            },
                            onPaste: () {
                              editableState.pasteText(
                                SelectionChangedCause.toolbar,
                              );
                              editableState.hideToolbar();
                            },
                            onSelectAll: () {
                              editableState.selectAll(
                                SelectionChangedCause.toolbar,
                              );
                            },
                            onAction: (action) {
                              editableState.hideToolbar();
                              _runAction(action);
                            },
                          ),
                        ),
                      ],
                    );
                  },
                ),
              ),
            ),

            // 2. Top Chrome (`12740-23997.json` Title 2 Line Left)
            Positioned(
              top: 0,
              left: 0,
              right: 0,
              child: GlassTopChrome(
                blurAlpha: 0.0,
                height: topInset + 54,
                surfaceColor: pageSurface,
                child: Padding(
                  padding: EdgeInsets.fromLTRB(16, topInset + 4, 16, 4),
                  child: SizedBox(
                    height: 44,
                    child: GlassButtonGroup(
                      child: Stack(
                        alignment: Alignment.center,
                        children: [
                          Align(
                            alignment: Alignment.centerLeft,
                            child: Ios27BackButton(onPressed: widget.onBack),
                          ),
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
                                  style: Ios27Tokens.headline.copyWith(
                                    height: 20 / 17,
                                    color: colors.label,
                                  ),
                                ),
                                Text(
                                  'Subtitle',
                                  maxLines: 1,
                                  style: Ios27Tokens.caption1.copyWith(
                                    height: 16 / 12,
                                    color: colors.secondaryLabel,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          Align(
                            alignment: Alignment.centerRight,
                            child: GlassButton(
                              width: 44,
                              height: 44,
                              padding: EdgeInsets.zero,
                              semanticLabel: '重新打开菜单',
                              onPressed: () => setState(() {
                                _menuVisible = true;
                                _expanded =
                                    widget.variant != 'Type=Edit Medium';
                              }),
                              child: Icon(
                                Icons.crop_free_rounded,
                                size: 20,
                                color: colors.label,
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

            // 3. Sibling refractive glass menu at native design coordinates (16, topInset + 126)
            if (_menuVisible)
              Positioned(
                left: 16,
                top: topInset + 126,
                child: _MorphingSelectionGlassMenu(
                  expanded: _expanded,
                  onToggleExpand: () => setState(() => _expanded = !_expanded),
                  onCut: () => _runAction('剪切'),
                  onCopy: () => _runAction('复制'),
                  onPaste: () => _runAction('粘贴'),
                  onSelectAll: () => _runAction('全选'),
                  onAction: _runAction,
                ),
              ),

            if (_status.isNotEmpty)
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
        ),
      ),
    );
  }
}

/// Morphing `238×44` Edit Medium pill <-> `250×338` Regular Menu backed by
/// FlClash's real `LiquidGlass` (`LiquidGlassStyle.menu` + `menuShadows`),
/// mirroring `Ios27QweaLiquidSelectionMenu` in `Ios27MenuExamples.kt` L251-340.
class _MorphingSelectionGlassMenu extends StatefulWidget {
  const _MorphingSelectionGlassMenu({
    required this.expanded,
    this.onToggleExpand,
    required this.onCut,
    required this.onCopy,
    required this.onPaste,
    required this.onSelectAll,
    required this.onAction,
  });

  final bool expanded;
  final VoidCallback? onToggleExpand;
  final VoidCallback onCut;
  final VoidCallback onCopy;
  final VoidCallback onPaste;
  final VoidCallback onSelectAll;
  final ValueChanged<String> onAction;

  @override
  State<_MorphingSelectionGlassMenu> createState() =>
      _MorphingSelectionGlassMenuState();
}

class _MorphingSelectionGlassMenuState
    extends State<_MorphingSelectionGlassMenu>
    with SingleTickerProviderStateMixin {
  late bool _localExpanded = widget.expanded;
  late final AnimationController _controller = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 340),
    value: widget.expanded ? 1.0 : 0.0,
  );

  @override
  void didUpdateWidget(covariant _MorphingSelectionGlassMenu oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.expanded != widget.expanded) {
      _localExpanded = widget.expanded;
      _animateTo(_localExpanded);
    }
  }

  void _animateTo(bool expand) {
    if (expand) {
      _controller.forward();
    } else {
      _controller.reverse();
    }
  }

  void _handleExpand() {
    if (widget.onToggleExpand != null) {
      widget.onToggleExpand!();
    } else {
      setState(() => _localExpanded = !_localExpanded);
      _animateTo(_localExpanded);
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final colorScheme = Theme.of(context).colorScheme;
    final curve = CurvedAnimation(
      parent: _controller,
      curve: Curves.easeInOutCubic,
    );

    return AnimatedBuilder(
      animation: curve,
      builder: (context, _) {
        final t = curve.value;
        final width = lerpDouble(238.0, 250.0, t)!;
        final height = lerpDouble(44.0, 338.0, t)!;
        final compactAlpha = (1.0 - t / 0.30).clamp(0.0, 1.0);
        final expandedAlpha = ((t - 0.28) / 0.72).clamp(0.0, 1.0);
        final cornerRadius = lerpDouble(22.0, 34.0, t)!;

        return SizedBox(
          width: width,
          height: height,
          child: LiquidGlass(
            style: LiquidGlassStyle.menu(colorScheme),
            borderRadius: BorderRadius.circular(cornerRadius),
            shadows: _menuShadows(colorScheme),
            child: ClipRSuperellipse(
              borderRadius: BorderRadius.circular(cornerRadius),
              child: Material(
                type: MaterialType.transparency,
                child: Stack(
                  children: [
                    if (compactAlpha > 0.01)
                      IgnorePointer(
                        ignoring: t > 0.5,
                        child: Opacity(
                          opacity: compactAlpha,
                          child: OverflowBox(
                            alignment: Alignment.topLeft,
                            minWidth: 238,
                            maxWidth: 238,
                            minHeight: 44,
                            maxHeight: 44,
                            child: _EditMediumContent(
                              colors: colors,
                              onCut: widget.onCut,
                              onCopy: widget.onCopy,
                              onPaste: widget.onPaste,
                              onSelectAll: widget.onSelectAll,
                              onMore: _handleExpand,
                            ),
                          ),
                        ),
                      ),
                    if (expandedAlpha > 0.01)
                      IgnorePointer(
                        ignoring: t <= 0.5,
                        child: Opacity(
                          opacity: expandedAlpha,
                          child: OverflowBox(
                            alignment: Alignment.topLeft,
                            minWidth: 250,
                            maxWidth: 250,
                            minHeight: 338,
                            maxHeight: 338,
                            child: _RegularMenuContent(
                              colors: colors,
                              onAction: widget.onAction,
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              ),
            ),
          ),
        );
      },
    );
  }
}

class _EditMediumContent extends StatelessWidget {
  const _EditMediumContent({
    required this.colors,
    required this.onCut,
    required this.onCopy,
    required this.onPaste,
    required this.onSelectAll,
    required this.onMore,
  });

  final Ios27PageColors colors;
  final VoidCallback onCut;
  final VoidCallback onCopy;
  final VoidCallback onPaste;
  final VoidCallback onSelectAll;
  final VoidCallback onMore;

  @override
  Widget build(BuildContext context) {
    final sepColor = colors.dark ? colors.separator : const Color(0xFFCCCCCC);
    final actions = [
      ('剪切', onCut),
      ('复制', onCopy),
      ('粘贴', onPaste),
      ('全选', onSelectAll),
    ];

    return SizedBox(
      width: 238,
      height: 44,
      child: Stack(
        children: [
          Positioned(
            left: 8,
            top: 0,
            width: 190,
            height: 44,
            child: Row(
              children: [
                for (final (label, onTap) in actions)
                  Expanded(
                    child: InkWell(
                      borderRadius: BorderRadius.circular(12),
                      onTap: onTap,
                      child: Center(
                        child: Text(
                          label,
                          maxLines: 1,
                          softWrap: false,
                          style: Ios27Tokens.body.copyWith(
                            fontSize: 15,
                            color: colors.label,
                          ),
                        ),
                      ),
                    ),
                  ),
              ],
            ),
          ),
          for (final x in const [55.5, 103.0, 150.5])
            Positioned(
              left: x,
              top: 13,
              child: Container(width: 1, height: 18, color: sepColor),
            ),
          Positioned(
            left: 198,
            top: 4,
            child: Semantics(
              button: true,
              label: '展开更多编辑菜单',
              child: InkWell(
                customBorder: const CircleBorder(),
                onTap: onMore,
                child: Container(
                  width: 36,
                  height: 36,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: colors.dark
                        ? Colors.white.withValues(alpha: 0.12)
                        : const Color(0xFFEDEDED),
                  ),
                  child: Icon(
                    Icons.chevron_right_rounded,
                    size: 20,
                    color: colors.label,
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _RegularMenuContent extends StatelessWidget {
  const _RegularMenuContent({required this.colors, required this.onAction});

  final Ios27PageColors colors;
  final ValueChanged<String> onAction;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 250,
      height: 338,
      child: Padding(
        padding: const EdgeInsets.symmetric(vertical: 10),
        child: Column(
          children: [
            // QuickActions row: 剪切 / 复制 / 粘贴
            SizedBox(
              height: 56,
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 10),
                child: Row(
                  children: [
                    _QuickActionCell(
                      icon: Icons.content_cut_rounded,
                      label: '剪切',
                      color: colors.label,
                      onTap: () => onAction('剪切'),
                    ),
                    _QuickActionCell(
                      icon: Icons.content_copy_rounded,
                      label: '复制',
                      color: colors.label,
                      onTap: () => onAction('复制'),
                    ),
                    _QuickActionCell(
                      icon: Icons.content_paste_rounded,
                      label: '粘贴',
                      color: colors.label,
                      onTap: () => onAction('粘贴'),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 10),
            Container(
              width: 202,
              height: 1,
              color: colors.separator,
            ),
            const SizedBox(height: 10),
            _MenuActionRow(
              icon: Icons.content_paste_go_rounded,
              label: '粘贴并匹配样式',
              color: colors.label,
              height: 60,
              onTap: () => onAction('粘贴并匹配样式'),
            ),
            _MenuActionRow(
              icon: Icons.link_rounded,
              label: '添加链接',
              color: colors.label,
              onTap: () => onAction('添加链接'),
            ),
            const SizedBox(height: 10),
            Container(width: 202, height: 1, color: colors.separator),
            const SizedBox(height: 10),
            _MenuActionRow(
              icon: Icons.find_replace_rounded,
              label: '替换…',
              color: colors.label,
              hasChevron: true,
              onTap: () => onAction('替换…'),
            ),
            _MenuActionRow(
              icon: Icons.auto_fix_high_rounded,
              label: '写作工具',
              color: colors.label,
              onTap: () => onAction('写作工具'),
            ),
            _MenuActionRow(
              icon: Icons.password_rounded,
              label: '自动填充',
              color: colors.label,
              hasChevron: true,
              onTap: () => onAction('自动填充'),
            ),
          ],
        ),
      ),
    );
  }
}

/// Mirrors `NativeExamplePage.kt` L283-345 + `Ios27MenuExamples.kt` L79-140 &
/// L641-688:
/// - Elevated `370×160dp` rounded (`30dp`) `Content Area` card at top with
///   press scale (`0.97`).
/// - Tapping or long-pressing opens the `250×278dp` refractive glass Context
///   Menu directly beneath it (`QuickActions` with red `Destructive`, `Label`,
///   `Disabled Action`, red `Destructive Action`, and `Submenu ›` opening a
///   nested `收藏` / `分享` glass submenu).
class Ios27ContextMenuPage extends StatefulWidget {
  const Ios27ContextMenuPage({
    super.key,
    required this.wallpaper,
    required this.onBack,
  });

  final DemoWallpaper wallpaper;
  final VoidCallback onBack;

  @override
  State<Ios27ContextMenuPage> createState() => _Ios27ContextMenuPageState();
}

class _Ios27ContextMenuPageState extends State<Ios27ContextMenuPage> {
  bool _pressed = false;
  bool _menuOpen = false;
  bool _submenuOpen = false;
  String _status = '';

  void _openMenu() => setState(() {
    _menuOpen = true;
    _submenuOpen = false;
  });

  void _closeAll() => setState(() {
    _menuOpen = false;
    _submenuOpen = false;
  });

  void _onAction(String label) {
    if (label == 'Submenu') {
      setState(() => _submenuOpen = true);
      return;
    }
    setState(() {
      _menuOpen = false;
      _submenuOpen = false;
      _status = '已执行：$label';
    });
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final colorScheme = Theme.of(context).colorScheme;
    final pageSurface = colors.dark ? Colors.black : colors.group;
    final topInset = MediaQuery.paddingOf(context).top;
    final disabledColor = colors.dark
        ? colors.secondaryLabel.withValues(alpha: 0.48)
        : const Color(0xFFBFBFBF);

    return Scaffold(
      backgroundColor: pageSurface,
      body: GlassScene(
        background: DemoWallpaperLayer(
          wallpaper: widget.wallpaper,
          dark: colors.dark,
        ),
        child: Stack(
          fit: StackFit.expand,
          children: [
            // 1. Elevated `Content Area` card at (16, topInset + 56)
            Positioned(
              left: 16,
              right: 16,
              top: topInset + 64,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  GestureDetector(
                    onTapDown: (_) => setState(() => _pressed = true),
                    onTapUp: (_) {
                      setState(() => _pressed = false);
                      _openMenu();
                    },
                    onTapCancel: () => setState(() => _pressed = false),
                    onLongPress: _openMenu,
                    child: AnimatedScale(
                      scale: _pressed ? 0.97 : 1.0,
                      duration: Duration(milliseconds: _pressed ? 110 : 180),
                      curve: Curves.easeOutCubic,
                      child: Container(
                        height: 160,
                        decoration: BoxDecoration(
                          color: colors.group,
                          borderRadius: BorderRadius.circular(30),
                          boxShadow: [
                            BoxShadow(
                              color: Colors.black.withValues(alpha: 0.18),
                              blurRadius: 32,
                              offset: const Offset(0, 10),
                            ),
                          ],
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          'Content Area',
                          style: Ios27Tokens.body.copyWith(color: colors.label),
                        ),
                      ),
                    ),
                  ),
                  if (!_menuOpen)
                    Padding(
                      padding: const EdgeInsets.only(top: 16),
                      child: Center(
                        child: Text(
                          '点按或长按上方 Content Area 卡片打开上下文玻璃菜单',
                          style: Ios27Tokens.footnote.copyWith(
                            color: colors.secondaryLabel,
                          ),
                        ),
                      ),
                    ),
                ],
              ),
            ),

            // 2. Top back chrome
            Positioned(
              top: 0,
              left: 0,
              right: 0,
              child: GlassTopChrome(
                blurAlpha: 0.0,
                height: topInset + 56,
                surfaceColor: pageSurface,
                child: Padding(
                  padding: EdgeInsets.fromLTRB(16, topInset + 4, 16, 4),
                  child: Align(
                    alignment: Alignment.centerLeft,
                    child: Ios27BackButton(onPressed: widget.onBack),
                  ),
                ),
              ),
            ),

            // 3. Dismiss scrim + sibling 250×278 refractive glass Context Menu
            if (_menuOpen) ...[
              Positioned.fill(
                child: GestureDetector(
                  behavior: HitTestBehavior.translucent,
                  onTap: _closeAll,
                  child: const SizedBox.expand(),
                ),
              ),
              Positioned(
                left: 16,
                top: topInset + 236,
                child: SizedBox(
                  width: 250,
                  height: 278,
                  child: LiquidGlass(
                    style: LiquidGlassStyle.menu(colorScheme),
                    borderRadius: BorderRadius.circular(34),
                    shadows: _menuShadows(colorScheme),
                    child: ClipRSuperellipse(
                      borderRadius: BorderRadius.circular(34),
                      child: Material(
                        type: MaterialType.transparency,
                        child: Padding(
                          padding: const EdgeInsets.symmetric(vertical: 10),
                          child: Column(
                            children: [
                              SizedBox(
                                height: 56,
                                child: Padding(
                                  padding: const EdgeInsets.symmetric(
                                    horizontal: 10,
                                  ),
                                  child: Row(
                                    children: [
                                      _QuickActionCell(
                                        icon: Icons.star_border_rounded,
                                        label: 'Label',
                                        color: colors.label,
                                        onTap: () => _onAction('Label'),
                                      ),
                                      _QuickActionCell(
                                        icon: Icons.share_outlined,
                                        label: 'Label',
                                        color: colors.label,
                                        onTap: () => _onAction('Label'),
                                      ),
                                      _QuickActionCell(
                                        icon: Icons.delete_outline_rounded,
                                        label: 'Destructive',
                                        color: _iosDestructiveRed,
                                        onTap: () => _onAction('删除'),
                                      ),
                                    ],
                                  ),
                                ),
                              ),
                              const SizedBox(height: 10),
                              Container(
                                width: 202,
                                height: 1,
                                color: colors.separator,
                              ),
                              const SizedBox(height: 10),
                              _MenuActionRow(
                                icon: Icons.star_border_rounded,
                                label: 'Label',
                                color: colors.label,
                                onTap: () => _onAction('Label'),
                              ),
                              _MenuActionRow(
                                icon: Icons.block_rounded,
                                label: 'Disabled Action',
                                color: disabledColor,
                                enabled: false,
                                onTap: null,
                              ),
                              _MenuActionRow(
                                icon: Icons.delete_outline_rounded,
                                label: 'Destructive Action',
                                color: _iosDestructiveRed,
                                onTap: () => _onAction('Destructive Action'),
                              ),
                              const SizedBox(height: 10),
                              Container(
                                width: 202,
                                height: 1,
                                color: colors.separator,
                              ),
                              const SizedBox(height: 10),
                              _MenuActionRow(
                                label: 'Submenu',
                                color: colors.label,
                                hasChevron: true,
                                onTap: () => _onAction('Submenu'),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
              ),
              if (_submenuOpen)
                Positioned(
                  left: 112,
                  top: topInset + 436,
                  child: SizedBox(
                    width: 184,
                    child: LiquidGlass(
                      style: LiquidGlassStyle.menu(colorScheme),
                      borderRadius: BorderRadius.circular(26),
                      shadows: _menuShadows(colorScheme),
                      child: ClipRSuperellipse(
                        borderRadius: BorderRadius.circular(26),
                        child: Material(
                          type: MaterialType.transparency,
                          child: Padding(
                            padding: const EdgeInsets.symmetric(vertical: 8),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                _MenuActionRow(
                                  icon: Icons.bookmark_border_rounded,
                                  label: '收藏',
                                  color: colors.label,
                                  onTap: () => _onAction('收藏'),
                                ),
                                _MenuActionRow(
                                  icon: Icons.ios_share_rounded,
                                  label: '分享',
                                  color: colors.label,
                                  onTap: () => _onAction('分享'),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
            ],

            if (_status.isNotEmpty)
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
        ),
      ),
    );
  }
}

class _QuickActionCell extends StatelessWidget {
  const _QuickActionCell({
    required this.icon,
    required this.label,
    required this.color,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: InkWell(
        borderRadius: BorderRadius.circular(20),
        onTap: onTap,
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, size: 22, color: color),
            const SizedBox(height: 4),
            Text(
              label,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              textAlign: TextAlign.center,
              style: Ios27Tokens.footnote.copyWith(color: color),
            ),
          ],
        ),
      ),
    );
  }
}

class _MenuActionRow extends StatelessWidget {
  const _MenuActionRow({
    this.icon,
    required this.label,
    required this.color,
    this.height = 40,
    this.hasChevron = false,
    this.enabled = true,
    required this.onTap,
  });

  final IconData? icon;
  final String label;
  final Color color;
  final double height;
  final bool hasChevron;
  final bool enabled;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: InkWell(
        borderRadius: BorderRadius.circular(12),
        onTap: enabled ? onTap : null,
        child: SizedBox(
          height: height,
          child: Row(
            children: [
              if (icon != null) ...[
                SizedBox(
                  width: 34,
                  child: Icon(icon, size: 20, color: color),
                ),
                const SizedBox(width: 4),
              ] else
                const SizedBox(width: 6),
              Expanded(
                child: Text(
                  label,
                  maxLines: height > 44 ? 2 : 1,
                  overflow: TextOverflow.ellipsis,
                  style: Ios27Tokens.body.copyWith(
                    height: 20 / 17,
                    color: color,
                  ),
                ),
              ),
              if (hasChevron)
                Icon(Icons.chevron_right_rounded, size: 18, color: color),
            ],
          ),
        ),
      ),
    );
  }
}
