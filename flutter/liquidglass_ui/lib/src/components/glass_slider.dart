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

/// Controlled iOS 27 Liquid Glass slider corresponding to
/// `dev.liquidglass.GlassSlider` and `LiquidSlider.kt` + `DampedDragState.kt`.
///
/// Follows the project's Slider specification and native physics:
/// - Resting thumb size is 40×24 dp and travels strictly within
///   `0 .. trackWidth - thumbWidth` so the thumb edges align flush with track
///   endpoints.
/// - Resting thumb uses the dual-layer shadow (13dp/dy6/12% + 4dp/dy0.5/12%).
/// - Pressing or dragging lifts the thumb with native damped springs
///   (`pressProgress` 1.0/1000, `scaleX` 0.6/250 -> 1.5×, `scaleY` 0.7/250 ->
///   1.5×, `value` 1.0/1000, `velocity` 0.5/300) into a clear refractive
///   [LiquidGlass] lens with velocity-based jelly stretch and the 4dp / 5%
///   pressed shadow.
class GlassSlider extends StatefulWidget {
  const GlassSlider({
    super.key,
    required this.value,
    required this.onChanged,
    this.onChangeEnd,
    this.min = 0.0,
    this.max = 1.0,
    this.dragAnywhere = true,
    this.accentColor,
    this.semanticLabel,
  }) : assert(min < max, 'min must be strictly less than max');

  final double value;
  final ValueChanged<double>? onChanged;
  final ValueChanged<double>? onChangeEnd;
  final double min;
  final double max;
  final bool dragAnywhere;
  final Color? accentColor;
  final String? semanticLabel;

  static const double thumbWidth = 40.0;
  static const double thumbHeight = 24.0;
  static const double trackHeight = 6.0;
  static const double hitHeight = 44.0;

  /// Computes resting thumb left offset strictly within `0 .. trackWidth - thumbWidth`.
  static double thumbLeftFor({
    required double value,
    required double min,
    required double max,
    required double trackWidth,
    double thumbWidth = GlassSlider.thumbWidth,
  }) {
    final span = max - min;
    final fraction = span <= 0 ? 0.0 : ((value - min) / span).clamp(0.0, 1.0);
    final travel = math.max(0.0, trackWidth - thumbWidth);
    return fraction * travel;
  }

  /// Maps a horizontal pointer x in `[0, trackWidth]` to `[min, max]`.
  static double valueForDx({
    required double dx,
    required double min,
    required double max,
    required double trackWidth,
    double thumbWidth = GlassSlider.thumbWidth,
  }) {
    final travel = math.max(1.0, trackWidth - thumbWidth);
    final fraction = ((dx - thumbWidth / 2) / travel).clamp(0.0, 1.0);
    return min + fraction * (max - min);
  }

  @override
  State<GlassSlider> createState() => _GlassSliderState();
}

