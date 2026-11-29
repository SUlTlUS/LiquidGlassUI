import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

const int _pickerGridColumns = 12;
const int _pickerGridRows = 10;
const int defaultColorPickerGridIndex = 6 * _pickerGridColumns + 3; // 75
const int defaultColorPickerSwatchIndex = 6;
const Color _pickerDefaultColor = Color(0xFFAF52DE);

const _pickerSheetRadius = BorderRadius.only(
  topLeft: Radius.circular(32),
  topRight: Radius.circular(32),
  bottomLeft: Radius.circular(38),
  bottomRight: Radius.circular(38),
);

/// Exact 120-color Figma swatch grid matching `Ios27ColorPickerDialog.kt`.
const List<Color> figmaPickerGridColors = [
  Color(0xFFFEFFFE), Color(0xFFEBEBEB), Color(0xFFD6D6D6), Color(0xFFC2C2C2),
  Color(0xFFADADAD), Color(0xFF999999), Color(0xFF858585), Color(0xFF707070),
  Color(0xFF5C5C5C), Color(0xFF474747), Color(0xFF333333), Color(0xFF000000),
  Color(0xFF00374A), Color(0xFF011D57), Color(0xFF11053B), Color(0xFF2E063D),
  Color(0xFF3C071B), Color(0xFF5C0701), Color(0xFF5A1C00), Color(0xFF583300),
  Color(0xFF563D00), Color(0xFF666100), Color(0xFF4F5504), Color(0xFF263E0F),
  Color(0xFF004D65), Color(0xFF012F7B), Color(0xFF1A0A52), Color(0xFF450D59),
  Color(0xFF551029), Color(0xFF831100), Color(0xFF7B2900), Color(0xFF7A4A00),
  Color(0xFF785800), Color(0xFF8D8602), Color(0xFF6F760A), Color(0xFF38571A),
  Color(0xFF016E8F), Color(0xFF0042A9), Color(0xFF2C0977), Color(0xFF61187C),
  Color(0xFF791A3D), Color(0xFFB51A00), Color(0xFFAD3E00), Color(0xFFA96800),
  Color(0xFFA67B01), Color(0xFFC4BC00), Color(0xFF9BA50E), Color(0xFF4E7A27),
  Color(0xFF008CB4), Color(0xFF0056D6), Color(0xFF371A94), Color(0xFF7A219E),
  Color(0xFF99244F), Color(0xFFE22400), Color(0xFFDA5100), Color(0xFFD38301),
  Color(0xFFD19D01), Color(0xFFF5EC00), Color(0xFFC3D117), Color(0xFF669D34),
  Color(0xFF00A1D8), Color(0xFF0061FD), Color(0xFF4D22B2), Color(0xFF982ABC),
  Color(0xFFB92D5D), Color(0xFFFF4015), Color(0xFFFF6A00), Color(0xFFFFAB01),
  Color(0xFFFCC700), Color(0xFFFEFB41), Color(0xFFD9EC37), Color(0xFF76BB40),
  Color(0xFF01C7FC), Color(0xFF3A87FD), Color(0xFF5E30EB), Color(0xFFBE38F3),
  Color(0xFFE63B7A), Color(0xFFFE6250), Color(0xFFFE8648), Color(0xFFFEB43F),
  Color(0xFFFECB3E), Color(0xFFFFF76B), Color(0xFFE4EF65), Color(0xFF96D35F),
  Color(0xFF52D6FC), Color(0xFF74A7FF), Color(0xFF864FFD), Color(0xFFD357FE),
  Color(0xFFEE719E), Color(0xFFFF8C82), Color(0xFFFEA57D), Color(0xFFFEC777),
  Color(0xFFFED977), Color(0xFFFFF994), Color(0xFFEAF28F), Color(0xFFB1DD8B),
  Color(0xFF93E3FC), Color(0xFFA7C6FF), Color(0xFFB18CFE), Color(0xFFE292FE),
  Color(0xFFF4A4C0), Color(0xFFFFB5AF), Color(0xFFFFC5AB), Color(0xFFFED9A8),
  Color(0xFFFDE4A8), Color(0xFFFFFBB9), Color(0xFFF1F7B7), Color(0xFFCDE8B5),
  Color(0xFFCBF0FF), Color(0xFFD2E2FE), Color(0xFFD8C9FE), Color(0xFFEFCAFE),
  Color(0xFFF9D3E0), Color(0xFFFFDAD8), Color(0xFFFFE2D6), Color(0xFFFEECD4),
  Color(0xFFFEF1D5), Color(0xFFFDFBDD), Color(0xFFF6FADB), Color(0xFFDEEED4),
];

