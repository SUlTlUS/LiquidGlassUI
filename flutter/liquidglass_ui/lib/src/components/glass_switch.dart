import 'dart:async';
import 'dart:math' as math;

import 'package:flutter/foundation.dart';
import 'package:flutter/gestures.dart';
import 'package:flutter/material.dart';
import 'package:flutter/physics.dart';
import 'package:flutter/scheduler.dart';
import 'package:flutter/services.dart';

import '../flclash/liquid_glass.dart';
import '../flclash/shape.dart';
import '../flclash/switch.dart';

/// Visual morphology of [GlassSwitch].
enum GlassSwitchStyle {
  /// Horizontally elongated iOS 27 Liquid Glass toggle (`64×28` capsule track
  /// with `40×24` capsule thumb and damped-spring refractive lens), matching
  /// Android native `LiquidToggle` / `dev.liquidglass.GlassSwitch`.
  elongated,

  /// Compact FlClash toggle (`52×32` track with `24×24` circular resting thumb
  /// that stretches during transition).
  compact,
}

/// Controlled iOS 27 Liquid Glass switch corresponding to
/// `dev.liquidglass.GlassSwitch`.
///
/// Defaults to [GlassSwitchStyle.elongated] to align 1-to-1 with Android native
/// `LiquidToggle.kt` (`64×28` track, `40×24` elongated pill thumb, `20dp`
/// travel, iOS green active track, damped-spring refractive glass lens). Pass
/// `style: GlassSwitchStyle.compact` for the classic FlClash [CommonSwitch].
class GlassSwitch extends StatelessWidget {
  const GlassSwitch({
    super.key,
    required this.checked,
    required this.onChanged,
    this.style = GlassSwitchStyle.elongated,
    this.accentColor,
    this.semanticLabel,
  });

  final bool checked;
  final ValueChanged<bool>? onChanged;
  final GlassSwitchStyle style;
  final Color? accentColor;
  final String? semanticLabel;

  /// Native elongated switch dimensions (`LiquidToggle.kt`).
  static const double elongatedTrackWidth = 64.0;
  static const double elongatedTrackHeight = 28.0;
  static const double elongatedThumbWidth = 40.0;
  static const double elongatedThumbHeight = 24.0;
  static const double elongatedThumbPadding = 2.0;
  static const double elongatedDragWidth = 20.0;

  @override
  Widget build(BuildContext context) {
    if (style == GlassSwitchStyle.compact) {
      return CommonSwitch(
        value: checked,
        onChanged: onChanged,
        semanticLabel: semanticLabel,
      );
    }
    return _ElongatedGlassSwitch(
      checked: checked,
      onChanged: onChanged,
      accentColor: accentColor,
      semanticLabel: semanticLabel,
    );
  }
}

class _ElongatedGlassSwitch extends StatefulWidget {
  const _ElongatedGlassSwitch({
    required this.checked,
    required this.onChanged,
    this.accentColor,
    this.semanticLabel,
  });

  final bool checked;
  final ValueChanged<bool>? onChanged;
  final Color? accentColor;
  final String? semanticLabel;

  @override
  State<_ElongatedGlassSwitch> createState() => _ElongatedGlassSwitchState();
}

