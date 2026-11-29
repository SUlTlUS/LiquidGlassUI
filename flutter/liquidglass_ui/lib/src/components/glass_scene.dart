import 'package:flutter/material.dart';

import '../flclash/liquid_glass.dart';
import '../flclash/shape.dart';
import 'glass_theme.dart';

/// Public alias for FlClash's iOS 27 optical glass style.
typedef GlassStyle = LiquidGlassStyle;

/// Single-capture Liquid Glass scene corresponding to `dev.liquidglass.GlassScene`.
///
/// Places [background] and [child] inside a single [LiquidGlassHost] so every
/// glass surface in [child] refracts what actually lies behind it in one pass.
class GlassScene extends StatelessWidget {
  const GlassScene({
    super.key,
    this.background,
    required this.child,
    this.enabled = true,
    this.quality,
  });

  final Widget? background;
  final Widget child;
  final bool enabled;
  final LiquidGlassQuality? quality;

  @override
  Widget build(BuildContext context) {
    final resolvedQuality =
        quality ?? GlassTheme.maybeOf(context)?.quality ?? LiquidGlassQuality.ultra;
    final content = background == null
        ? child
        : Stack(
            fit: StackFit.passthrough,
            children: [
              Positioned.fill(child: background!),
              child,
            ],
          );
    return LiquidGlassScope(
      enabled: enabled,
      quality: resolvedQuality,
      child: LiquidGlassHost(
        enabled: enabled,
        child: content,
      ),
    );
  }
}

/// Reusable iOS 27 glass surface corresponding to `dev.liquidglass.GlassPane`.
class GlassPane extends StatelessWidget {
  const GlassPane({
    super.key,
    this.style,
    this.borderRadius,
    this.cornerRadius,
    this.shadows = const [],
    this.pressed = false,
    this.glow,
    this.child,
  });

  final GlassStyle? style;
  final BorderRadius? borderRadius;
  final double? cornerRadius;
  final List<BoxShadow> shadows;
  final bool pressed;
  final LiquidGlassGlow? glow;
  final Widget? child;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final resolvedStyle = style ?? GlassStyle.regular(colorScheme);
    final resolvedRadius =
        borderRadius ??
        (cornerRadius != null ? AppRadius.all(cornerRadius!) : null);
    return LiquidGlass(
      style: resolvedStyle,
      borderRadius: resolvedRadius,
      shadows: shadows,
      pressed: pressed,
      glow: glow,
      child: child,
    );
  }
}
