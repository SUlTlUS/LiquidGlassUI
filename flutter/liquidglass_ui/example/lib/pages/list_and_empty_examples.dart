import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

import '../catalog.dart';

// ---------------------------------------------------------------------------
// Shared Top Chrome with Back + 1+3 Glass Button Group (matching ListDetailPage
// & ExampleNavBar for List / Empty States)
// ---------------------------------------------------------------------------

Widget _buildListOrEmptyTopChrome({
  required BuildContext context,
  required double topInset,
  required double blurAlpha,
  required VoidCallback onBack,
  required bool showTrailingGroup,
  required ValueChanged<String> onAction,
}) {
  final colors = Ios27PageTheme.of(context);
  Widget actionIcon() =>
      Icon(Icons.crop_free_rounded, size: 20, color: colors.label);

  return GlassTopChrome(
    blurAlpha: blurAlpha,
    height: topInset + 54,
    surfaceColor: colors.page,
    child: Padding(
      padding: EdgeInsets.fromLTRB(16, topInset + 4, 16, 4),
      child: SizedBox(
        height: 44,
        child: GlassButtonGroup(
          child: Row(
            children: [
              Ios27BackButton(onPressed: onBack),
              const Spacer(),
              if (showTrailingGroup) ...[
                GlassButton(
                  width: 44,
                  height: 44,
                  padding: EdgeInsets.zero,
                  semanticLabel: '工具栏按钮',
                  onPressed: () => onAction('工具栏操作'),
                  child: actionIcon(),
                ),
                const SizedBox(width: 10),
                GlassButton(
                  width: 160,
                  height: 44,
                  padding: const EdgeInsets.symmetric(horizontal: 10),
                  semanticLabel: '工具栏操作组',
                  onPressed: () => onAction('工具栏操作组'),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                    children: [actionIcon(), actionIcon(), actionIcon()],
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
    ),
  );
}

// ---------------------------------------------------------------------------
// 1. List — All 3 Variants (`Type=Inset`, `Type=Full Width`,
//    `Type=Full Width + Section Headers`)
// ---------------------------------------------------------------------------

class Ios27ListExamplePage extends StatefulWidget {
  const Ios27ListExamplePage({
    super.key,
    required this.variant,
    required this.onBack,
  });

  final String variant;
  final VoidCallback onBack;

  @override
  State<Ios27ListExamplePage> createState() => _Ios27ListExamplePageState();
}

class _Ios27ListExamplePageState extends State<Ios27ListExamplePage> {
  final ScrollController _scroll = ScrollController();
  double _blurAlpha = 0.0;
  String? _toast;

  // Inset list state (12 rows matching `ListDetailPage.kt`)
  bool _starred = false;
  bool _switchOn = true;
  int _stepperCount = 0;
  int _year = 2024;
  int _month = 6; // June
  int _hour = 9;
  int _minute = 41;
  String _popupChoice = 'Pop-up';

  // Full Width swipe list state
  int _openSwipeRow = -1;
  int _revealingSwipeRow = -1;
  int _selectedSwipeAction = -1;

  @override
  void initState() {
    super.initState();
    _scroll.addListener(_onScroll);
  }

  void _onScroll() {
    final next = (_scroll.offset / 36.0).clamp(0.0, 1.0);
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

  void _showFeedback(String message) {
    setState(() => _toast = message);
  }

  Future<void> _showInfoDialog(String title) async {
    await showGlassDialog<void>(
      context: context,
      builder: (ctx) => GlassDialog(
        title: title,
        actions: [
          GlassDialogAction('好', onPressed: () => Navigator.of(ctx).pop()),
        ],
        child: const Text('已选择该列表项'),
      ),
    );
  }

  static const _months = [
    'January',
    'February',
    'March',
    'April',
    'May',
    'June',
    'July',
    'August',
    'September',
    'October',
    'November',
    'December',
  ];

  String get _datePillLabel => '${_months[_month - 1]} $_year';

  String get _timePillLabel {
    final h12 = _hour % 12 == 0 ? 12 : _hour % 12;
    final ampm = _hour < 12 ? 'AM' : 'PM';
    return '$h12:${_minute.toString().padLeft(2, '0')} $ampm';
  }

  Future<void> _pickMonthYear() async {
    var tempYear = _year;
    var tempMonth = _month;
    final ok = await showGlassDialog<bool>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setDialogState) {
          final colors = Ios27PageTheme.of(ctx);
          return GlassDialog(
            title: '选择日期',
            actions: [
              GlassDialogAction(
                '取消',
                onPressed: () => Navigator.of(ctx).pop(false),
              ),
              GlassDialogAction(
                '确定',
                onPressed: () => Navigator.of(ctx).pop(true),
              ),
            ],
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      '年份',
                      style: Ios27Tokens.body.copyWith(color: colors.label),
                    ),
                    Ios27Stepper(
                      value: tempYear,
                      min: 2000,
                      max: 2050,
                      onChanged: (v) => setDialogState(() => tempYear = v),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      '月份 (${_months[tempMonth - 1]})',
                      style: Ios27Tokens.body.copyWith(color: colors.label),
                    ),
                    Ios27Stepper(
                      value: tempMonth,
                      min: 1,
                      max: 12,
                      onChanged: (v) => setDialogState(() => tempMonth = v),
                    ),
                  ],
                ),
              ],
            ),
          );
        },
      ),
    );
    if (ok == true && mounted) {
      setState(() {
        _year = tempYear;
        _month = tempMonth;
        _toast = '已设为 $_datePillLabel';
      });
    }
  }

  Future<void> _pickTime() async {
    var tempHour = _hour;
    var tempMinute = _minute;
    final ok = await showGlassDialog<bool>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setDialogState) {
          final colors = Ios27PageTheme.of(ctx);
          return GlassDialog(
            title: '选择时间',
            actions: [
              GlassDialogAction(
                '取消',
                onPressed: () => Navigator.of(ctx).pop(false),
              ),
              GlassDialogAction(
                '确定',
                onPressed: () => Navigator.of(ctx).pop(true),
              ),
            ],
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      '小时 (${tempHour.toString().padLeft(2, '0')})',
                      style: Ios27Tokens.body.copyWith(color: colors.label),
                    ),
                    Ios27Stepper(
                      value: tempHour,
                      min: 0,
                      max: 23,
                      onChanged: (v) => setDialogState(() => tempHour = v),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      '分钟 (${tempMinute.toString().padLeft(2, '0')})',
                      style: Ios27Tokens.body.copyWith(color: colors.label),
                    ),
                    Ios27Stepper(
                      value: tempMinute,
                      min: 0,
                      max: 59,
                      onChanged: (v) => setDialogState(() => tempMinute = v),
                    ),
                  ],
                ),
              ],
            ),
          );
        },
      ),
    );
    if (ok == true && mounted) {
      setState(() {
        _hour = tempHour;
        _minute = tempMinute;
        _toast = '已设为 $_timePillLabel';
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final topInset = MediaQuery.paddingOf(context).top;
    final isSectioned = widget.variant.contains('Section Headers');
    final isFullWidth = widget.variant.contains('Full Width') && !isSectioned;
    final pageBg = (isFullWidth || isSectioned) && !colors.dark
        ? colors.group
        : colors.page;

    return Scaffold(
      backgroundColor: pageBg,
      body: GlassScene(
        background: ColoredBox(color: pageBg),
        child: Stack(
          fit: StackFit.expand,
          children: [
            SingleChildScrollView(
              controller: _scroll,
              physics: const AlwaysScrollableScrollPhysics(),
              padding: EdgeInsets.only(top: topInset + 54, bottom: 56),
              child: isSectioned
                  ? _buildSectionedList(colors)
                  : isFullWidth
                  ? _buildFullWidthList(colors)
                  : _buildInsetList(colors),
            ),
            Positioned(
              top: 0,
              left: 0,
              right: 0,
              child: _buildListOrEmptyTopChrome(
                context: context,
                topInset: topInset,
                blurAlpha: _blurAlpha,
                onBack: widget.onBack,
                showTrailingGroup: true,
                onAction: _showFeedback,
              ),
            ),
            if (_toast != null)
              Positioned(
                left: 16,
                right: 16,
                bottom: MediaQuery.paddingOf(context).bottom + 20,
                child: GestureDetector(
                  onTap: () => setState(() => _toast = null),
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
                      _toast!,
                      style: Ios27Tokens.subheadline.copyWith(
                        color: Colors.white,
                      ),
                    ),
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }

  /// 12740:24203 `List / Type=Inset` — 12 reference rows matching `ListDetailPage.kt`.
  Widget _buildInsetList(Ios27PageColors colors) {
    Widget valuePill(String text, double width, VoidCallback onTap) {
      return SizedBox(
        width: width,
        height: 34,
        child: Material(
          color: colors.pressed,
          shape: const StadiumBorder(),
          clipBehavior: Clip.antiAlias,
          child: InkWell(
            customBorder: const StadiumBorder(),
            splashColor: Colors.transparent,
            highlightColor: colors.label.withValues(alpha: 0.08),
            onTap: onTap,
            child: Center(
              child: Text(
                text,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
        ),
      );
    }

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: Ios27Tokens.contentMargin),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Container(
            constraints: const BoxConstraints(minHeight: 67),
            alignment: Alignment.centerLeft,
            child: Text(
              'Title',
              style: Ios27Tokens.largeTitle.copyWith(
                fontWeight: FontWeight.w700,
                color: colors.label,
              ),
            ),
          ),
          Ios27ListSection(
            child: Ios27ListRows<int>(
              items: List.generate(12, (i) => i),
              itemBuilder: (context, index, _) {
                switch (index) {
                  case 0:
                    return Ios27ListRow(
                      title: 'Title',
                      detail: 'Detail',
                      disclosure: true,
                      trailing: Semantics(
                        container: true,
                        button: true,
                        label: _starred ? '取消收藏' : '收藏',
                        child: GestureDetector(
                          onTap: () => setState(() {
                            _starred = !_starred;
                            _toast = _starred ? '已收藏' : '已取消收藏';
                          }),
                          child: SizedBox(
                            width: 24,
                            height: 24,
                            child: Icon(
                              _starred
                                  ? Icons.star_rounded
                                  : Icons.star_border_rounded,
                              size: 20,
                              color: colors.accent,
                            ),
                          ),
                        ),
                      ),
                      onTap: () => _showInfoDialog('Title'),
                    );
                  case 1:
                    return Ios27ListRow(
                      title: 'Title',
                      subtitle: 'Subtitle',
                      detail: 'Detail',
                      disclosure: true,
                      onTap: () => _showInfoDialog('Title'),
                    );
                  case 2:
                    return Ios27ListRow(
                      leading: const _CheckerThumbnail(),
                      title: 'Title',
                      subtitle: 'Subtitle',
                      detail: 'Detail',
                      disclosure: true,
                      onTap: () => _showInfoDialog('Title'),
                    );
                  case 3:
                    return Ios27ListRow(
                      title: 'Title',
                      disclosure: false,
                      trailing: GestureDetector(
                        onTap: () => _showFeedback('点击了 Button'),
                        child: Text(
                          'Button',
                          style: Ios27Tokens.body.copyWith(
                            color: colors.accent,
                          ),
                        ),
                      ),
                    );
                  case 4:
                    return Ios27ListRow(
                      title: 'Title',
                      detail: 'Detail',
                      disclosure: false,
                      trailing: Icon(
                        Icons.chevron_right_rounded,
                        size: 20,
                        color: colors.accent,
                      ),
                      onTap: () => _showInfoDialog('Detail'),
                    );
                  case 5:
                    return Ios27ListRow(
                      title: 'Title',
                      disclosure: false,
                      trailing: valuePill(_datePillLabel, 112, _pickMonthYear),
                    );
                  case 6:
                    return Ios27ListRow(
                      title: 'Title',
                      disclosure: false,
                      trailing: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          valuePill(_datePillLabel, 112, _pickMonthYear),
                          const SizedBox(width: 6),
                          valuePill(_timePillLabel, 86, _pickTime),
                        ],
                      ),
                    );
                  case 7:
                    return Ios27ListRow(
                      title: 'Title',
                      disclosure: false,
                      trailing: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          valuePill(_timePillLabel, 86, _pickTime),
                          const SizedBox(width: 12),
                          Icon(
                            Icons.drag_handle_rounded,
                            size: 20,
                            color: colors.secondaryLabel,
                          ),
                        ],
                      ),
                    );
                  case 8:
                    return Ios27ListRow(
                      title: 'Title',
                      disclosure: false,
                      trailing: GlassMorphMenu(
                        actions: [
                          for (final opt in const ['Pop-up', '选项一', '选项二', '选项三'])
                            GlassMenuAction(
                              opt,
                              selected: _popupChoice == opt,
                              onPressed: () => setState(() {
                                _popupChoice = opt;
                                _toast = '已选择：$opt';
                              }),
                            ),
                        ],
                        builder: (context, open) => GestureDetector(
                          onTap: open,
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Text(
                                _popupChoice,
                                style: Ios27Tokens.body.copyWith(
                                  color: colors.secondaryLabel,
                                ),
                              ),
                              const SizedBox(width: 6),
                              Icon(
                                Icons.unfold_more_rounded,
                                size: 18,
                                color: colors.secondaryLabel,
                              ),
                            ],
                          ),
                        ),
                      ),
                    );
                  case 9:
                    return Ios27ListRow(
                      title: 'Stepper',
                      disclosure: false,
                      trailing: Ios27Stepper(
                        value: _stepperCount,
                        onChanged: (v) => setState(() {
                          _stepperCount = v;
                          _toast = 'Stepper：$v';
                        }),
                      ),
                    );
                  case 10:
                    return Ios27SwitchRow(
                      title: 'Title',
                      checked: _switchOn,
                      onChanged: (v) => setState(() {
                        _switchOn = v;
                        _toast = '开关：${v ? "开启" : "关闭"}';
                      }),
                    );
                  default:
                    return InkWell(
                      borderRadius: const BorderRadius.vertical(
                        bottom: Radius.circular(Ios27Tokens.groupRadius),
                      ),
                      splashColor: Colors.transparent,
                      highlightColor: colors.pressed,
                      onTap: () => _showFeedback('点击了 Action'),
                      child: Container(
                        constraints: const BoxConstraints(
                          minHeight: Ios27Tokens.rowHeight,
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          'Action',
                          style: Ios27Tokens.body.copyWith(
                            color: colors.accent,
                          ),
                        ),
                      ),
                    );
                }
              },
            ),
          ),
        ],
      ),
    );
  }

  /// 12740:24224 `List / Type=Full Width` — 6 edge-to-edge 68dp swipeable rows
  /// matching `FullWidthListExample.kt`.
  Widget _buildFullWidthList(Ios27PageColors colors) {
    final listSurface = colors.dark ? colors.page : colors.group;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Container(
          height: 67,
          padding: const EdgeInsets.symmetric(
            horizontal: Ios27Tokens.contentMargin,
          ),
          alignment: Alignment.centerLeft,
          child: Text(
            'Title',
            style: Ios27Tokens.largeTitle.copyWith(
              fontWeight: FontWeight.w700,
              color: colors.label,
            ),
          ),
        ),
        ColoredBox(
          color: listSurface,
          child: Column(
            children: [
              for (var i = 0; i < 6; i++) ...[
                if (i > 0)
                  Opacity(
                    opacity:
                        (i != _revealingSwipeRow &&
                            i != _revealingSwipeRow + 1)
                        ? 1.0
                        : 0.0,
                    child: const Ios27ListDivider(),
                  ),
                _FullWidthSwipeRow(
                  rowIndex: i,
                  isOpen: _openSwipeRow == i,
                  activeRevealRow: _revealingSwipeRow,
                  selectedAction: _selectedSwipeAction,
                  listSurface: listSurface,
                  onOpenChanged: (open) => setState(() {
                    if (open) {
                      _openSwipeRow = i;
                    } else if (_openSwipeRow == i) {
                      _openSwipeRow = -1;
                    }
                  }),
                  onRevealChanged: (revealing) => setState(() {
                    if (revealing) {
                      _revealingSwipeRow = i;
                      if (_openSwipeRow != i) _openSwipeRow = -1;
                    } else if (_revealingSwipeRow == i) {
                      _revealingSwipeRow = -1;
                    }
                  }),
                  onRowTap: () => _showInfoDialog('Title ${i + 1}'),
                  onActionTap: (actionIndex) => setState(() {
                    _selectedSwipeAction = actionIndex;
                    _openSwipeRow = -1;
                    _toast = '已选择 Action ${actionIndex + 1}';
                  }),
                ),
              ],
            ],
          ),
        ),
      ],
    );
  }

  /// 12740:24239 `List / Type=Full Width + Section Headers` — 8 alphabetical
  /// sections matching `SectionedListExample.kt` and exact Figma copy.
  static const _sectionedGroups = <(String, List<String>)>[
    ('A', ['Alexander Valley', 'Anderson Valley', 'Atlas Peak']),
    ('B', ['Bennett Valley']),
    ('C', ['Carneros', 'Calistoga', 'Chalk Hill']),
    ('D', ['Diamond Mountain', 'Dry Creek']),
    ('E', ['Fort Ross']),
    ('F', ['Green Valley']),
    ('G', ['Howell Mountain']),
    ('H', ['Title']),
  ];

  Widget _buildSectionedList(Ios27PageColors colors) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Container(
          height: 61,
          padding: const EdgeInsets.symmetric(
            horizontal: Ios27Tokens.contentMargin,
          ),
          alignment: Alignment.centerLeft,
          child: Text(
            'Title',
            style: Ios27Tokens.largeTitle.copyWith(
              fontWeight: FontWeight.w700,
              color: colors.label,
            ),
          ),
        ),
        const SizedBox(height: 16),
        for (final (heading, rows) in _sectionedGroups) ...[
          Container(
            height: 39,
            padding: const EdgeInsets.only(
              left: Ios27Tokens.contentMargin,
              top: 8,
            ),
            alignment: Alignment.centerLeft,
            child: Text(
              heading,
              style: Ios27Tokens.footnote.copyWith(
                fontWeight: FontWeight.w600,
                color: colors.secondaryLabel,
              ),
            ),
          ),
          for (final item in rows) ...[
            // Every row owns a top 16dp-inset separator, including the first
            // row immediately following a section header (`SectionedListExample.kt` L37-39).
            const Ios27ListDivider(),
            Material(
              color: Colors.transparent,
              child: InkWell(
                splashColor: Colors.transparent,
                highlightColor: colors.pressed,
                onTap: () => _showInfoDialog(item),
                child: Container(
                  height: Ios27Tokens.rowHeight,
                  padding: const EdgeInsets.symmetric(
                    horizontal: Ios27Tokens.contentMargin,
                  ),
                  alignment: Alignment.centerLeft,
                  child: Text(
                    item,
                    style: Ios27Tokens.body.copyWith(color: colors.label),
                  ),
                ),
              ),
            ),
          ],
        ],
      ],
    );
  }
}