class _ElongatedGlassSwitchState extends State<_ElongatedGlassSwitch>
    with TickerProviderStateMixin {
  static const double _hitHeight = 36.0;
  static const double _pressedScale = 1.5;

  // Native DampedDragAnimation spring specs (`LiquidToggle.kt`)
  static final _valueSpring = SpringDescription.withDampingRatio(
    mass: 1.0,
    stiffness: 1000.0,
    ratio: 1.0,
  );
  static final _pressSpring = SpringDescription.withDampingRatio(
    mass: 1.0,
    stiffness: 1000.0,
    ratio: 1.0,
  );
  static final _scaleXSpring = SpringDescription.withDampingRatio(
    mass: 1.0,
    stiffness: 250.0,
    ratio: 0.6,
  );
  static final _scaleYSpring = SpringDescription.withDampingRatio(
    mass: 1.0,
    stiffness: 250.0,
    ratio: 0.7,
  );
  static final _velocitySpring = SpringDescription.withDampingRatio(
    mass: 1.0,
    stiffness: 300.0,
    ratio: 0.5,
  );

  late final _SwitchSpring _valueAnim = _SwitchSpring(
    this,
    widget.checked ? 1.0 : 0.0,
    rest: 1e-4,
  );
  late final _SwitchSpring _pressAnim = _SwitchSpring(this, 0.0);
  late final _SwitchSpring _scaleXAnim = _SwitchSpring(this, 1.0);
  late final _SwitchSpring _scaleYAnim = _SwitchSpring(this, 1.0);
  late final _SwitchSpring _velocityAnim = _SwitchSpring(this, 0.0);

  late final Listenable _motion = Listenable.merge([
    _valueAnim,
    _pressAnim,
    _scaleXAnim,
    _scaleYAnim,
    _velocityAnim,
  ]);

  Timer? _velocityResetTimer;
  bool _pressed = false;
  bool _didDrag = false;
  bool _pendingRelease = false;
  double _dragAccumX = 0.0;
  double _fraction = 0.0;
  double _targetFraction = 0.0;

  bool get _enabled => widget.onChanged != null;

  @override
  void initState() {
    super.initState();
    _fraction = widget.checked ? 1.0 : 0.0;
    _targetFraction = _fraction;
    _valueAnim.addListener(_onValueTick);
  }

  @override
  void didUpdateWidget(covariant _ElongatedGlassSwitch oldWidget) {
    super.didUpdateWidget(oldWidget);
    final nextTarget = widget.checked ? 1.0 : 0.0;
    if (oldWidget.checked != widget.checked && !_pressed) {
      _fraction = nextTarget;
      _targetFraction = nextTarget;
      _valueAnim.springTo(nextTarget, _valueSpring);
    }
  }

  @override
  void dispose() {
    _velocityResetTimer?.cancel();
    _valueAnim
      ..removeListener(_onValueTick)
      ..dispose();
    _pressAnim.dispose();
    _scaleXAnim.dispose();
    _scaleYAnim.dispose();
    _velocityAnim.dispose();
    super.dispose();
  }

  void _onValueTick() {
    if (_pendingRelease && (_valueAnim.value - _targetFraction).abs() < 0.025) {
      _pendingRelease = false;
      _springReleaseVisuals();
    }
  }

  void _springPressVisuals() {
    _pendingRelease = false;
    _pressAnim.springTo(1.0, _pressSpring);
    _scaleXAnim.springTo(_pressedScale, _scaleXSpring);
    _scaleYAnim.springTo(_pressedScale, _scaleYSpring);
  }

  void _springReleaseVisuals() {
    _pressAnim.springTo(0.0, _pressSpring);
    _scaleXAnim.springTo(1.0, _scaleXSpring);
    _scaleYAnim.springTo(1.0, _scaleYSpring);
    _velocityAnim.springTo(0.0, _velocitySpring);
  }

  void _handleDown() {
    if (!_enabled || _pressed) return;
    _pressed = true;
    _didDrag = false;
    _pendingRelease = false;
    _dragAccumX = 0.0;
    _fraction = widget.checked ? 1.0 : 0.0;
    _targetFraction = _fraction;
    _springPressVisuals();
  }

  void _handleMove(Offset delta, bool rtl) {
    if (!_enabled || !_pressed) return;
    _dragAccumX += delta.dx;
    if (!_didDrag && _dragAccumX.abs() > 3.0) {
      _didDrag = true;
    }
    if (!_didDrag) return;

    final oldFraction = _fraction;
    final dir = rtl ? -1.0 : 1.0;
    final nextFraction =
        (_fraction + (delta.dx * dir) / GlassSwitch.elongatedDragWidth).clamp(
          0.0,
          1.0,
        );
    _fraction = nextFraction;
    _targetFraction = nextFraction;
    _valueAnim.springTo(nextFraction, _valueSpring);

    if ((oldFraction < 0.5 && nextFraction >= 0.5) ||
        (oldFraction > 0.5 && nextFraction <= 0.5)) {
      HapticFeedback.selectionClick();
    }

    if (delta.dx != 0.0) {
      final targetVel = (delta.dx / GlassSwitch.elongatedDragWidth * 4.5).clamp(
        -2.5,
        2.5,
      );
      _velocityAnim.springTo(targetVel, _velocitySpring);
      _velocityResetTimer?.cancel();
      _velocityResetTimer = Timer(const Duration(milliseconds: 48), () {
        if (mounted) {
          _velocityAnim.springTo(0.0, _velocitySpring);
        }
      });
    }
  }

  void _handleRelease({bool cancelled = false}) {
    if (!_pressed) return;
    _pressed = false;
    _velocityResetTimer?.cancel();
    _velocityAnim.springTo(0.0, _velocitySpring);

    bool nextChecked;
    if (cancelled && !_didDrag) {
      nextChecked = widget.checked;
    } else if (_didDrag) {
      nextChecked = _fraction >= 0.5;
    } else {
      nextChecked = !widget.checked;
    }

    _didDrag = false;
    _targetFraction = nextChecked ? 1.0 : 0.0;
    _fraction = _targetFraction;
    _valueAnim.springTo(_targetFraction, _valueSpring);

    if (!cancelled) {
      HapticFeedback.selectionClick();
      if (nextChecked != widget.checked) {
        widget.onChanged?.call(nextChecked);
      }
    }

    if ((_valueAnim.value - _targetFraction).abs() >= 0.025) {
      _pendingRelease = true;
    } else {
      _springReleaseVisuals();
    }
  }

  void _toggleFromSemantics() {
    if (!_enabled) return;
    final next = !widget.checked;
    _targetFraction = next ? 1.0 : 0.0;
    _fraction = _targetFraction;
    _springPressVisuals();
    _valueAnim.springTo(_targetFraction, _valueSpring);
    _pendingRelease = true;
    HapticFeedback.selectionClick();
    widget.onChanged?.call(next);
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final dark = colorScheme.brightness == Brightness.dark;
    final rtl = Directionality.of(context) == TextDirection.rtl;
    final glass = LiquidGlassScope.of(context);
    final disabledAlpha = _enabled ? 1.0 : 0.45;

    // Exact `LiquidToggle.kt` L59-64 light/dark colors
    final activeColor =
        widget.accentColor ??
        (dark ? const Color(0xFF30D158) : const Color(0xFF34C759));
    final inactiveColor = dark
        ? const Color(0xFF787880).withValues(alpha: 0.36)
        : const Color(0xFF787878).withValues(alpha: 0.20);
    final lensStyle = LiquidGlassStyle.lens(colorScheme);

    return Semantics(
      toggled: widget.checked,
      enabled: _enabled,
      label: widget.semanticLabel,
      onTap: _enabled ? _toggleFromSemantics : null,
      child: FocusableActionDetector(
        enabled: _enabled,
        mouseCursor: _enabled ? SystemMouseCursors.click : MouseCursor.defer,
        actions: {
          ActivateIntent: CallbackAction<ActivateIntent>(
            onInvoke: (_) {
              _toggleFromSemantics();
              return null;
            },
          ),
        },
        child: RawGestureDetector(
          behavior: HitTestBehavior.opaque,
          excludeFromSemantics: true,
          gestures: _enabled
              ? <Type, GestureRecognizerFactory>{
                  _ToggleGestureRecognizer:
                      GestureRecognizerFactoryWithHandlers<
                        _ToggleGestureRecognizer
                      >(
                        () => _ToggleGestureRecognizer(
                          onDown: _handleDown,
                          onMove: (delta) => _handleMove(delta, rtl),
                          onUp: () => _handleRelease(),
                          onCancel: () => _handleRelease(cancelled: true),
                        ),
                        (_ToggleGestureRecognizer instance) {
                          instance
                            ..onDown = _handleDown
                            ..onMove = ((delta) => _handleMove(delta, rtl))
                            ..onUp = (() => _handleRelease())
                            ..onCancel = (() => _handleRelease(cancelled: true));
                        },
                      ),
                }
              : const <Type, GestureRecognizerFactory>{},
          child: SizedBox(
            width: GlassSwitch.elongatedTrackWidth,
            height: _hitHeight,
            child: AnimatedBuilder(
              animation: _motion,
              builder: (context, _) {
                final progress = _valueAnim.value.clamp(0.0, 1.0);
                final press = _pressAnim.value.clamp(0.0, 1.0);
                final vel = _velocityAnim.value;

                // Native LiquidToggle.kt L212-216 velocity-coupled jelly scale
                final stretchX =
                    _scaleXAnim.value /
                    (1.0 - (vel * 0.75).clamp(-0.2, 0.2));
                final stretchY =
                    _scaleYAnim.value *
                    (1.0 - (vel * 0.25).clamp(-0.2, 0.2));

                final w = (GlassSwitch.elongatedThumbWidth * stretchX).clamp(
                  GlassSwitch.elongatedThumbWidth * 0.85,
                  GlassSwitch.elongatedThumbWidth * 1.85,
                );
                final h = (GlassSwitch.elongatedThumbHeight * stretchY).clamp(
                  GlassSwitch.elongatedThumbHeight * 0.85,
                  GlassSwitch.elongatedThumbHeight * 1.85,
                );

                final visualProgress = rtl ? (1.0 - progress) : progress;
                final restingLeft =
                    GlassSwitch.elongatedThumbPadding +
                    GlassSwitch.elongatedDragWidth * visualProgress;
                final centerX =
                    restingLeft + GlassSwitch.elongatedThumbWidth / 2;
                final left = centerX - w / 2;
                final top = (_hitHeight - h) / 2;

                final trackColor = Color.lerp(
                  inactiveColor,
                  activeColor,
                  progress,
                )!;
                final trackFill = trackColor.withValues(
                  alpha: trackColor.a * disabledAlpha,
                );

                final shadows = [
                  BoxShadow(
                    color: Color.fromRGBO(
                      0,
                      0,
                      0,
                      0.08 * (1.0 - press) + 0.05 * press,
                    ),
                    blurRadius: 4,
                    offset: Offset(0, 1.5 * (1.0 - press)),
                  ),
                ];

                final solidAlpha =
                    (glass ? (1.0 - press).clamp(0.0, 1.0) : 1.0) *
                    disabledAlpha;
                final thumbFill = DecoratedBox(
                  decoration: ShapeDecoration(
                    color: Colors.white.withValues(alpha: solidAlpha),
                    shape: AppShape.full,
                    shadows: glass && press > 0.001 ? null : shadows,
                  ),
                  child: const SizedBox.expand(),
                );

                final Widget thumb = glass && press > 0.001
                    ? LiquidGlass(
                        style: lensStyle.scale(press),
                        shadows: shadows,
                        child: thumbFill,
                      )
                    : thumbFill;

                return Stack(
                  clipBehavior: Clip.none,
                  alignment: Alignment.center,
                  children: [
                    SizedBox(
                      width: GlassSwitch.elongatedTrackWidth,
                      height: GlassSwitch.elongatedTrackHeight,
                      child: DecoratedBox(
                        decoration: ShapeDecoration(
                          color: trackFill,
                          shape: AppShape.full,
                        ),
                      ),
                    ),
                    Positioned(
                      left: left,
                      top: top,
                      width: w,
                      height: h,
                      child: thumb,
                    ),
                  ],
                );
              },
            ),
          ),
        ),
      ),
    );
  }
}

