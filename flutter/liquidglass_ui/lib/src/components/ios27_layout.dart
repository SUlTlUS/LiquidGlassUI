import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../flclash/icons/icons.dart';
import 'glass_button.dart';
import 'glass_slider.dart';
import 'glass_switch.dart';

/// Exact iOS 27 layout & color tokens matching `dev.liquidglass.ios27.Ios27Tokens`.
abstract final class Ios27Tokens {
  static const double contentMargin = 16.0;
  static const double readableWidth = 672.0;
  static const double rowHeight = 52.0;
  static const double tallRowHeight = 68.0;
  static const double rowPadding = 16.0;
  static const double rowVerticalPadding = 11.0;
  static const double separatorInset = 16.0;
  static const double separatorHeight = 1.0;
  static const double sectionHeaderHeight = 42.0;
  static const double prominentHeaderHeight = 45.0;
  static const double extraProminentHeaderHeight = 48.0;
  static const double groupRadius = 26.0;
  static const double groupGap = 10.0;
  static const double compactHeaderHeight = 54.0;
  static const double leadingGap = 16.0;
  static const double trailingGap = 8.0;
  static const double iconSize = 30.0;
  static const double iconRadius = 7.0;
  static const double tallIconSize = 44.0;
  static const double tallIconRadius = 11.0;

  static const Color pageLight = Color(0xFFF2F2F7);
  static const Color groupLight = Color(0xFFFFFFFF);
  static const Color labelLight = Color(0xFF000000);
  static const Color secondaryLabelLight = Color(0x993C3C43);
  static const Color separatorLight = Color(0xFFE6E6E6);
  static const Color pressedLight = Color(0x1F767680);
  static const Color blueLight = Color(0xFF0088FF);
  static const Color greenLight = Color(0xFF34C759);
  static const Color orangeLight = Color(0xFFFF8D28);
  static const Color redLight = Color(0xFFFF383C);

  static const Color pageDark = Color(0xFF000000);
  static const Color groupDark = Color(0xFF000000);
  static const Color groupedSurfaceDark = Color(0xFF1C1C1E);
  static const Color labelDark = Color(0xFFFFFFFF);
  static const Color secondaryLabelDark = Color(0xB3EBEBF5);
  static const Color separatorDark = Color(0xFF1A1A1A);
  static const Color groupedSeparatorDark = Color(0xFF363638);
  static const Color pressedDark = Color(0x3D767680);
  static const Color blueDark = Color(0xFF0091FF);
  static const Color greenDark = Color(0xFF30D158);
  static const Color orangeDark = Color(0xFFFF9230);
  static const Color redDark = Color(0xFFFF4245);

  static const TextStyle largeTitle = TextStyle(
    fontSize: 34,
    height: 41 / 34,
    letterSpacing: 0.4,
    fontWeight: FontWeight.w700,
  );
  static const TextStyle title1 = TextStyle(
    fontSize: 28,
    height: 34 / 28,
    letterSpacing: 0.38,
    fontWeight: FontWeight.w400,
  );
  static const TextStyle title2 = TextStyle(
    fontSize: 22,
    height: 28 / 22,
    letterSpacing: -0.26,
    fontWeight: FontWeight.w600,
  );
  static const TextStyle title3 = TextStyle(
    fontSize: 20,
    height: 25 / 20,
    letterSpacing: -0.45,
    fontWeight: FontWeight.w400,
  );
  static const TextStyle headline = TextStyle(
    fontSize: 17,
    height: 22 / 17,
    letterSpacing: -0.43,
    fontWeight: FontWeight.w600,
  );
  static const TextStyle body = TextStyle(
    fontSize: 17,
    height: 22 / 17,
    letterSpacing: -0.43,
    fontWeight: FontWeight.w400,
  );
  static const TextStyle callout = TextStyle(
    fontSize: 16,
    height: 21 / 16,
    letterSpacing: -0.31,
    fontWeight: FontWeight.w400,
  );
  static const TextStyle subheadline = TextStyle(
    fontSize: 15,
    height: 20 / 15,
    letterSpacing: -0.23,
    fontWeight: FontWeight.w400,
  );
  static const TextStyle footnote = TextStyle(
    fontSize: 13,
    height: 18 / 13,
    letterSpacing: -0.08,
    fontWeight: FontWeight.w400,
  );
  static const TextStyle caption1 = TextStyle(
    fontSize: 12,
    height: 16 / 12,
    fontWeight: FontWeight.w400,
  );
  static const TextStyle caption2 = TextStyle(
    fontSize: 11,
    height: 13 / 11,
    letterSpacing: 0.06,
    fontWeight: FontWeight.w400,
  );
}