class _CheckerThumbnail extends StatelessWidget {
  const _CheckerThumbnail();

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return ClipRRect(
      borderRadius: BorderRadius.circular(10),
      child: SizedBox(
        width: 44,
        height: 44,
        child: CustomPaint(
          painter: _CheckerPainter(
            light: colors.dark
                ? const Color(0xFF3A3A3C)
                : const Color(0xFFE5E5EA),
            dark: colors.dark
                ? const Color(0xFF2C2C2E)
                : const Color(0xFFD1D1D6),
          ),
        ),
      ),
    );
  }
}

class _CheckerPainter extends CustomPainter {
  const _CheckerPainter({required this.light, required this.dark});
  final Color light;
  final Color dark;

  @override
  void paint(Canvas canvas, Size size) {
    const tile = 11.0;
    final p1 = Paint()..color = light;
    final p2 = Paint()..color = dark;
    for (var y = 0; y < 4; y++) {
      for (var x = 0; x < 4; x++) {
        canvas.drawRect(
          Rect.fromLTWH(x * tile, y * tile, tile, tile),
          (x + y).isEven ? p1 : p2,
        );
      }
    }
  }

  @override
  bool shouldRepaint(covariant _CheckerPainter oldDelegate) =>
      oldDelegate.light != light || oldDelegate.dark != dark;
}

