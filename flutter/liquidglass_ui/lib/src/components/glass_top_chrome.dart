import 'dart:ui' as ui;

import 'package:flutter/material.dart';

import 'ios27_layout.dart';

/// Scroll-driven progressive top blur bar matching `ExampleTopChrome` /
/// `ProgressiveBlurContent`. Placed as a sibling above scrolling content.
class GlassTopChrome extends StatelessWidget {
  const GlassTopChrome({
    super.key,
    this.blurAlpha = 1.0,
    this.height,
    this.surfaceColor,
    this.child,
  });

  final double blurAlpha;
  final double? height;
  final Color? surfaceColor;
  final Widget? child;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final topInset = MediaQuery.paddingOf(context).top;
    final resolvedHeight = height ?? (topInset + 52.0);
    final alpha = blurAlpha.clamp(0.0, 1.0);
    final baseColor = surfaceColor ?? colors.page;

    return SizedBox(
      height: resolvedHeight,
      width: double.infinity,
      child: Stack(
        fit: StackFit.expand,
        children: [
          if (alpha > 0.01)
            IgnorePointer(
              child: ClipRect(
                child: BackdropFilter(
                  filter: ui.ImageFilter.blur(
                    sigmaX: 16 * alpha,
                    sigmaY: 16 * alpha,
                  ),
                  child: DecoratedBox(
                    decoration: BoxDecoration(
                      gradient: LinearGradient(
                        begin: Alignment.topCenter,
                        end: Alignment.bottomCenter,
                        colors: [
                          baseColor.withValues(alpha: 0.86 * alpha),
                          baseColor.withValues(alpha: 0.56 * alpha),
                          baseColor.withValues(alpha: 0.0),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            ),
          if (child != null) child!,
        ],
      ),
    );
  }
}
