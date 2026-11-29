import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../flclash/icons/icons.dart';
import '../flclash/liquid_glass.dart';
import '../flclash/shape.dart';
import 'ios27_layout.dart';

/// Four-state audio listening mode matching `dev.liquidglass.components.ListeningMode`.
enum ListeningMode {
  off('关闭', AppGlyphs.block),
  transparency('通透', AppGlyphs.sun),
  adaptive('自适应', AppGlyphs.sparkle),
  noiseCancellation('降噪', AppGlyphs.verified);

  const ListeningMode(this.label, this.glyph);

  final String label;
  final Glyph glyph;
}

/// Four-mode segmented Liquid Glass selector matching
/// `dev.liquidglass.components.ListeningModeSelector`.
class ListeningModeSelector extends StatefulWidget {
  const ListeningModeSelector({
    super.key,
    required this.selected,
    required this.onSelected,
  });

  final ListeningMode selected;
  final ValueChanged<ListeningMode> onSelected;

  @override
  State<ListeningModeSelector> createState() => _ListeningModeSelectorState();
}

class _ListeningModeSelectorState extends State<ListeningModeSelector> {
  static const _modes = ListeningMode.values;
  bool _dragging = false;

  int get _selectedIndex => _modes.indexOf(widget.selected);

  void _selectForDx(double dx, double width) {
    if (width <= 0) return;
    final index = ((dx / width) * _modes.length)
        .floor()
        .clamp(0, _modes.length - 1);
    final target = _modes[index];
    if (target != widget.selected) {
      HapticFeedback.selectionClick();
      widget.onSelected(target);
    }
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final colorScheme = Theme.of(context).colorScheme;
    final dark = colors.dark;
    final trackColor = dark
        ? const Color(0xFF1C1C1E)
        : const Color(0xFFE5E5EA);

    return LayoutBuilder(
      builder: (context, constraints) {
        final width = constraints.maxWidth.isFinite
            ? constraints.maxWidth
            : 340.0;
        const padding = 4.0;
        final innerWidth = (width - padding * 2).clamp(1.0, double.infinity);
        final itemWidth = innerWidth / _modes.length;
        final indicatorLeft = padding + _selectedIndex * itemWidth;

        return GestureDetector(
          behavior: HitTestBehavior.opaque,
          onHorizontalDragStart: (d) {
            setState(() => _dragging = true);
            _selectForDx(d.localPosition.dx - padding, innerWidth);
          },
          onHorizontalDragUpdate: (d) {
            _selectForDx(d.localPosition.dx - padding, innerWidth);
          },
          onHorizontalDragEnd: (_) => setState(() => _dragging = false),
          onHorizontalDragCancel: () => setState(() => _dragging = false),
          child: Container(
            height: 70,
            decoration: BoxDecoration(
              color: trackColor,
              borderRadius: BorderRadius.circular(35),
            ),
            child: Stack(
              clipBehavior: Clip.none,
              children: [
                AnimatedPositioned(
                  duration: const Duration(milliseconds: 280),
                  curve: Curves.easeOutBack,
                  left: indicatorLeft,
                  top: padding,
                  width: itemWidth,
                  height: 70 - padding * 2,
                  child: AnimatedScale(
                    duration: const Duration(milliseconds: 160),
                    scale: _dragging ? 1.06 : 1.0,
                    child: LiquidGlassScope.of(context)
                        ? LiquidGlass(
                            style: LiquidGlassStyle.pill(colorScheme),
                            shadows: const [
                              BoxShadow(
                                color: Color(0x1E000000),
                                blurRadius: 12,
                                offset: Offset(0, 4),
                              ),
                            ],
                          )
                        : DecoratedBox(
                            decoration: ShapeDecoration(
                              color: colors.group,
                              shape: AppShape.full,
                            ),
                          ),
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.all(padding),
                  child: Row(
                    children: [
                      for (final mode in _modes)
                        Expanded(
                          child: InkWell(
                            borderRadius: BorderRadius.circular(31),
                            onTap: () {
                              HapticFeedback.selectionClick();
                              widget.onSelected(mode);
                            },
                            child: Semantics(
                              button: true,
                              selected: mode == widget.selected,
                              label: mode.label,
                              child: Column(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  AnimatedGlyph(
                                    glyph: mode.glyph,
                                    filled: mode == widget.selected,
                                  ),
                                  const SizedBox(height: 4),
                                  Text(
                                    mode.label,
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: Ios27Tokens.caption1.copyWith(
                                      fontWeight: mode == widget.selected
                                          ? FontWeight.w600
                                          : FontWeight.w400,
                                      color: mode == widget.selected
                                          ? colors.accent
                                          : colors.secondaryLabel,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}