Color colorPickerGridColor(int index) =>
    figmaPickerGridColors[index.clamp(0, figmaPickerGridColors.length - 1)];

List<Color> pickerSwatches(bool dark) => dark
    ? const [
        Color(0xFF30D158),
        Color(0xFFFFD600),
        Color(0xFFFF9230),
        Color(0xFFFF4245),
        Color(0xFFDB34F2),
        Color(0xFF0091FF),
        Color(0xFF6D7CFF),
        Color(0xFFFF375F),
        Color(0xFFB78A66),
      ]
    : const [
        Color(0xFF34C759),
        Color(0xFFFFCC00),
        Color(0xFFFF8D28),
        Color(0xFFFF383C),
        Color(0xFFCB30E0),
        Color(0xFF0088FF),
        Color(0xFF6155F5),
        Color(0xFFFF2D55),
        Color(0xFFAC7F5E),
      ];

Color resolvePickerColor({
  required bool dark,
  required int gridIndex,
  required int swatchIndex,
  Color? editedColor,
}) {
  if (editedColor != null) return editedColor;
  final swatches = pickerSwatches(dark);
  if (gridIndex == defaultColorPickerGridIndex &&
      swatchIndex == defaultColorPickerSwatchIndex) {
    return _pickerDefaultColor;
  }
  if (swatchIndex >= 0 && swatchIndex < swatches.length) {
    return swatches[swatchIndex];
  }
  return colorPickerGridColor(gridIndex);
}

Color _spectrumColor(double x, double y) {
  final hue = (y.clamp(0.0, 1.0) * 360.0) % 360.0;
  final pure = HSVColor.fromAHSV(1.0, hue, 1.0, 1.0).toColor();
  final cx = x.clamp(0.0, 1.0);
  if (cx <= 0.5) {
    return Color.lerp(Colors.white, pure, cx * 2.0)!;
  }
  return Color.lerp(pure, Colors.black, (cx - 0.5) * 2.0)!;
}

(double, double) _spectrumPosition(Color color) {
  final hsv = HSVColor.fromColor(color);
  final x = hsv.saturation < 0.999
      ? hsv.saturation * 0.5
      : 0.5 + (1.0 - hsv.value) * 0.5;
  return (x.clamp(0.0, 1.0), (hsv.hue / 360.0).clamp(0.0, 1.0));
}

/// Mirrors `Ios27ColorPickerDialog.kt` 1-to-1:
/// - 599dp floating refractive glass bottom sheet (`margin: 8/0/8/8`,
///   `top: 32dp`, `bottom: 38dp`, scrim `#29293A @ 23% / 52%`).
/// - Header (`Eyedropper`, `Colors`, `Close`).
/// - Segmented tabs (`Grid` / `Spectrum` / `Sliders`).
/// - 12×10 Figma 120-color Grid, 96-strip HSV Spectrum, and RGB + Display P3
///   Hex Sliders.
/// - `OPACITY` checkerboard + gradient track + `%` readout box.
/// - Divider + `75×75dp` preview + 9 iOS 27 preset swatches + `+` button.
class Ios27ColorPickerDialog extends StatefulWidget {
  const Ios27ColorPickerDialog({
    super.key,
    required this.visible,
    required this.selectedGridIndex,
    required this.selectedSwatchIndex,
    required this.opacity,
    required this.editedColor,
    required this.onGridSelected,
    required this.onSwatchSelected,
    required this.onEditedColorChanged,
    required this.onOpacityChange,
    required this.onDismiss,
  });

  final bool visible;
  final int selectedGridIndex;
  final int selectedSwatchIndex;
  final double opacity;
  final Color? editedColor;
  final ValueChanged<int> onGridSelected;
  final ValueChanged<int> onSwatchSelected;
  final ValueChanged<Color?> onEditedColorChanged;
  final ValueChanged<double> onOpacityChange;
  final VoidCallback onDismiss;