/// Page surface role matching `dev.liquidglass.ios27.Ios27PageSurface`.
enum Ios27PageSurface { grouped, plain, sliderReference }

/// Page and list color palette matching `dev.liquidglass.ios27.Ios27PageColors`.
@immutable
class Ios27PageColors {
  const Ios27PageColors({
    required this.page,
    required this.group,
    required this.label,
    required this.secondaryLabel,
    required this.separator,
    required this.pressed,
    required this.accent,
    required this.dark,
  });

  final Color page;
  final Color group;
  final Color label;
  final Color secondaryLabel;
  final Color separator;
  final Color pressed;
  final Color accent;
  final bool dark;

  @override
  bool operator ==(Object other) =>
      other is Ios27PageColors &&
      other.page == page &&
      other.group == group &&
      other.label == label &&
      other.secondaryLabel == secondaryLabel &&
      other.separator == separator &&
      other.pressed == pressed &&
      other.accent == accent &&
      other.dark == dark;

  @override
  int get hashCode => Object.hash(
    page,
    group,
    label,
    secondaryLabel,
    separator,
    pressed,
    accent,
    dark,
  );
}

Ios27PageColors ios27PageColors({
  required bool darkTheme,
  Ios27PageSurface surface = Ios27PageSurface.grouped,
  Color? accentOverride,
}) {
  if (darkTheme) {
    return Ios27PageColors(
      page: Ios27Tokens.pageDark,
      group: surface == Ios27PageSurface.sliderReference
          ? Ios27Tokens.groupDark
          : Ios27Tokens.groupedSurfaceDark,
      label: Ios27Tokens.labelDark,
      secondaryLabel: Ios27Tokens.secondaryLabelDark,
      separator: surface == Ios27PageSurface.sliderReference
          ? Ios27Tokens.separatorDark
          : Ios27Tokens.groupedSeparatorDark,
      pressed: Ios27Tokens.pressedDark,
      accent: accentOverride ?? Ios27Tokens.blueDark,
      dark: true,
    );
  }
  return Ios27PageColors(
    page: surface == Ios27PageSurface.plain
        ? Ios27Tokens.groupLight
        : Ios27Tokens.pageLight,
    group: Ios27Tokens.groupLight,
    label: Ios27Tokens.labelLight,
    secondaryLabel: Ios27Tokens.secondaryLabelLight,
    separator: Ios27Tokens.separatorLight,
    pressed: Ios27Tokens.pressedLight,
    accent: accentOverride ?? Ios27Tokens.blueLight,
    dark: false,
  );
}

/// Provides [Ios27PageColors] without overriding Material [ThemeData], matching
/// `dev.liquidglass.ios27.Ios27PageTheme`.
class Ios27PageTheme extends InheritedWidget {
  Ios27PageTheme({
    super.key,
    required bool darkTheme,
    Ios27PageSurface surface = Ios27PageSurface.grouped,
    Color? accentColor,
    required super.child,
  }) : colors = ios27PageColors(
         darkTheme: darkTheme,
         surface: surface,
         accentOverride: accentColor,
       );

  final Ios27PageColors colors;

  static Ios27PageColors of(BuildContext context) {
    final scope = context.dependOnInheritedWidgetOfExactType<Ios27PageTheme>();
    if (scope != null) return scope.colors;
    final dark = Theme.of(context).brightness == Brightness.dark;
    return ios27PageColors(darkTheme: dark);
  }

  @override
  bool updateShouldNotify(Ios27PageTheme oldWidget) =>
      colors != oldWidget.colors;
}

/// Section heading prominence matching `dev.liquidglass.ios27.Ios27SectionEmphasis`.
enum Ios27SectionEmphasis { nested, prominent, extraProminent }

/// Centered readable-width column container matching `Ios27PageContent`.
class Ios27PageContent extends StatelessWidget {
  const Ios27PageContent({
    super.key,
    this.horizontalPadding = Ios27Tokens.contentMargin,
    required this.children,
  });

  final double horizontalPadding;
  final List<Widget> children;

  @override
  Widget build(BuildContext context) {
    return Align(
      alignment: Alignment.topCenter,
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: Ios27Tokens.readableWidth),
        child: Padding(
          padding: EdgeInsets.symmetric(horizontal: horizontalPadding),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              for (var i = 0; i < children.length; i++) ...[
                if (i > 0) const SizedBox(height: Ios27Tokens.groupGap),
                children[i],
              ],
            ],
          ),
        ),
      ),
    );
  }
}

