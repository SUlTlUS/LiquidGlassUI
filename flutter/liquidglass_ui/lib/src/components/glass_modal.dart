import 'package:flutter/foundation.dart' show listEquals;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';

import '../flclash/color.dart';
import '../flclash/liquid_glass.dart';
import '../flclash/motion.dart';
import '../flclash/shape.dart';

/// Transition style corresponding to `dev.liquidglass.GlassModalTransition`.
enum GlassModalTransition { alert, bottomSheet }

const _alertDuration = Duration(milliseconds: 404);
const _sheetDuration = Duration(milliseconds: 380);
final _alertCurve = SpringCurve(
  SpringDescription.withDurationAndBounce(
    duration: const Duration(milliseconds: 275),
  ),
  seconds: _alertDuration.inMicroseconds / Duration.microsecondsPerSecond,
);

/// Declarative iOS 27 glass modal overlay corresponding to
/// `dev.liquidglass.GlassModal` and `Ios26ModalLayer`.
///
/// Uses FlClash's [LiquidGlassVeil], [LiquidGlassFade], [LiquidGlassPane], and
/// [LiquidGlassRim.alert] so large glass modals and bottom sheets keep real
/// backdrop refraction, blur, and specular edge highlights throughout enter
/// and exit transitions. Supports both translucent glass sheets
/// (`solidSurface: false`) and opaque full-height sheets (`solidSurface: true`,
/// e.g. Fullscreen Stack and Activity View), plus optional [behindSurface]
/// layers that animate in lockstep with the sheet panel.
class GlassModal extends StatefulWidget {
  const GlassModal({
    super.key,
    required this.visible,
    required this.onDismissRequest,
    required this.child,
    this.title,
    this.alignment,
    this.dismissible = true,
    this.scrimColor,
    this.transition = GlassModalTransition.alert,
    this.cornerRadius = AppCorner.alert,
    this.borderRadius,
    this.margin,
    this.useSafeArea = true,
    this.solidSurface = false,
    this.surfaceColor,
    this.behindSurface,
    this.onClosed,
  });

  final bool visible;
  final VoidCallback onDismissRequest;
  final Widget child;
  final String? title;
  final AlignmentGeometry? alignment;
  final bool dismissible;
  final Color? scrimColor;
  final GlassModalTransition transition;
  final double cornerRadius;

  /// Optional custom corner radii (overrides [cornerRadius]).
  final BorderRadius? borderRadius;

  /// Outer margin around the modal panel. Defaults to 16dp on all sides (plus
  /// keyboard inset at bottom) when null.
  final EdgeInsetsGeometry? margin;

  /// Whether to wrap the modal slot in a [SafeArea]. Set `false` for
  /// edge-to-edge bottom sheets that manage their own top/bottom insets.
  final bool useSafeArea;

  /// When `true`, renders an opaque [surfaceColor] sheet instead of a
  /// translucent glass pane (matching native Fullscreen Stack / Activity View).
  final bool solidSurface;

  /// Optional surface fill color when [solidSurface] is `true`.
  final Color? surfaceColor;

  /// Optional widget painted directly behind the modal panel and animated in
  /// lockstep with it (e.g. the peeking back card of Fullscreen Stack).
  final Widget? behindSurface;

  final VoidCallback? onClosed;

  @override
  State<GlassModal> createState() => _GlassModalState();
}