class _GlassSliderState extends State<GlassSlider>
    with TickerProviderStateMixin {
  static const double _pressedScale = 1.5;

  // Native DampedDragState.kt L28-32 spring specs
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

  late final _SliderSpring _valueAnim = _SliderSpring(
    this,
    _widgetFraction,
    rest: 1e-4,
  );
  late final _SliderSpring _pressAnim = _SliderSpring(this, 0.0);
  late final _SliderSpring _scaleXAnim = _SliderSpring(this, 1.0);
  late final _SliderSpring _scaleYAnim = _SliderSpring(this, 1.0);
  late final _SliderSpring _velocityAnim = _SliderSpring(this, 0.0);

  late final Listenable _motion = Listenable.merge([
    _valueAnim,
    _pressAnim,
    _scaleXAnim,
    _scaleYAnim,
    _velocityAnim,
  ]);

  Timer? _velocityResetTimer;
  bool _pressed = false;
  bool _pendingRelease = false;
  double _targetFraction = 0.0;
  double _lastReportedValue = 0.0;

  bool get _enabled => widget.onChanged != null;

  double get _widgetFraction =>
      ((widget.value - widget.min) / (widget.max - widget.min)).clamp(0.0, 1.0);

  double _valueFromFraction(double f) =>
      widget.min + f.clamp(0.0, 1.0) * (widget.max - widget.min);

  @override
  void initState() {
    super.initState();
    _targetFraction = _widgetFraction;
    _lastReportedValue = widget.value.clamp(widget.min, widget.max);
    _valueAnim.addListener(_onValueTick);
  }

  @override
  void didUpdateWidget(covariant GlassSlider oldWidget) {
    super.didUpdateWidget(oldWidget);
    final nextFraction = _widgetFraction;
    if ((nextFraction - _targetFraction).abs() > 1e-4) {
      _targetFraction = nextFraction;
      _springValueTo(nextFraction);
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

  void _springValueTo(double fraction) {
    final clamped = fraction.clamp(0.0, 1.0);
    _targetFraction = clamped;
    _valueAnim.springTo(clamped, _valueSpring);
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

  bool _hitsThumb(double localX, double trackWidth) {
    final left = GlassSlider.thumbLeftFor(
      value: _valueFromFraction(_valueAnim.value),
      min: widget.min,
      max: widget.max,
      trackWidth: trackWidth,
    );
    return localX >= left - 8 && localX <= left + GlassSlider.thumbWidth + 8;
  }

  void _beginPress(double localX, double trackWidth) {
    if (!_enabled) return;
    if (!widget.dragAnywhere && !_hitsThumb(localX, trackWidth)) return;
    if (_pressed) return;
    _pressed = true;
    _pendingRelease = false;
    HapticFeedback.selectionClick();
    _springPressVisuals();
    if (widget.dragAnywhere) {
      _updateToLocalX(localX, trackWidth);
    } else {
      _lastReportedValue = widget.value.clamp(widget.min, widget.max);
    }
  }

  void _updateToLocalX(
    double localX,
    double trackWidth, {
    double deltaX = 0.0,
  }) {
    if (!_enabled) return;
    final nextValue = GlassSlider.valueForDx(
      dx: localX,
      min: widget.min,
      max: widget.max,
      trackWidth: trackWidth,
    );
    final nextFraction =
        ((nextValue - widget.min) / (widget.max - widget.min)).clamp(0.0, 1.0);
    _lastReportedValue = nextValue;
    _springValueTo(nextFraction);
    if (deltaX != 0.0 && trackWidth > 0) {
      // Normalized horizontal velocity for native jelly stretch
      final targetVel = (deltaX / math.max(1.0, trackWidth) * 18.0).clamp(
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
    widget.onChanged?.call(nextValue);
  }

  void _finishPress({bool fireChangeEnd = true}) {
    if (!_pressed) return;
    _pressed = false;
    _velocityResetTimer?.cancel();
    _velocityAnim.springTo(0.0, _velocitySpring);
    if (fireChangeEnd) {
      widget.onChangeEnd?.call(_lastReportedValue);
    }
    // Mirror DampedDragState.release() L63-70: keep the glass lens lifted until
    // the thumb arrives near its target so taps glide smoothly as a liquid drop.
    if ((_valueAnim.value - _targetFraction).abs() >= 0.025) {
      _pendingRelease = true;
    } else {
      _springReleaseVisuals();
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final dark = colorScheme.brightness == Brightness.dark;
    final glass = LiquidGlassScope.of(context);
    final activeColor =
        widget.accentColor ??
        (dark ? const Color(0xFF0091FF) : const Color(0xFF0088FF));
    // Native LiquidSlider.kt L66-68 exact light/dark track colors
    final inactiveColor = dark
        ? const Color(0xFF787880).withValues(alpha: 0.36)
        : const Color(0xFF787878).withValues(alpha: 0.20);
    final lensStyle = LiquidGlassStyle.lens(colorScheme);
    final disabledAlpha = _enabled ? 1.0 : 0.45;
    final step = (widget.max - widget.min) * 0.05;

    return Semantics(
      slider: true,
      enabled: _enabled,
      label: widget.semanticLabel,
      value: '${(_widgetFraction * 100).round()}%',
      increasedValue:
          '${(((widget.value + step - widget.min) / (widget.max - widget.min)).clamp(0.0, 1.0) * 100).round()}%',
      decreasedValue:
          '${(((widget.value - step - widget.min) / (widget.max - widget.min)).clamp(0.0, 1.0) * 100).round()}%',
      onIncrease: _enabled
          ? () {
              final next = (widget.value + step).clamp(widget.min, widget.max);
              widget.onChanged?.call(next);
              widget.onChangeEnd?.call(next);
            }
          : null,
      onDecrease: _enabled
          ? () {
              final next = (widget.value - step).clamp(widget.min, widget.max);
              widget.onChanged?.call(next);
              widget.onChangeEnd?.call(next);
            }
          : null,
      child: LayoutBuilder(
        builder: (context, constraints) {
          final trackWidth = constraints.maxWidth.isFinite
              ? constraints.maxWidth
              : 240.0;

          // Dedicated OneSequenceGestureRecognizer mirroring native
          // `LiquidSlider.kt` (`inspectDragGestures`): claims the pointer
          // immediately on down so parent scroll views or competing tap
          // recognizers can never cancel or hijack a drag, and tracks smoothly
          // from pixel 1 with zero touch-slop deadzone.
          return RawGestureDetector(
            behavior: HitTestBehavior.opaque,
            excludeFromSemantics: true,
            gestures: _enabled
                ? <Type, GestureRecognizerFactory>{
                    _SliderGestureRecognizer:
                        GestureRecognizerFactoryWithHandlers<
                          _SliderGestureRecognizer
                        >(
                          () => _SliderGestureRecognizer(
                            canClaim: (localPos) =>
                                widget.dragAnywhere ||
                                _hitsThumb(localPos.dx, trackWidth),
                            onDown: (localPos) =>
                                _beginPress(localPos.dx, trackWidth),
                            onMove: (localPos, delta) {
                              if (!_pressed) {
                                _beginPress(localPos.dx, trackWidth);
                              }
                              _updateToLocalX(
                                localPos.dx,
                                trackWidth,
                                deltaX: delta.dx,
                              );
                            },
                            onUp: () => _finishPress(),
                            onCancel: () => _finishPress(),
                          ),
                          (_SliderGestureRecognizer instance) {
                            instance
                              ..canClaim = ((localPos) =>
                                  widget.dragAnywhere ||
                                  _hitsThumb(localPos.dx, trackWidth))
                              ..onDown = ((localPos) =>
                                  _beginPress(localPos.dx, trackWidth))
                              ..onMove = ((localPos, delta) {
                                if (!_pressed) {
                                  _beginPress(localPos.dx, trackWidth);
                                }
                                _updateToLocalX(
                                  localPos.dx,
                                  trackWidth,
                                  deltaX: delta.dx,
                                );
                              })
                              ..onUp = (() => _finishPress())
                              ..onCancel = (() => _finishPress());
                          },
                        ),
                  }
                : const <Type, GestureRecognizerFactory>{},
            child: SizedBox(
              width: trackWidth,
              height: GlassSlider.hitHeight,
              child: AnimatedBuilder(
                animation: _motion,
                builder: (context, _) {
                  final progress = _valueAnim.value.clamp(0.0, 1.0);
                  final press = _pressAnim.value.clamp(0.0, 1.0);
                  final vel = _velocityAnim.value;

                  // Native LiquidSlider.kt L217-221 velocity-coupled jelly scale
                  final stretchX =
                      _scaleXAnim.value /
                      (1.0 - (vel * 0.75).clamp(-0.2, 0.2));
                  final stretchY =
                      _scaleYAnim.value *
                      (1.0 - (vel * 0.25).clamp(-0.2, 0.2));

                  final thumbLeft = GlassSlider.thumbLeftFor(
                    value: _valueFromFraction(progress),
                    min: widget.min,
                    max: widget.max,
                    trackWidth: trackWidth,
                  );
                  // Native LiquidSlider.kt L157: fill width = trackWidth * progress
                  // so pressing the glass lens at 0% reveals clean grey track,
                  // never a stray blue stub inside the lens.
                  final fillWidth = (trackWidth * progress).clamp(
                    0.0,
                    trackWidth,
                  );

                  final w = (GlassSlider.thumbWidth * stretchX).clamp(
                    GlassSlider.thumbWidth * 0.85,
                    GlassSlider.thumbWidth * 1.95,
                  );
                  final h = (GlassSlider.thumbHeight * stretchY).clamp(
                    GlassSlider.thumbHeight * 0.85,
                    GlassSlider.thumbHeight * 1.85,
                  );
                  final centerX = thumbLeft + GlassSlider.thumbWidth / 2;
                  final left = centerX - w / 2;
                  final top = (GlassSlider.hitHeight - h) / 2;

                  final shadows = [
                    BoxShadow(
                      color: Color.fromRGBO(0, 0, 0, 0.12 * (1 - press)),
                      blurRadius: 13,
                      offset: const Offset(0, 6),
                    ),
                    BoxShadow(
                      color: Color.fromRGBO(
                        0,
                        0,
                        0,
                        0.12 * (1 - press) + 0.05 * press,
                      ),
                      blurRadius: 4,
                      offset: Offset(0, 0.5 * (1 - press)),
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
                    alignment: Alignment.centerLeft,
                    children: [
                      Container(
                        width: trackWidth,
                        height: GlassSlider.trackHeight,
                        decoration: BoxDecoration(
                          color: inactiveColor.withValues(
                            alpha: inactiveColor.a * disabledAlpha,
                          ),
                          borderRadius: BorderRadius.circular(
                            GlassSlider.trackHeight / 2,
                          ),
                        ),
                      ),
                      if (fillWidth > 0)
                        Container(
                          width: fillWidth,
                          height: GlassSlider.trackHeight,
                          decoration: BoxDecoration(
                            color: activeColor.withValues(
                              alpha: activeColor.a * disabledAlpha,
                            ),
                            borderRadius: BorderRadius.circular(
                              GlassSlider.trackHeight / 2,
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
          );
        },
      ),
    );
  }
}

/// Immediate-claim single-pointer recognizer for [GlassSlider].
///
/// Claims the gesture arena on [PointerDownEvent] (just like iOS `UISlider`
/// and Compose `LiquidSlider.kt`'s `inspectDragGestures`), so dragging never
/// suffers an 18dp slop deadzone and cannot be cancelled by an enclosing
/// [SingleChildScrollView].
class _SliderGestureRecognizer extends OneSequenceGestureRecognizer {
  _SliderGestureRecognizer({
    required this.canClaim,
    required this.onDown,
    required this.onMove,
    required this.onUp,
    required this.onCancel,
  });

  bool Function(Offset localPosition) canClaim;
  ValueChanged<Offset> onDown;
  void Function(Offset localPosition, Offset delta) onMove;
  VoidCallback onUp;
  VoidCallback onCancel;

  int? _activePointer;

  @override
  bool isPointerAllowed(PointerDownEvent event) {
    if (_activePointer != null) return false;
    if (!canClaim(event.localPosition)) return false;
    return super.isPointerAllowed(event);
  }

  @override
  void addAllowedPointer(PointerDownEvent event) {
    super.addAllowedPointer(event);
    _activePointer = event.pointer;
    resolve(GestureDisposition.accepted);
    onDown(event.localPosition);
  }

  @override
  void handleEvent(PointerEvent event) {
    if (event.pointer != _activePointer) return;
    if (event is PointerMoveEvent) {
      onMove(event.localPosition, event.delta);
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
  String get debugDescription => 'glass_slider';
}

/// Continuous-ticker spring for [GlassSlider] matching FlClash's `_Spring`.
///
/// Unlike [AnimationController.animateWith], retargeting while active preserves
/// the running [Ticker] so every pointer-move frame advances smoothly instead
/// of resetting elapsed time to zero and freezing the thumb mid-drag.
class _SliderSpring extends ChangeNotifier implements ValueListenable<double> {
  _SliderSpring(TickerProvider vsync, this._value, {this.rest = 1e-3}) {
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