  @override
  State<Ios27ColorPickerDialog> createState() => _Ios27ColorPickerDialogState();
}

class _Ios27ColorPickerDialogState extends State<Ios27ColorPickerDialog> {
  int _pickerMode = 0; // 0 = Grid, 1 = Spectrum, 2 = Sliders

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final dark = colors.dark;
    final media = MediaQuery.of(context);
    final maxAllowedHeight = math.max(
      360.0,
      media.size.height - media.padding.top - 16.0,
    );
    final sheetHeight = math.min(599.0, maxAllowedHeight);
    final swatches = pickerSwatches(dark);
    final selectedColor = resolvePickerColor(
      dark: dark,
      gridIndex: widget.selectedGridIndex,
      swatchIndex: widget.selectedSwatchIndex,
      editedColor: widget.editedColor,
    );
    final chromeIconColor = colors.label.withValues(alpha: 0.6);
    final segmentedTrackColor = dark
        ? const Color(0xFF303033)
        : const Color(0xFFDCDCDD);
    final segmentedSelectedColor = dark
        ? const Color(0xFF676769)
        : Colors.white;
    final addButtonColor = dark
        ? const Color(0xFF3C3C3F)
        : const Color(0xFFD4D4D4);
    final dimColor = const Color(0xFF29293A).withValues(
      alpha: dark ? 0.52 : 0.23,
    );

    // Responsive picker body height so even short viewports never overflow.
    final contentHeight = math.max(180.0, sheetHeight - 291.0).clamp(180.0, 296.0);