class _FullWidthSwipeRow extends StatefulWidget {
  const _FullWidthSwipeRow({
    required this.rowIndex,
    required this.isOpen,
    required this.activeRevealRow,
    required this.selectedAction,
    required this.listSurface,
    required this.onOpenChanged,
    required this.onRevealChanged,
    required this.onRowTap,
    required this.onActionTap,
  });

  final int rowIndex;
  final bool isOpen;
  final int activeRevealRow;
  final int selectedAction;
  final Color listSurface;
  final ValueChanged<bool> onOpenChanged;
  final ValueChanged<bool> onRevealChanged;
  final VoidCallback onRowTap;
  final ValueChanged<int> onActionTap;

  @override
  State<_FullWidthSwipeRow> createState() => _FullWidthSwipeRowState();
}

class _FullWidthSwipeRowState extends State<_FullWidthSwipeRow>
    with SingleTickerProviderStateMixin {
  // 3 × 60dp actions + 2 × 10dp gaps + 16dp trailing margin = 216dp reveal width
  static const double _revealWidth = 216.0;

  late final AnimationController _controller = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 220),
    value: widget.isOpen ? 1.0 : 0.0,
  );
  bool _wasRevealing = false;

  @override
  void initState() {
    super.initState();
    _wasRevealing = widget.isOpen;
    _controller.addListener(_syncReveal);
  }

  void _syncReveal() {
    final revealing = widget.isOpen || _controller.value > 0.001;
    if (revealing != _wasRevealing) {
      _wasRevealing = revealing;
      widget.onRevealChanged(revealing);
    }
  }

  @override
  void didUpdateWidget(covariant _FullWidthSwipeRow oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.isOpen != widget.isOpen) {
      if (widget.isOpen) {
        _controller.forward();
      } else {
        _controller.reverse();
      }
    }
    if (widget.activeRevealRow != -1 &&
        widget.activeRevealRow != widget.rowIndex &&
        _controller.value > 0.001) {
      _controller.reverse();
    }
  }

  @override
  void dispose() {
    _controller
      ..removeListener(_syncReveal)
      ..dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final dark = colors.dark;
    final draggedSurface = dark
        ? const Color(0xFF2C2C2E)
        : const Color(0xFFE5E5EA);
    final actionColors = [
      dark ? const Color(0xFF8E8E93) : const Color(0xFFAEAEB2),
      colors.accent,
      dark ? Ios27Tokens.greenDark : Ios27Tokens.greenLight,
    ];

    return SizedBox(
      height: Ios27Tokens.tallRowHeight,
      child: AnimatedBuilder(
        animation: _controller,
        builder: (context, _) {
          final progress = _controller.value.clamp(0.0, 1.0);
          final revealing = progress > 0.001;
          final rowRadius = BorderRadius.horizontal(
            right: Radius.circular(34.0 * progress),
          );

          return Stack(
            fit: StackFit.expand,
            children: [
              // Behind-row 3 progressive swipe actions (`FullWidthListExample.kt` L178-224)
              if (revealing)
                Align(
                  alignment: Alignment.centerRight,
                  child: Padding(
                    padding: const EdgeInsets.only(right: 16),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        for (var i = 0; i < 3; i++) ...[
                          if (i > 0) const SizedBox(width: 10),
                          Semantics(
                            container: true,
                            excludeSemantics: true,
                            button: true,
                            label: 'Action ${i + 1}',
                            selected: widget.selectedAction == i,
                            child: GestureDetector(
                              onTap: () {
                                HapticFeedback.selectionClick();
                                widget.onActionTap(i);
                              },
                              child: SizedBox(
                                width: 60,
                                height: 68,
                                child: Column(
                                  mainAxisAlignment: MainAxisAlignment.center,
                                  children: [
                                    Container(
                                      width: 60,
                                      height: 38,
                                      decoration: BoxDecoration(
                                        color: actionColors[i],
                                        borderRadius: BorderRadius.circular(19),
                                      ),
                                      alignment: Alignment.center,
                                      child: const Icon(
                                        Icons.more_horiz_rounded,
                                        size: 20,
                                        color: Colors.white,
                                      ),
                                    ),
                                    const SizedBox(height: 4),
                                    Text(
                                      'Action',
                                      maxLines: 1,
                                      softWrap: false,
                                      overflow: TextOverflow.fade,
                                      style: Ios27Tokens.caption1.copyWith(
                                        height: 15 / 12,
                                        color: colors.secondaryLabel,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          ),
                        ],
                      ],
                    ),
                  ),
                ),

              // Foreground sliding row surface
              Transform.translate(
                offset: Offset(-_revealWidth * progress, 0),
                child: GestureDetector(
                  onHorizontalDragUpdate: (d) {
                    final next = (_controller.value - d.delta.dx / _revealWidth)
                        .clamp(0.0, 1.0);
                    _controller.value = next;
                  },
                  onHorizontalDragEnd: (d) {
                    final vx = d.primaryVelocity ?? 0.0;
                    final open = vx < -300 || (vx <= 300 && _controller.value > 0.45);
                    if (open) {
                      _controller.forward();
                    } else {
                      _controller.reverse();
                    }
                    widget.onOpenChanged(open);
                  },
                  child: Material(
                    color: revealing ? draggedSurface : widget.listSurface,
                    borderRadius: rowRadius,
                    clipBehavior: Clip.antiAlias,
                    child: InkWell(
                      borderRadius: rowRadius,
                      splashColor: Colors.transparent,
                      highlightColor: colors.pressed,
                      onTap: () {
                        if (widget.isOpen) {
                          widget.onOpenChanged(false);
                        } else {
                          widget.onRowTap();
                        }
                      },
                      child: Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 16),
                        child: Row(
                          children: [
                            Expanded(
                              child: Column(
                                mainAxisAlignment: MainAxisAlignment.center,
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    'Title',
                                    style: Ios27Tokens.body.copyWith(
                                      color: colors.label,
                                    ),
                                  ),
                                  const SizedBox(height: 2),
                                  Text(
                                    'Subtitle',
                                    style: Ios27Tokens.subheadline.copyWith(
                                      color: colors.secondaryLabel,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                            Text(
                              'Detail',
                              style: Ios27Tokens.body.copyWith(
                                color: colors.secondaryLabel,
                              ),
                            ),
                            const SizedBox(width: 12),
                            Icon(
                              Icons.chevron_right_rounded,
                              size: 18,
                              color: colors.secondaryLabel,
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}

// ---------------------------------------------------------------------------
// 2. Empty States — All 3 Configs (`Title and Subtitle`, `Symbol in Circle`,
//    `Large Symbol`) matching `Ios27EmptyStateExample.kt` 1-to-1
// ---------------------------------------------------------------------------

class Ios27EmptyStatePage extends StatefulWidget {
  const Ios27EmptyStatePage({
    super.key,
    required this.variant,
    required this.wallpaper,
    required this.onBack,
  });

  final String variant;
  final DemoWallpaper wallpaper;
  final VoidCallback onBack;

  @override
  State<Ios27EmptyStatePage> createState() => _Ios27EmptyStatePageState();
}

class _Ios27EmptyStatePageState extends State<Ios27EmptyStatePage> {
  final List<String> _items = [];

  bool get _isSymbolInCircle => widget.variant == 'Config=Symbol in Circle';
  bool get _isLargeSymbol => widget.variant == 'Config=Large Symbol';
  bool get _isTitleAndSubtitle => !_isSymbolInCircle && !_isLargeSymbol;

  Color get _tint => _isSymbolInCircle
      ? const Color(0xFFFF2D55)
      : _isLargeSymbol
      ? const Color(0xFFFFCC00)
      : const Color(0xFF0088FF);

  String get _message => _isSymbolInCircle
      ? 'No Reminders'
      : _isLargeSymbol
      ? 'VIP'
      : 'No Notes';

  String get _description => _isSymbolInCircle
      ? 'You’ve completed all tasks'
      : _isLargeSymbol
      ? 'Quickly access mail from important people in your VIP mailbox'
      : 'Start by adding a note';

  String get _actionLabel => _isSymbolInCircle
      ? 'New Reminder'
      : _isLargeSymbol
      ? 'Primary Action'
      : 'Create Note';

  String get _actionSemantics => _isSymbolInCircle
      ? '新建提醒'
      : _isLargeSymbol
      ? '主要操作'
      : '新建内容';

  Future<void> _openCreateDialog() async {
    var draft = '';
    final created = await showGlassDialog<String>(
      context: context,
      builder: (ctx) => GlassDialog(
        title: '新建内容',
        hasFields: true,
        actions: [
          GlassDialogAction('取消', onPressed: () => Navigator.of(ctx).pop()),
          GlassDialogAction(
            '保存',
            onPressed: () => Navigator.of(ctx).pop(
              draft.trim().isEmpty ? '$_actionLabel ${_items.length + 1}' : draft.trim(),
            ),
          ),
        ],
        child: GlassDialogTextField(
          placeholder: '输入标题',
          onChanged: (v) => draft = v,
        ),
      ),
    );
    if (created != null && mounted) {
      setState(() => _items.add(created));
    }
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final topInset = MediaQuery.paddingOf(context).top;
    final bottomInset = MediaQuery.paddingOf(context).bottom;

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
            if (_items.isNotEmpty)
              SingleChildScrollView(
                padding: EdgeInsets.fromLTRB(
                  Ios27Tokens.contentMargin,
                  topInset + 64,
                  Ios27Tokens.contentMargin,
                  bottomInset + 88,
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Ios27ListSection(
                      title: '已创建项目（点击移除可回到空状态）',
                      child: Ios27ListRows<int>(
                        items: List.generate(_items.length, (i) => i),
                        itemBuilder: (_, idx, _) => Ios27ListRow(
                          title: _items[idx],
                          detail: '移除',
                          disclosure: false,
                          onTap: () => setState(() => _items.removeAt(idx)),
                        ),
                      ),
                    ),
                  ],
                ),
              )
            else
              SafeArea(
                child: Padding(
                  padding: const EdgeInsets.fromLTRB(20, 54, 20, 20),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      // Large "Title" header shown on Title and Subtitle &
                      // Symbol in Circle; hidden on Large Symbol (`NativeExamplePage.kt` L452).
                      if (!_isLargeSymbol)
                        Padding(
                          padding: const EdgeInsets.only(top: 6),
                          child: Text(
                            'Title',
                            style: Ios27Tokens.largeTitle.copyWith(
                              fontWeight: FontWeight.w700,
                              color: colors.label,
                            ),
                          ),
                        ),
                      Expanded(
                        child: Center(
                          child: Padding(
                            padding: const EdgeInsets.symmetric(horizontal: 16),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                if (_isSymbolInCircle) ...[
                                  Container(
                                    width: 50,
                                    height: 50,
                                    decoration: BoxDecoration(
                                      shape: BoxShape.circle,
                                      color: _tint.withValues(alpha: 0.15),
                                    ),
                                    alignment: Alignment.center,
                                    child: Icon(
                                      Icons.check_rounded,
                                      size: 28,
                                      color: _tint,
                                    ),
                                  ),
                                  const SizedBox(height: 16),
                                ] else if (_isLargeSymbol) ...[
                                  Icon(
                                    Icons.star_rounded,
                                    size: 54,
                                    color: _tint,
                                  ),
                                  const SizedBox(height: 16),
                                ],
                                Text(
                                  _message,
                                  textAlign: TextAlign.center,
                                  style: Ios27Tokens.title2.copyWith(
                                    fontWeight: FontWeight.w700,
                                    color: _isTitleAndSubtitle
                                        ? colors.secondaryLabel
                                        : colors.label,
                                  ),
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  _description,
                                  textAlign: TextAlign.center,
                                  style: Ios27Tokens.subheadline.copyWith(
                                    color: colors.secondaryLabel,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                      GlassButton(
                        height: 52,
                        tint: _tint,
                        padding: EdgeInsets.zero,
                        semanticLabel: _actionSemantics,
                        onPressed: _openCreateDialog,
                        child: Text(
                          _actionLabel,
                          style: Ios27Tokens.headline.copyWith(
                            color: Colors.white,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            Positioned(
              top: 0,
              left: 0,
              right: 0,
              child: _buildListOrEmptyTopChrome(
                context: context,
                topInset: topInset,
                blurAlpha: 0.0,
                onBack: widget.onBack,
                showTrailingGroup: !_isLargeSymbol,
                onAction: (_) => _openCreateDialog(),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