/// Immediate-claim single-pointer recognizer for [_ElongatedGlassSwitch] so
/// horizontal drags never conflict with an enclosing scroll view.
class _ToggleGestureRecognizer extends OneSequenceGestureRecognizer {
  _ToggleGestureRecognizer({
    required this.onDown,
    required this.onMove,
    required this.onUp,
    required this.onCancel,
  });

  VoidCallback onDown;
  ValueChanged<Offset> onMove;
  VoidCallback onUp;
  VoidCallback onCancel;

  int? _activePointer;

  @override
  bool isPointerAllowed(PointerDownEvent event) {
    if (_activePointer != null) return false;
    return super.isPointerAllowed(event);
  }

  @override
  void addAllowedPointer(PointerDownEvent event) {
    super.addAllowedPointer(event);
    _activePointer = event.pointer;
    resolve(GestureDisposition.accepted);
    onDown();
  }

  @override
  void handleEvent(PointerEvent event) {
    if (event.pointer != _activePointer) return;
    if (event is PointerMoveEvent) {
      onMove(event.delta);
    } else if (event is PointerUpEvent) {
      _activePointer = null;
      stopTrackingPointer(event.pointer);
      onUp();
    } else if (event is PointerCancelEvent) {
      _activePointer = null;
      stopTrackingPointer(event.pointer);
      onCancel();
    }
  }