/// Large or compact page header matching `dev.liquidglass.ios27.Ios27PageHeader`.
class Ios27PageHeader extends StatelessWidget {
  const Ios27PageHeader({
    super.key,
    required this.title,
    this.subtitle,
    this.compact = false,
  });

  final String title;
  final String? subtitle;
  final bool compact;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    if (compact) {
      return Container(
        constraints: const BoxConstraints(
          minHeight: Ios27Tokens.compactHeaderHeight,
        ),
        padding: const EdgeInsets.only(bottom: 10),
        alignment: Alignment.center,
        child: Text(
          title,
          style: Ios27Tokens.headline.copyWith(color: colors.label),
        ),
      );
    }
    return Padding(
      padding: const EdgeInsets.only(top: 16, bottom: 4),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            title,
            style: Ios27Tokens.largeTitle.copyWith(color: colors.label),
          ),
          if (subtitle != null) ...[
            const SizedBox(height: 8),
            Text(
              subtitle!,
              style: Ios27Tokens.subheadline.copyWith(
                color: colors.secondaryLabel,
              ),
            ),
          ],
        ],
      ),
    );
  }
}

/// Opaque 26dp rounded grouped list section matching `Ios27ListSection`.
class Ios27ListSection extends StatelessWidget {
  const Ios27ListSection({
    super.key,
    this.title,
    this.footer,
    this.emphasis = Ios27SectionEmphasis.nested,
    this.fullWidth = false,
    required this.child,
  });

  final String? title;
  final String? footer;
  final Ios27SectionEmphasis emphasis;
  final bool fullWidth;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final headerStyle = switch (emphasis) {
      Ios27SectionEmphasis.nested => Ios27Tokens.footnote.copyWith(
        color: colors.secondaryLabel,
        fontWeight: FontWeight.w500,
      ),
      Ios27SectionEmphasis.prominent => Ios27Tokens.headline.copyWith(
        color: colors.label,
      ),
      Ios27SectionEmphasis.extraProminent => Ios27Tokens.title2.copyWith(
        color: colors.label,
      ),
    };
    final radius = fullWidth ? BorderRadius.zero : BorderRadius.circular(Ios27Tokens.groupRadius);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (title != null)
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 10, 16, 8),
            child: Text(title!, style: headerStyle),
          ),
        Material(
          color: colors.group,
          borderRadius: radius,
          clipBehavior: Clip.antiAlias,
          child: child,
        ),
        if (footer != null)
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 4),
            child: Text(
              footer!,
              style: Ios27Tokens.footnote.copyWith(color: colors.secondaryLabel),
            ),
          ),
      ],
    );
  }
}

/// Joins rows inside [Ios27ListSection] with 16dp inset separators between rows
/// only (never above the first row), matching `Ios27ListRows`.
class Ios27ListRows<T> extends StatelessWidget {
  const Ios27ListRows({
    super.key,
    required this.items,
    required this.itemBuilder,
  });

  final List<T> items;
  final Widget Function(BuildContext context, T item, int index) itemBuilder;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (var i = 0; i < items.length; i++) ...[
          if (i > 0) const Ios27ListDivider(),
          itemBuilder(context, items[i], i),
        ],
      ],
    );
  }
}

/// 1dp separator inset 16dp on both sides matching `Ios27ListDivider`.
class Ios27ListDivider extends StatelessWidget {
  const Ios27ListDivider({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return Divider(
      height: Ios27Tokens.separatorHeight,
      thickness: Ios27Tokens.separatorHeight,
      indent: Ios27Tokens.separatorInset,
      endIndent: Ios27Tokens.separatorInset,
      color: colors.separator,
    );
  }
}

/// Standard 52dp / tall 68dp grouped list row matching `Ios27ListRow`.
class Ios27ListRow extends StatelessWidget {
  const Ios27ListRow({
    super.key,
    required this.title,
    this.subtitle,
    this.detail,
    this.leading,
    this.trailing,
    this.disclosure,
    this.destructive = false,
    this.onTap,
  });

  final String title;
  final String? subtitle;
  final String? detail;
  final Widget? leading;
  final Widget? trailing;
  final bool? disclosure;
  final bool destructive;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final showChevron = disclosure ?? (onTap != null && trailing == null);
    final minHeight = subtitle != null
        ? Ios27Tokens.tallRowHeight
        : Ios27Tokens.rowHeight;
    final titleColor = destructive
        ? (colors.dark ? Ios27Tokens.redDark : Ios27Tokens.redLight)
        : colors.label;