    return GlassModal(
      visible: widget.visible,
      transition: GlassModalTransition.bottomSheet,
      useSafeArea: false,
      margin: const EdgeInsets.fromLTRB(8, 0, 8, 8),
      alignment: Alignment.bottomCenter,
      solidSurface: false,
      scrimColor: dimColor,
      borderRadius: _pickerSheetRadius,
      title: '颜色选择器弹窗',
      onDismissRequest: widget.onDismiss,
      child: SizedBox(
        width: double.infinity,
        height: sheetHeight,
        child: Padding(
          padding: const EdgeInsets.fromLTRB(16, 4, 16, 0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              // 1. Header (49dp): Eyedropper | Colors | Close
              SizedBox(
                height: 49,
                child: Row(
                  children: [
                    Semantics(
                      button: true,
                      label: '吸管取色',
                      child: InkWell(
                        borderRadius: BorderRadius.circular(12),
                        onTap: () {},
                        child: SizedBox(
                          width: 32,
                          height: 44,
                          child: Icon(
                            Icons.colorize_rounded,
                            size: 22,
                            color: chromeIconColor,
                          ),
                        ),
                      ),
                    ),
                    Expanded(
                      child: Center(
                        child: Text(
                          'Colors',
                          style: TextStyle(
                            fontSize: 17,
                            height: 22 / 17,
                            fontWeight: FontWeight.w400,
                            color: colors.label,
                          ),
                        ),
                      ),
                    ),
                    Semantics(
                      button: true,
                      label: '关闭颜色选择器',
                      child: InkWell(
                        borderRadius: BorderRadius.circular(12),
                        onTap: widget.onDismiss,
                        child: SizedBox(
                          width: 32,
                          height: 44,
                          child: Icon(
                            Icons.close_rounded,
                            size: 22,
                            color: chromeIconColor,
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),

              // 2. Segmented control (44dp slot, 32dp pill)
              SizedBox(
                height: 44,
                child: Align(
                  alignment: Alignment.topCenter,
                  child: Container(
                    height: 32,
                    padding: const EdgeInsets.all(2),
                    decoration: BoxDecoration(
                      color: segmentedTrackColor,
                      borderRadius: BorderRadius.circular(16),
                    ),
                    child: Row(
                      children: [
                        for (final (index, label) in const [
                          (0, 'Grid'),
                          (1, 'Spectrum'),
                          (2, 'Sliders'),
                        ])
                          Expanded(
                            child: GestureDetector(
                              behavior: HitTestBehavior.opaque,
                              onTap: () => setState(() => _pickerMode = index),
                              child: AnimatedContainer(
                                duration: const Duration(milliseconds: 180),
                                curve: Curves.easeOutCubic,
                                decoration: BoxDecoration(
                                  color: index == _pickerMode
                                      ? segmentedSelectedColor
                                      : Colors.transparent,
                                  borderRadius: BorderRadius.circular(14),
                                ),
                                alignment: Alignment.center,
                                child: Text(
                                  label,
                                  style: TextStyle(
                                    fontSize: 13.33,
                                    height: 18 / 13.33,
                                    fontWeight: index == _pickerMode
                                        ? FontWeight.w500
                                        : FontWeight.w400,
                                    color: colors.label,
                                  ),
                                ),
                              ),
                            ),
                          ),
                      ],
                    ),
                  ),
                ),
              ),

              // 3. Picker body (Grid / Spectrum / Sliders) — 296dp
              SizedBox(
                height: contentHeight,
                child: switch (_pickerMode) {
                  0 => _PickerGrid(
                    selectedIndex: widget.editedColor == null
                        ? widget.selectedGridIndex
                        : -1,
                    onSelected: (index) {
                      widget.onEditedColorChanged(null);
                      widget.onGridSelected(index);
                    },
                  ),
                  1 => _PickerSpectrum(
                    color: selectedColor,
                    onColorChange: widget.onEditedColorChanged,
                  ),
                  _ => _PickerSliders(
                    color: selectedColor,
                    dark: dark,
                    onColorChange: widget.onEditedColorChanged,
                  ),
                },
              ),

              // 4. OPACITY section (95dp)
              SizedBox(
                height: 95,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const SizedBox(height: 15),
                    Text(
                      'OPACITY',
                      style: TextStyle(
                        fontSize: 13,
                        height: 20 / 13,
                        fontWeight: FontWeight.w500,
                        color: colors.label,
                      ),
                    ),
                    const SizedBox(height: 4),
                    SizedBox(
                      height: 34,
                      child: Row(
                        children: [
                          Expanded(
                            child: _OpacityTrack(
                              color: selectedColor,
                              opacity: widget.opacity,
                              onOpacityChange: widget.onOpacityChange,
                            ),
                          ),
                          const SizedBox(width: 11),
                          Container(
                            width: 75,
                            height: 34,
                            decoration: BoxDecoration(
                              color: dark ? Colors.black : colors.group,
                              borderRadius: BorderRadius.circular(8),
                            ),
                            alignment: Alignment.center,
                            child: Text(
                              '${(widget.opacity * 100).round()}%',
                              style: TextStyle(
                                fontSize: 17,
                                height: 22 / 17,
                                color: colors.label,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),

              // 5. Swatches footer (95dp)
              SizedBox(
                height: 95,
                child: Column(
                  children: [
                    Container(
                      height: 1,
                      color: dark
                          ? const Color(0xFF2E2E30)
                          : const Color(0xFFD1D1D2),
                    ),
                    const SizedBox(height: 19),
                    Row(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Container(
                          width: 75,
                          height: 75,
                          decoration: BoxDecoration(
                            color: selectedColor.withValues(
                              alpha: widget.opacity.clamp(0.0, 1.0),
                            ),
                            borderRadius: BorderRadius.circular(10),
                          ),
                        ),
                        const SizedBox(width: 24),
                        Expanded(
                          child: Column(
                            children: [
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  for (var i = 0; i < 5; i++)
                                    _PickerSwatch(
                                      color: swatches[i],
                                      selected:
                                          widget.editedColor == null &&
                                          widget.selectedSwatchIndex == i,
                                      label: '预设颜色 ${i + 1}',
                                      onTap: () {
                                        widget.onEditedColorChanged(null);
                                        widget.onSwatchSelected(i);
                                      },
                                    ),
                                ],
                              ),
                              const SizedBox(height: 15),
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  for (var i = 5; i < swatches.length; i++)
                                    _PickerSwatch(
                                      color: swatches[i],
                                      selected:
                                          widget.editedColor == null &&
                                          widget.selectedSwatchIndex == i,
                                      label: '预设颜色 ${i + 1}',
                                      onTap: () {
                                        widget.onEditedColorChanged(null);
                                        widget.onSwatchSelected(i);
                                      },
                                    ),
                                  Semantics(
                                    button: true,
                                    label: '添加颜色',
                                    child: GestureDetector(
                                      onTap: () {},
                                      child: Container(
                                        width: 30,
                                        height: 30,
                                        decoration: BoxDecoration(
                                          color: addButtonColor,
                                          shape: BoxShape.circle,
                                        ),
                                        alignment: Alignment.center,
                                        child: CustomPaint(
                                          size: const Size.square(14.66),
                                          painter: _PlusIconPainter(
                                            color: colors.label,
                                          ),
                                        ),
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _PickerGrid extends StatelessWidget {
  const _PickerGrid({
    required this.selectedIndex,
    required this.onSelected,
  });

  final int selectedIndex;
  final ValueChanged<int> onSelected;

  @override
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(10),
      child: Column(
        children: [
          for (var row = 0; row < _pickerGridRows; row++)
            Expanded(
              child: Row(
                children: [
                  for (var col = 0; col < _pickerGridColumns; col++)
                    Expanded(
                      child: GestureDetector(
                        behavior: HitTestBehavior.opaque,
                        onTap: () => onSelected(row * _pickerGridColumns + col),
                        child: Container(
                          color: colorPickerGridColor(
                            row * _pickerGridColumns + col,
                          ),
                          child: selectedIndex == row * _pickerGridColumns + col
                              ? Container(
                                  decoration: BoxDecoration(
                                    border: Border.all(
                                      color: Colors.white,
                                      width: 3,
                                    ),
                                  ),
                                )
                              : null,
                        ),
                      ),
                    ),
                ],
              ),
            ),
        ],
      ),
    );
  }
}

class _PickerSpectrum extends StatelessWidget {
  const _PickerSpectrum({
    required this.color,
    required this.onColorChange,
  });

  final Color color;
  final ValueChanged<Color> onColorChange;

  @override
  Widget build(BuildContext context) {
    final (mx, my) = _spectrumPosition(color);
    return LayoutBuilder(
      builder: (context, constraints) {
        final w = math.max(1.0, constraints.maxWidth);
        final h = math.max(1.0, constraints.maxHeight);
        void pick(Offset p) => onColorChange(_spectrumColor(p.dx / w, p.dy / h));

        return ClipRRect(
          borderRadius: BorderRadius.circular(10),
          child: GestureDetector(
            behavior: HitTestBehavior.opaque,
            onTapDown: (d) => pick(d.localPosition),
            onPanUpdate: (d) => pick(d.localPosition),
            child: Stack(
              fit: StackFit.expand,
              children: [
                const CustomPaint(painter: _SpectrumPainter()),
                Positioned(
                  left: (w * mx - 14).clamp(0.0, math.max(0.0, w - 28)),
                  top: (h * my - 14).clamp(0.0, math.max(0.0, h - 28)),
                  child: Container(
                    width: 28,
                    height: 28,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      border: Border.all(color: Colors.white, width: 3),
                      boxShadow: const [
                        BoxShadow(color: Color(0x47000000), spreadRadius: 1),
                      ],
                    ),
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

class _SpectrumPainter extends CustomPainter {
  const _SpectrumPainter();

  @override
  void paint(Canvas canvas, Size size) {
    const strips = 96;
    final stripHeight = size.height / strips;
    for (var i = 0; i < strips; i++) {
      final y = i / (strips - 1);
      final hue = (y * 360.0) % 360.0;
      final pure = HSVColor.fromAHSV(1.0, hue, 1.0, 1.0).toColor();
      final rect = Rect.fromLTWH(0, i * stripHeight, size.width, stripHeight + 1);
      final paint = Paint()
        ..shader = LinearGradient(
          colors: [Colors.white, pure, Colors.black],
          stops: const [0.0, 0.5, 1.0],
        ).createShader(rect);
      canvas.drawRect(rect, paint);
    }
  }

  @override
  bool shouldRepaint(covariant _SpectrumPainter oldDelegate) => false;
}

class _PickerSliders extends StatelessWidget {
  const _PickerSliders({
    required this.color,
    required this.dark,
    required this.onColorChange,
  });

  final Color color;
  final bool dark;
  final ValueChanged<Color> onColorChange;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final r = (color.r * 255).round().clamp(0, 255);
    final g = (color.g * 255).round().clamp(0, 255);
    final b = (color.b * 255).round().clamp(0, 255);
    final hex =
        '${r.toRadixString(16).padLeft(2, '0')}${g.toRadixString(16).padLeft(2, '0')}${b.toRadixString(16).padLeft(2, '0')}'
            .toUpperCase();

    return SingleChildScrollView(
      physics: const ClampingScrollPhysics(),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          _PickerRgbSlider(
            label: 'RED',
            channel: 0,
            color: color,
            dark: dark,
            onColorChange: onColorChange,
          ),
          const SizedBox(height: 6),
          _PickerRgbSlider(
            label: 'GREEN',
            channel: 1,
            color: color,
            dark: dark,
            onColorChange: onColorChange,
          ),
          const SizedBox(height: 6),
          _PickerRgbSlider(
            label: 'BLUE',
            channel: 2,
            color: color,
            dark: dark,
            onColorChange: onColorChange,
          ),
          const SizedBox(height: 12),
          SizedBox(
            height: 34,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                Flexible(
                  child: Text(
                    'Display P3 Hex Color #',
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      fontSize: 13.33,
                      height: 18 / 13.33,
                      color: colors.accent,
                    ),
                  ),
                ),
                const SizedBox(width: 10),
                Container(
                  width: 92,
                  height: 34,
                  decoration: BoxDecoration(
                    color: dark ? Colors.black : colors.group,
                    borderRadius: BorderRadius.circular(8),
                  ),
                  alignment: Alignment.center,
                  child: Text(
                    hex,
                    style: TextStyle(
                      fontSize: 17,
                      height: 22 / 17,
                      color: colors.label,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _PickerRgbSlider extends StatelessWidget {
  const _PickerRgbSlider({
    required this.label,
    required this.channel,
    required this.color,
    required this.dark,
    required this.onColorChange,
  });

  final String label;
  final int channel;
  final Color color;
  final bool dark;
  final ValueChanged<Color> onColorChange;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final channels = [color.r, color.g, color.b];
    final value = channels[channel].clamp(0.0, 1.0);
    final start = [...channels]..[channel] = 0.0;
    final end = [...channels]..[channel] = 1.0;
    final startColor = Color.from(
      alpha: 1,
      red: start[0],
      green: start[1],
      blue: start[2],
    );
    final endColor = Color.from(
      alpha: 1,
      red: end[0],
      green: end[1],
      blue: end[2],
    );

    void update(double nextVal) {
      final updated = [...channels]..[channel] = nextVal.clamp(0.0, 1.0);
      onColorChange(
        Color.from(alpha: 1, red: updated[0], green: updated[1], blue: updated[2]),
      );
    }

    return SizedBox(
      height: 61,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            height: 20,
            child: Text(
              label,
              style: TextStyle(
                fontSize: 13,
                height: 20 / 13,
                fontWeight: FontWeight.w500,
                color: colors.label,
              ),
            ),
          ),
          const SizedBox(height: 4),
          SizedBox(
            height: 34,
            child: Row(
              children: [
                Expanded(
                  child: LayoutBuilder(
                    builder: (context, constraints) {
                      final w = math.max(34.0, constraints.maxWidth);
                      final travel = math.max(1.0, w - 34.0);
                      return ClipRRect(
                        borderRadius: BorderRadius.circular(17),
                        child: GestureDetector(
                          behavior: HitTestBehavior.opaque,
                          onTapDown: (d) =>
                              update((d.localPosition.dx - 17) / travel),
                          onHorizontalDragUpdate: (d) =>
                              update((d.localPosition.dx - 17) / travel),
                          child: Container(
                            decoration: BoxDecoration(
                              gradient: LinearGradient(
                                colors: [startColor, endColor],
                              ),
                            ),
                            child: Stack(
                              children: [
                                Positioned(
                                  left: travel * value,
                                  top: 0,
                                  child: Container(
                                    width: 34,
                                    height: 34,
                                    decoration: BoxDecoration(
                                      color: color,
                                      shape: BoxShape.circle,
                                      border: Border.all(
                                        color: Colors.white,
                                        width: 3,
                                      ),
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      );
                    },
                  ),
                ),
                const SizedBox(width: 11),
                Container(
                  width: 75,
                  height: 34,
                  decoration: BoxDecoration(
                    color: dark ? Colors.black : colors.group,
                    borderRadius: BorderRadius.circular(8),
                  ),
                  alignment: Alignment.center,
                  child: Text(
                    '${(value * 255).round()}',
                    style: TextStyle(
                      fontSize: 17,
                      height: 22 / 17,
                      color: colors.label,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _OpacityTrack extends StatelessWidget {
  const _OpacityTrack({
    required this.color,
    required this.opacity,
    required this.onOpacityChange,
  });

  final Color color;
  final double opacity;
  final ValueChanged<double> onOpacityChange;

  @override
  Widget build(BuildContext context) {
    final clamped = opacity.clamp(0.0, 1.0);
    return LayoutBuilder(
      builder: (context, constraints) {
        final w = math.max(34.0, constraints.maxWidth);
        final travel = math.max(1.0, w - 34.0);
        void update(double dx) =>
            onOpacityChange(((dx - 17) / travel).clamp(0.0, 1.0));

        return ClipRRect(
          borderRadius: BorderRadius.circular(17),
          child: GestureDetector(
            behavior: HitTestBehavior.opaque,
            onTapDown: (d) => update(d.localPosition.dx),
            onHorizontalDragUpdate: (d) => update(d.localPosition.dx),
            child: CustomPaint(
              painter: _OpacityTrackPainter(color: color),
              child: Stack(
                children: [
                  Positioned(
                    left: travel * clamped,
                    top: 0,
                    child: Container(
                      width: 34,
                      height: 34,
                      decoration: BoxDecoration(
                        color: color,
                        shape: BoxShape.circle,
                        border: Border.all(color: Colors.white, width: 3),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}

class _OpacityTrackPainter extends CustomPainter {
  const _OpacityTrackPainter({required this.color});

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    const tile = 12.0;
    final cols = (size.width / tile).ceil();
    final rows = (size.height / tile).ceil();
    final blackPaint = Paint()..color = Colors.black;
    // Matches Ios27ColorPickerDialog.kt L428-440: black + transparent cells
    // reveal the refractive glass sheet underneath.
    for (var r = 0; r < rows; r++) {
      for (var c = 0; c < cols; c++) {
        if ((r + c).isOdd) {
          canvas.drawRect(Rect.fromLTWH(c * tile, r * tile, tile, tile), blackPaint);
        }
      }
    }
    final rect = Offset.zero & size;
    final gradPaint = Paint()
      ..shader = LinearGradient(
        stops: const [0.12, 0.8798077],
        colors: [color.withValues(alpha: 0), color],
      ).createShader(rect);
    canvas.drawRect(rect, gradPaint);
  }

  @override
  bool shouldRepaint(covariant _OpacityTrackPainter oldDelegate) =>
      oldDelegate.color != color;
}

class _PickerSwatch extends StatelessWidget {
  const _PickerSwatch({
    required this.color,
    required this.selected,
    required this.label,
    required this.onTap,
  });

  final Color color;
  final bool selected;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: true,
      selected: selected,
      label: label,
      child: GestureDetector(
        onTap: onTap,
        child: Container(
          width: 30,
          height: 30,
          decoration: BoxDecoration(color: color, shape: BoxShape.circle),
          alignment: Alignment.center,
          child: selected
              ? Container(
                  width: 22,
                  height: 22,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    border: Border.all(color: Colors.white, width: 2),
                  ),
                )
              : null,
        ),
      ),
    );
  }
}

class _PlusIconPainter extends CustomPainter {
  const _PlusIconPainter({required this.color});

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = color
      ..strokeWidth = 2.667
      ..strokeCap = StrokeCap.round;
    final inset = paint.strokeWidth / 2;
    canvas.drawLine(
      Offset(size.width / 2, inset),
      Offset(size.width / 2, size.height - inset),
      paint,
    );
    canvas.drawLine(
      Offset(inset, size.height / 2),
      Offset(size.width - inset, size.height / 2),
      paint,
    );
  }

  @override
  bool shouldRepaint(covariant _PlusIconPainter oldDelegate) =>
      oldDelegate.color != color;
}