  @override
  void acceptGesture(int pointer) {}

  @override
  void rejectGesture(int pointer) {
    if (pointer == _activePointer) {
      _activePointer = null;
      stopTrackingPointer(pointer);
      onCancel();
    }
  }

  @override
  void didStopTrackingLastPointer(int pointer) {}

  @override
  String get debugDescription => 'glass_switch';
}

/// Continuous-ticker spring preventing mid-drag freeze when retargeted every
/// pointer frame.
class _SwitchSpring extends ChangeNotifier implements ValueListenable<double> {
  _SwitchSpring(TickerProvider vsync, this._value, {this.rest = 1e-3}) {
    _ticker = vsync.createTicker(_tick);
  }

  final double rest;

  late final Ticker _ticker;
  double _value;
  double _target = 0.0;
  SpringSimulation? _simulation;
  double _now = 0.0;
  double _start = 0.0;

  @override
  double get value => _value;

  double get velocity => _simulation?.dx(_now - _start) ?? 0.0;

  void springTo(double target, SpringDescription spring) {
    _simulation = SpringSimulation(
      spring,
      _value,
      target,
      velocity,
      tolerance: Tolerance(
        distance: rest,
        velocity: rest * math.sqrt(spring.stiffness / spring.mass),
      ),
    );
    _target = target;
    if (_ticker.isActive) {
      _start = _now;
      return;
    }
    _now = _start = 0.0;
    _ticker.start();
  }

  void _tick(Duration elapsed) {
    _now = elapsed.inMicroseconds / Duration.microsecondsPerSecond;
    final simulation = _simulation;
    if (simulation == null) {
      _ticker.stop();
      return;
    }
    final time = _now - _start;
    if (simulation.isDone(time)) {
      _value = _target;
      _simulation = null;
      _ticker.stop();
    } else {
      _value = simulation.x(time);
    }
    notifyListeners();
  }

  @override
  void dispose() {
    _ticker.dispose();
    super.dispose();
  }
}