    final row = ConstrainedBox(
      constraints: BoxConstraints(minHeight: minHeight),
      child: Padding(
        padding: const EdgeInsets.symmetric(
          horizontal: Ios27Tokens.rowPadding,
          vertical: Ios27Tokens.rowVerticalPadding,
        ),
        child: Row(
          children: [
            if (leading != null) ...[
              leading!,
              const SizedBox(width: Ios27Tokens.leadingGap),
            ],
            Expanded(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: Ios27Tokens.body.copyWith(color: titleColor),
                  ),
                  if (subtitle != null) ...[
                    const SizedBox(height: 2),
                    Text(
                      subtitle!,
                      style: Ios27Tokens.footnote.copyWith(
                        color: colors.secondaryLabel,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            if (detail != null) ...[
              const SizedBox(width: Ios27Tokens.trailingGap),
              Text(
                detail!,
                style: Ios27Tokens.body.copyWith(color: colors.secondaryLabel),
              ),
            ],
            if (trailing != null) ...[
              const SizedBox(width: Ios27Tokens.trailingGap),
              trailing!,
            ],
            if (showChevron) ...[
              const SizedBox(width: 6),
              GlyphIcon(
                AppGlyphs.chevronForward,
                size: 16,
                color: colors.secondaryLabel,
              ),
            ],
          ],
        ),
      ),
    );

    if (onTap == null) return row;
    return InkWell(
      onTap: onTap,
      splashColor: Colors.transparent,
      highlightColor: colors.pressed,
      child: row,
    );
  }
}

/// Rounded icon tile matching `dev.liquidglass.ios27.Ios27IconTile`.
class Ios27IconTile extends StatelessWidget {
  const Ios27IconTile({
    super.key,
    required this.color,
    this.tall = false,
    required this.child,
  });

  final Color color;
  final bool tall;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    final size = tall ? Ios27Tokens.tallIconSize : Ios27Tokens.iconSize;
    final radius = tall ? Ios27Tokens.tallIconRadius : Ios27Tokens.iconRadius;
    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        color: color,
        borderRadius: BorderRadius.circular(radius),
      ),
      alignment: Alignment.center,
      child: child,
    );
  }
}

/// 52dp row hosting [GlassSwitch], matching `Ios27SwitchRow`.
class Ios27SwitchRow extends StatelessWidget {
  const Ios27SwitchRow({
    super.key,
    required this.title,
    this.subtitle,
    required this.checked,
    required this.onChanged,
    this.style = GlassSwitchStyle.elongated,
  });

  final String title;
  final String? subtitle;
  final bool checked;
  final ValueChanged<bool>? onChanged;
  final GlassSwitchStyle style;

  @override
  Widget build(BuildContext context) {
    return Ios27ListRow(
      title: title,
      subtitle: subtitle,
      disclosure: false,
      trailing: GlassSwitch(
        checked: checked,
        onChanged: onChanged,
        style: style,
        semanticLabel: title,
      ),
    );
  }
}

/// Slider row matching `Ios27SliderRow` (`Ios27InteractiveControls.kt`):
/// supports compact `showLabel: false` 52dp row, optional 32×50 min/max
/// [leading]/[trailing] symbols with 12dp gaps, and optional 5-dot reference
/// [ticks] drawn behind the slider knob.
class Ios27SliderRow extends StatelessWidget {
  const Ios27SliderRow({
    super.key,
    this.title,
    this.valueLabel,
    required this.value,
    required this.onChanged,
    this.onChangeEnd,
    this.min = 0.0,
    this.max = 1.0,
    this.showLabel = true,
    this.leading,
    this.trailing,
    this.ticks = false,
  });

  final String? title;
  final String? valueLabel;
  final double value;
  final ValueChanged<double>? onChanged;
  final ValueChanged<double>? onChangeEnd;
  final double min;
  final double max;
  final bool showLabel;
  final Widget? leading;
  final Widget? trailing;
  final bool ticks;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final sliderBox = Stack(
      alignment: Alignment.center,
      children: [
        if (ticks)
          Positioned.fill(
            child: CustomPaint(
              painter: _SliderTicksPainter(
                color: colors.dark
                    ? Colors.white.withValues(alpha: 0.24)
                    : Ios27Tokens.secondaryLabelLight.withValues(alpha: 0.18),
              ),
            ),
          ),
        GlassSlider(
          value: value,
          min: min,
          max: max,
          onChanged: onChanged,
          onChangeEnd: onChangeEnd,
          semanticLabel: title,
        ),
      ],
    );