class _GlassModalState extends State<GlassModal>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller = AnimationController(
    vsync: this,
    duration: widget.transition == GlassModalTransition.bottomSheet
        ? _sheetDuration
        : _alertDuration,
    value: widget.visible ? 1.0 : 0.0,
  );
  bool _mountedOverlay = false;

  @override
  void initState() {
    super.initState();
    _mountedOverlay = widget.visible;
    _controller.addStatusListener(_handleStatus);
  }

  @override
  void didUpdateWidget(covariant GlassModal oldWidget) {
    super.didUpdateWidget(oldWidget);
    _controller.duration = widget.transition == GlassModalTransition.bottomSheet
        ? _sheetDuration
        : _alertDuration;
    if (widget.visible && !oldWidget.visible) {
      setState(() => _mountedOverlay = true);
      _controller.forward();
    } else if (!widget.visible && oldWidget.visible) {
      _controller.reverse();
    }
  }

  void _handleStatus(AnimationStatus status) {
    if (status == AnimationStatus.dismissed && !widget.visible) {
      if (_mountedOverlay) {
        setState(() => _mountedOverlay = false);
      }
      widget.onClosed?.call();
    }
  }

  @override
  void dispose() {
    _controller.removeStatusListener(_handleStatus);
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (!_mountedOverlay) return const SizedBox.shrink();

    final colorScheme = Theme.of(context).colorScheme;
    final glass = LiquidGlassScope.of(context) && !widget.solidSurface;
    final resolvedScrim = widget.scrimColor ?? colorScheme.alertScrim;
    final resolvedAlignment =
        widget.alignment ??
        (widget.transition == GlassModalTransition.bottomSheet
            ? Alignment.bottomCenter
            : Alignment.center);
    final resolvedRadius =
        widget.borderRadius ?? AppRadius.all(widget.cornerRadius);

    final curved = CurvedAnimation(
      parent: _controller,
      curve: widget.transition == GlassModalTransition.bottomSheet
          ? Curves.easeOutCubic
          : _alertCurve,
      reverseCurve: Curves.easeInCubic,
    );
    final scrimAnimation = ColorTween(
      begin: resolvedScrim.withValues(alpha: 0),
      end: resolvedScrim,
    ).animate(curved);

    final Widget surface = glass
        ? _ModalGlassSurface(
            borderRadius: resolvedRadius,
            style: LiquidGlassStyle.alert(colorScheme),
            rim: LiquidGlassRim.alert(colorScheme),
            shadows: menuShadows(colorScheme),
            child: ClipRSuperellipse(
              borderRadius: resolvedRadius,
              child: Material(
                type: MaterialType.transparency,
                child: widget.child,
              ),
            ),
          )
        : DecoratedBox(
            decoration: ShapeDecoration(
              color: widget.surfaceColor ?? colorScheme.surfaceContainerHigh,
              shape: AppShape.of(resolvedRadius),
              shadows: menuShadows(colorScheme),
            ),
            child: ClipRSuperellipse(
              borderRadius: resolvedRadius,
              child: Material(
                type: MaterialType.transparency,
                child: widget.child,
              ),
            ),
          );

    final Widget composedSurface = widget.behindSurface == null
        ? surface
        : Stack(
            clipBehavior: Clip.none,
            children: [
              Positioned.fill(child: widget.behindSurface!),
              surface,
            ],
          );

    final Widget panel = switch (widget.transition) {
      GlassModalTransition.alert => LiquidGlassFade(
        opacity: curved,
        child: AnimatedBuilder(
          animation: curved,
          builder: (_, child) {
            final t = curved.value.clamp(0.0, 1.0);
            return Transform.scale(scale: 1.0 + 0.2 * (1.0 - t), child: child);
          },
          child: composedSurface,
        ),
      ),
      GlassModalTransition.bottomSheet => AnimatedBuilder(
        animation: curved,
        builder: (_, child) {
          final t = curved.value.clamp(0.0, 1.0);
          return FractionalTranslation(
            translation: Offset(0, 1.0 - t),
            child: child,
          );
        },
        child: composedSurface,
      ),
    };

    final resolvedMargin =
        widget.margin ??
        EdgeInsets.only(
          left: 16,
          right: 16,
          bottom: MediaQuery.viewInsetsOf(context).bottom + 16,
          top: 16,
        );

    Widget positionedPanel = Padding(
      padding: resolvedMargin,
      child: Align(
        alignment: resolvedAlignment,
        child: Semantics(
          namesRoute: true,
          scopesRoute: true,
          explicitChildNodes: true,
          label: widget.title,
          child: panel,
        ),
      ),
    );

    if (widget.useSafeArea) {
      positionedPanel = SafeArea(child: positionedPanel);
    }

    return Positioned.fill(
      child: LiquidGlassVeil(
        color: scrimAnimation,
        child: Stack(
          fit: StackFit.expand,
          children: [
            GestureDetector(
              behavior: HitTestBehavior.opaque,
              onTap: widget.dismissible && widget.visible
                  ? widget.onDismissRequest
                  : null,
              child: const SizedBox.expand(),
            ),
            positionedPanel,
          ],
        ),
      ),
    );
  }
}

/// Paints a large iOS 27 glass surface with [LiquidGlassRim] specular edge
/// highlights and hairline, matching FlClash's `_AlertGlass`.
class _ModalGlassSurface extends SingleChildRenderObjectWidget {
  const _ModalGlassSurface({
    required this.borderRadius,
    required this.style,
    required this.rim,
    required this.shadows,
    super.child,
  });

  final BorderRadius borderRadius;
  final LiquidGlassStyle style;
  final LiquidGlassRim rim;
  final List<BoxShadow> shadows;

  @override
  _RenderModalGlassSurface createRenderObject(BuildContext context) {
    return _RenderModalGlassSurface(borderRadius, style, rim, shadows);
  }

  @override
  void updateRenderObject(
    BuildContext context,
    _RenderModalGlassSurface renderObject,
  ) {
    renderObject
      ..borderRadius = borderRadius
      ..style = style
      ..rim = rim
      ..shadows = shadows;
  }
}

class _RenderModalGlassSurface extends RenderProxyBox {
  _RenderModalGlassSurface(
    this._borderRadius,
    this._style,
    this._rim,
    this._shadows,
  );

  late final _pane = LiquidGlassPane(markNeedsPaint);

  BorderRadius _borderRadius;
  set borderRadius(BorderRadius value) {
    if (value == _borderRadius) return;
    _borderRadius = value;
    markNeedsPaint();
  }

  LiquidGlassStyle _style;
  set style(LiquidGlassStyle value) {
    if (value == _style) return;
    _style = value;
    markNeedsPaint();
  }

  LiquidGlassRim _rim;
  set rim(LiquidGlassRim value) {
    if (value == _rim) return;
    _rim = value;
    markNeedsPaint();
  }

  List<BoxShadow> _shadows;
  set shadows(List<BoxShadow> value) {
    if (listEquals(value, _shadows)) return;
    _shadows = value;
    markNeedsPaint();
  }

  @override
  bool get alwaysNeedsCompositing => true;

  @override
  void dispose() {
    _pane.dispose();
    super.dispose();
  }

  @override
  void paint(PaintingContext context, Offset offset) {
    if (size.isEmpty) {
      _pane.clear();
    } else {
      _pane.paint(
        context,
        offset & size,
        shape: LiquidGlassCorners(_borderRadius),
        style: _style,
        rim: _rim,
        shadows: _shadows,
      );
    }
    super.paint(context, offset);
  }
}
