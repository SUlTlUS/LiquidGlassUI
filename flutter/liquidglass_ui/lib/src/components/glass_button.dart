import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../flclash/goo.dart';
import '../flclash/liquid_glass.dart';
import '../flclash/navigation_dock.dart';
import 'glass_theme.dart';

const List<BoxShadow> _lightGlassButtonShadows = [
  BoxShadow(color: Color(0x14000000), blurRadius: 14, offset: Offset(0, 4)),
];

const List<BoxShadow> _darkGlassButtonShadows = [
  BoxShadow(color: Color(0x33000000), blurRadius: 16, offset: Offset(0, 5)),
];

/// Interactive iOS 27 elastic Liquid Glass button corresponding to
/// `dev.liquidglass.GlassButton`.
///
/// Automatically participates in an enclosing [GlassButtonGroup] (Goo fusion)
/// when [gooEnabled] is true and the button does not apply a distinct custom
/// [tint] or [surfaceColor].
class GlassButton extends StatefulWidget {
  const GlassButton({
    super.key,
    required this.onPressed,
    required this.child,
    this.tint,
    this.surfaceColor,
    this.surfacePreset,
    this.height = 52.0,
    this.minWidth,
    this.width,
    this.padding = const EdgeInsets.symmetric(horizontal: 16),
    this.animatePress = true,
    this.enabled = true,
    this.gooEnabled = true,
    this.borderRadius,
    this.shadows,
    this.semanticLabel,
  });

  final VoidCallback? onPressed;
  final Widget child;

  /// Optional accent tint color (corresponding to `GlassButton(tint = ...)`).
  final Color? tint;

  /// Optional explicit glass surface tint override.
  final Color? surfaceColor;

  /// Optional glass material preset override (`null` follows
  /// [GlassSurfacePresetScope] / [GlassTheme.surfacePreset]).
  final GlassSurfacePreset? surfacePreset;

  final double height;
  final double? minWidth;
  final double? width;
  final EdgeInsetsGeometry padding;
  final bool animatePress;
  final bool enabled;
  final bool gooEnabled;
  final BorderRadius? borderRadius;
  final List<BoxShadow>? shadows;
  final String? semanticLabel;

  @override
  State<GlassButton> createState() => _GlassButtonState();
}

class _GlassButtonState extends State<GlassButton> {
  bool _pressed = false;

  bool get _isEnabled => widget.enabled && widget.onPressed != null;

  void _setPressed(bool value) {
    if (_pressed == value) return;
    setState(() => _pressed = value);
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final dark = colorScheme.brightness == Brightness.dark;
    final glassTheme = GlassTheme.maybeOf(context);
    final limitDrag = glassTheme?.limitButtonDrag ?? true;
    final inGoo = widget.gooEnabled && GooSurface.of(context);
    final hasCustomColor = widget.tint != null || widget.surfaceColor != null;
    final joinGooSurface = inGoo && !hasCustomColor && widget.borderRadius == null;

    final resolvedPreset =
        widget.surfacePreset ?? GlassSurfacePresetScope.of(context);
    var style = widget.tint != null
        ? LiquidGlassStyle.tinted(colorScheme, widget.tint!)
        : resolvedPreset.resolve(colorScheme);
    if (widget.surfaceColor != null) {
      style = style.copyWith(tint: widget.surfaceColor);
    }

    final foreground = widget.tint != null
        ? (ThemeData.estimateBrightnessForColor(widget.tint!) == Brightness.dark
              ? Colors.white
              : Colors.black)
        : colorScheme.onSurface;

    final effectiveShadows =
        widget.shadows ??
        (dark ? _darkGlassButtonShadows : _lightGlassButtonShadows);

    Widget body = ConstrainedBox(
      constraints: BoxConstraints(
        minHeight: widget.height,
        minWidth: widget.minWidth ?? widget.height,
      ),
      child: SizedBox(
        width: widget.width,
        height: widget.height,
        child: Padding(
          padding: widget.padding,
          child: Center(
            widthFactor: widget.width == null ? 1 : null,
            child: IconTheme.merge(
              data: IconThemeData(color: foreground),
              child: DefaultTextStyle.merge(
                style: TextStyle(
                  color: foreground,
                  fontSize: 16,
                  fontWeight: FontWeight.w500,
                ),
                child: widget.child,
              ),
            ),
          ),
        ),
      ),
    );

    if (joinGooSurface) {
      body = GooPane(child: body);
    } else {
      body = LiquidGlass(
        style: style,
        borderRadius: widget.borderRadius,
        shadows: effectiveShadows,
        pressed: _pressed && _isEnabled,
        child: body,
      );
    }

    Widget interactive = GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTapDown: _isEnabled ? (_) => _setPressed(true) : null,
      onTapUp: _isEnabled ? (_) => _setPressed(false) : null,
      onTapCancel: _isEnabled ? () => _setPressed(false) : null,
      onTap: _isEnabled
          ? () {
              HapticFeedback.selectionClick();
              widget.onPressed?.call();
            }
          : null,
      child: Opacity(
        opacity: _isEnabled ? 1.0 : 0.45,
        child: body,
      ),
    );

    if (widget.animatePress && _isEnabled) {
      interactive = ElasticPress(
        enabled: true,
        pullPastEdges: !limitDrag,
        maxPull: limitDrag ? null : 64.0,
        child: interactive,
      );
    }

    return Semantics(
      button: true,
      enabled: _isEnabled,
      label: widget.semanticLabel,
      child: interactive,
    );
  }
}

/// Fused Goo group corresponding to `dev.liquidglass.GlassButtonGroup`.
///
/// Adjacent [GlassButton] widgets placed in a row inside this group merge into
/// one smooth-min Liquid Glass surface when pressed or dragged together.
class GlassButtonGroup extends StatelessWidget {
  const GlassButtonGroup({
    super.key,
    required this.child,
    this.glass,
    this.color,
    this.shadows,
  });

  final Widget child;
  final LiquidGlassStyle? glass;
  final Color? color;
  final List<BoxShadow>? shadows;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final dark = colorScheme.brightness == Brightness.dark;
    final style =
        glass ?? GlassSurfacePresetScope.of(context).resolve(colorScheme);
    return GooSurface(
      glass: style,
      color: color ?? colorScheme.surfaceContainerHigh,
      shadows:
          shadows ?? (dark ? _darkGlassButtonShadows : _lightGlassButtonShadows),
      child: child,
    );
  }
}