    final trackRow = ConstrainedBox(
      constraints: const BoxConstraints(minHeight: Ios27Tokens.rowHeight),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          if (leading != null) ...[
            leading!,
            const SizedBox(width: 12),
          ],
          Expanded(child: sliderBox),
          if (trailing != null) ...[
            const SizedBox(width: 12),
            trailing!,
          ],
        ],
      ),
    );

    if (!showLabel) {
      return Padding(
        padding: const EdgeInsets.symmetric(horizontal: Ios27Tokens.rowPadding),
        child: trackRow,
      );
    }
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 10, 16, 6),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              if (title != null)
                Expanded(
                  child: Text(
                    title!,
                    style: Ios27Tokens.footnote.copyWith(color: colors.label),
                  ),
                ),
              if (valueLabel != null)
                Text(
                  valueLabel!,
                  style: Ios27Tokens.footnote.copyWith(
                    color: colors.secondaryLabel,
                  ),
                ),
            ],
          ),
          trackRow,
        ],
      ),
    );
  }
}

class _SliderTicksPainter extends CustomPainter {
  const _SliderTicksPainter({required this.color});

  final Color color;

  // Reference ticks from Ios27InteractiveControls.kt L38-46:
  // five 4dp dots at 18 + 53.5*i along a 250dp track, 9dp below track center.
  static const _stops = [18.0, 71.5, 125.0, 178.5, 232.0];

  @override
  void paint(Canvas canvas, Size size) {
    final y = size.height / 2 + 9.0;
    final paint = Paint()..color = color;
    for (final stop in _stops) {
      canvas.drawCircle(Offset(size.width * stop / 250.0, y), 2.0, paint);
    }
  }

  @override
  bool shouldRepaint(covariant _SliderTicksPainter oldDelegate) =>
      oldDelegate.color != color;
}

/// 92×32 iOS 27 Stepper capsule matching `Ios27StepperExample`.
class Ios27Stepper extends StatelessWidget {
  const Ios27Stepper({
    super.key,
    required this.value,
    required this.onChanged,
    this.min = 0,
    this.max = 99,
    this.step = 1,
  });

  final int value;
  final ValueChanged<int> onChanged;
  final int min;
  final int max;
  final int step;

  static const _leftShape = RoundedRectangleBorder(
    borderRadius: BorderRadius.horizontal(left: Radius.circular(16)),
  );
  static const _rightShape = RoundedRectangleBorder(
    borderRadius: BorderRadius.horizontal(right: Radius.circular(16)),
  );

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final surface = colors.pressed.withValues(alpha: colors.dark ? 0.24 : 0.08);
    final divider = colors.secondaryLabel.withValues(alpha: 0.3);
    final canDec = value > min;
    final canInc = value < max;

    return Semantics(
      label: 'Stepper',
      value: '$value',
      child: SizedBox(
        width: 92,
        height: 32,
        child: Material(
          color: surface,
          shape: const StadiumBorder(),
          clipBehavior: Clip.antiAlias,
          child: Row(
            children: [
              Expanded(
                child: InkWell(
                  customBorder: _leftShape,
                  splashColor: Colors.transparent,
                  highlightColor: colors.pressed,
                  onTap: canDec
                      ? () {
                          HapticFeedback.selectionClick();
                          onChanged((value - step).clamp(min, max));
                        }
                      : null,
                  child: SizedBox.expand(
                    child: Center(
                      child: Opacity(
                        opacity: canDec ? 1.0 : 0.35,
                        child: GlyphIcon(
                          AppGlyphs.remove,
                          size: 16,
                          color: colors.label,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
              Container(width: 1, height: 24, color: divider),
              Expanded(
                child: InkWell(
                  customBorder: _rightShape,
                  splashColor: Colors.transparent,
                  highlightColor: colors.pressed,
                  onTap: canInc
                      ? () {
                          HapticFeedback.selectionClick();
                          onChanged((value + step).clamp(min, max));
                        }
                      : null,
                  child: SizedBox.expand(
                    child: Center(
                      child: Opacity(
                        opacity: canInc ? 1.0 : 0.35,
                        child: GlyphIcon(
                          AppGlyphs.add,
                          size: 16,
                          color: colors.label,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Circular 44dp iOS 27 glass back button matching `Ios27BackButton`.
class Ios27BackButton extends StatelessWidget {
  const Ios27BackButton({
    super.key,
    required this.onPressed,
    this.semanticLabel = '返回',
  });

  final VoidCallback onPressed;
  final String semanticLabel;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return GlassButton(
      width: 44,
      height: 44,
      padding: EdgeInsets.zero,
      semanticLabel: semanticLabel,
      onPressed: onPressed,
      child: GlyphIcon(
        AppGlyphs.chevronBack,
        size: 20,
        color: colors.label,
      ),
    );
  }
}
