import 'dart:math' as math;
import 'dart:ui' show lerpDouble;

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../flclash/liquid_glass.dart';
import '../flclash/navigation_dock.dart';
import '../flclash/shape.dart';
import 'glass_button.dart';
import 'glass_slider.dart';
import 'glass_theme.dart';

/// Queue item corresponding to `MeloXQueueEntry`.
@immutable
class GlassTrack {
  const GlassTrack({
    required this.id,
    required this.title,
    required this.artist,
    this.artworkColors = const [Color(0xFF1F4E79), Color(0xFF8E44AD)],
    this.durationSeconds = 228,
  });

  final String id;
  final String title;
  final String artist;
  final List<Color> artworkColors;
  final int durationSeconds;
}

/// Playback UI state corresponding to `MeloXPlaybackUiState`.
@immutable
class GlassPlaybackState {
  const GlassPlaybackState({
    required this.queue,
    required this.currentIndex,
    required this.isPlaying,
    required this.progress,
    required this.volume,
    required this.onTogglePlayPause,
    required this.onNext,
    required this.onPrevious,
    required this.onSeek,
    required this.onVolumeChange,
  });

  final List<GlassTrack> queue;
  final int currentIndex;
  final bool isPlaying;
  final double progress;
  final double volume;
  final VoidCallback onTogglePlayPause;
  final VoidCallback onNext;
  final VoidCallback onPrevious;
  final ValueChanged<double> onSeek;
  final ValueChanged<double> onVolumeChange;

  bool get hasMedia => queue.isNotEmpty;
  GlassTrack get currentTrack =>
      queue[currentIndex.clamp(0, math.max(0, queue.length - 1))];
}

double _smoothStep(double x, double edge0, double edge1) {
  final t = ((x - edge0) / (edge1 - edge0)).clamp(0.0, 1.0);
  return t * t * (3.0 - 2.0 * t);
}

/// iOS 27 / MeloX capsule mini player corresponding to `MeloXIOSMiniPlayer`.
///
/// - Locked 48dp capsule height matching the collapsed bottom bar buttons.
/// - Reacts smoothly to [collapseProgress] (`0.0` expanded -> `1.0` collapsed):
///   - Artwork shrinks from 40dp to 30dp (6dp radius)
///   - Horizontal padding tightens from 12dp to 8dp
///   - Next-track button fades out smoothly (`0.04..0.50`) so the compact bar
///     fits cleanly between the left nav pill and right search circle
///   - Play/pause button grows slightly (`30dp -> 34dp`)
/// - Supports horizontal swipe left/right to skip next/previous track and
///   tap to expand the full-screen player.
class GlassMiniPlayer extends StatefulWidget {
  const GlassMiniPlayer({
    super.key,
    required this.state,
    required this.onExpand,
    this.collapseProgress = 0.0,
    this.showArtist = true,
    this.surfacePreset,
  });

  final GlassPlaybackState state;
  final VoidCallback onExpand;
  final double collapseProgress;
  final bool showArtist;

  /// Optional glass material preset override (`null` follows
  /// [GlassSurfacePresetScope] / [GlassTheme.surfacePreset]).
  final GlassSurfacePreset? surfacePreset;

  static const double height = 48.0;

  @override
  State<GlassMiniPlayer> createState() => _GlassMiniPlayerState();
}

class _GlassMiniPlayerState extends State<GlassMiniPlayer> {
  double _dragDx = 0.0;

  void _finishDrag() {
    if (_dragDx <= -28) {
      HapticFeedback.selectionClick();
      widget.state.onNext();
    } else if (_dragDx >= 28) {
      HapticFeedback.selectionClick();
      widget.state.onPrevious();
    }
    if (_dragDx != 0) {
      setState(() => _dragDx = 0);
    }
  }

  @override
  Widget build(BuildContext context) {
    if (!widget.state.hasMedia) return const SizedBox.shrink();

    final colorScheme = Theme.of(context).colorScheme;
    final dark = colorScheme.brightness == Brightness.dark;
    final compact = widget.collapseProgress.clamp(0.0, 1.0);
    final track = widget.state.currentTrack;

    final artworkSize = lerpDouble(40.0, 30.0, compact)!;
    final horizontalPadding = lerpDouble(12.0, 8.0, compact)!;
    final itemGap = lerpDouble(10.0, 8.0, compact)!;
    final controlMetric = _smoothStep(compact, 0.20, 0.80);
    final controlSize = lerpDouble(30.0, 34.0, controlMetric)!;
    final controlIconSize = lerpDouble(19.0, 22.0, controlMetric)!;
    final nextAlpha = 1.0 - _smoothStep(compact, 0.04, 0.50);

    final preset =
        widget.surfacePreset ?? GlassSurfacePresetScope.of(context);
    final shadows = glassChromeShadows(dark);

    return ElasticPress(
      maxGrowth: 6,
      maxPull: 6,
      child: SizedBox(
        height: GlassMiniPlayer.height,
        child: LiquidGlass(
          style: preset.resolve(colorScheme),
          shadows: shadows,
          child: ClipRSuperellipse(
            borderRadius: AppRadius.full,
            child: LayoutBuilder(
              builder: (context, constraints) {
                final maxW = constraints.maxWidth;
                final ultraNarrow = maxW < 104;
                final narrow = maxW < 148;
                final effectivePad = ultraNarrow ? 6.0 : horizontalPadding;
                final effectiveArtwork = ultraNarrow ? 26.0 : artworkSize;
                final effectiveControl = ultraNarrow ? 28.0 : controlSize;
                final effectiveIcon = ultraNarrow ? 18.0 : controlIconSize;
                final showBars = compact < 0.7 && !narrow;
                final showNext = nextAlpha > 0.05 && !narrow;
                final showText = maxW >= 100;

                return Padding(
                  padding: EdgeInsets.symmetric(
                    horizontal: effectivePad,
                    vertical: lerpDouble(4.0, 3.0, compact)!,
                  ),
                  child: Row(
                    children: [
                      Expanded(
                        child: GestureDetector(
                          behavior: HitTestBehavior.opaque,
                          onTap: widget.onExpand,
                          onHorizontalDragUpdate: (d) {
                            setState(() {
                              _dragDx = (_dragDx + d.delta.dx).clamp(
                                -64.0,
                                64.0,
                              );
                            });
                          },
                          onHorizontalDragEnd: (_) => _finishDrag(),
                          onHorizontalDragCancel: () =>
                              setState(() => _dragDx = 0),
                          child: AnimatedContainer(
                            duration: _dragDx == 0
                                ? const Duration(milliseconds: 220)
                                : Duration.zero,
                            curve: Curves.easeOutCubic,
                            transform: Matrix4.translationValues(
                              _dragDx * 0.45,
                              0,
                              0,
                            ),
                            child: Row(
                              children: [
                                _TrackArtwork(
                                  colors: track.artworkColors,
                                  size: effectiveArtwork,
                                  radius: 6,
                                ),
                                if (showText) ...[
                                  SizedBox(width: itemGap),
                                  Expanded(
                                    child: Column(
                                      mainAxisAlignment:
                                          MainAxisAlignment.center,
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      mainAxisSize: MainAxisSize.min,
                                      children: [
                                        Text(
                                          track.title,
                                          maxLines: 1,
                                          softWrap: false,
                                          overflow: TextOverflow.ellipsis,
                                          style: TextStyle(
                                            fontSize: 13.5,
                                            height: 15 / 13.5,
                                            fontWeight: FontWeight.w600,
                                            color: colorScheme.onSurface,
                                          ),
                                        ),
                                        if (widget.showArtist)
                                          Text(
                                            track.artist,
                                            maxLines: 1,
                                            softWrap: false,
                                            overflow: TextOverflow.ellipsis,
                                            style: TextStyle(
                                              fontSize: 11.5,
                                              height: 14 / 11.5,
                                              color: colorScheme.onSurface
                                                  .withValues(alpha: 0.64),
                                            ),
                                          ),
                                      ],
                                    ),
                                  ),
                                ],
                              ],
                            ),
                          ),
                        ),
                      ),
                      if (showBars) ...[
                        const SizedBox(width: 4),
                        Opacity(
                          opacity: (1.0 - compact / 0.7).clamp(0.0, 1.0),
                          child: _MiniDancingBars(
                            isPlaying: widget.state.isPlaying,
                            color: colorScheme.onSurface.withValues(
                              alpha: 0.72,
                            ),
                          ),
                        ),
                      ],
                      SizedBox(width: ultraNarrow ? 2 : 4),
                      _MiniIconButton(
                        icon: widget.state.isPlaying
                            ? Icons.pause_rounded
                            : Icons.play_arrow_rounded,
                        size: effectiveControl,
                        iconSize: effectiveIcon,
                        color: colorScheme.onSurface,
                        semanticLabel: widget.state.isPlaying ? '暂停' : '播放',
                        onTap: () {
                          HapticFeedback.selectionClick();
                          widget.state.onTogglePlayPause();
                        },
                      ),
                      if (showNext)
                        SizedBox(
                          width: (effectiveControl + 2) * nextAlpha,
                          child: Opacity(
                            opacity: nextAlpha,
                            child: _MiniIconButton(
                              icon: Icons.fast_forward_rounded,
                              size: effectiveControl,
                              iconSize: effectiveIcon,
                              color: colorScheme.onSurface,
                              semanticLabel: '下一首',
                              onTap: () {
                                HapticFeedback.selectionClick();
                                widget.state.onNext();
                              },
                            ),
                          ),
                        ),
                    ],
                  ),
                );
              },
            ),
          ),
        ),
      ),
    );
  }
}

/// Two-way mini-player -> full-screen Now Playing host corresponding to
/// `MeloXPlayerScaffold`.
class GlassPlayerScaffold extends StatefulWidget {
  const GlassPlayerScaffold({
    super.key,
    required this.state,
    this.showVolumeSlider = true,
    this.onShowActions,
    required this.builder,
  });

  final GlassPlaybackState state;
  final bool showVolumeSlider;
  final VoidCallback? onShowActions;
  final Widget Function(
    BuildContext context,
    Widget Function(BuildContext context, double collapseProgress) miniPlayer,
  )
  builder;

  @override
  State<GlassPlayerScaffold> createState() => _GlassPlayerScaffoldState();
}

class _GlassPlayerScaffoldState extends State<GlassPlayerScaffold>
    with SingleTickerProviderStateMixin {
  late final AnimationController _expand = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 380),
  );
  bool _expanded = false;
  double _dragDismissOffset = 0.0;

  void _openPlayer() {
    if (!widget.state.hasMedia) return;
    setState(() => _expanded = true);
    _expand.forward();
  }

  void _closePlayer() {
    _expand.reverse().whenComplete(() {
      if (mounted) {
        setState(() {
          _expanded = false;
          _dragDismissOffset = 0.0;
        });
      }
    });
  }

  @override
  void dispose() {
    _expand.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final curved = CurvedAnimation(
      parent: _expand,
      curve: Curves.easeOutCubic,
      reverseCurve: Curves.easeInCubic,
    );

    return Stack(
      fit: StackFit.expand,
      children: [
        widget.builder(
          context,
          (context, collapseProgress) => GlassMiniPlayer(
            state: widget.state,
            collapseProgress: collapseProgress,
            onExpand: _openPlayer,
          ),
        ),
        if (_expanded || _expand.value > 0)
          AnimatedBuilder(
            animation: curved,
            builder: (context, child) {
              final t = curved.value;
              final h = MediaQuery.sizeOf(context).height;
              final dy = (1.0 - t) * h + _dragDismissOffset;
              return Positioned.fill(
                child: Transform.translate(
                  offset: Offset(0, math.max(0.0, dy)),
                  child: Opacity(opacity: t.clamp(0.0, 1.0), child: child),
                ),
              );
            },
            child: _FullNowPlayingSheet(
              state: widget.state,
              showVolumeSlider: widget.showVolumeSlider,
              onShowActions: widget.onShowActions,
              onDismiss: _closePlayer,
              onDragUpdate: (dy) => setState(
                () => _dragDismissOffset = math.max(0.0, _dragDismissOffset + dy),
              ),
              onDragEnd: (velocity) {
                if (_dragDismissOffset > 120 || velocity > 700) {
                  _closePlayer();
                } else {
                  setState(() => _dragDismissOffset = 0.0);
                }
              },
            ),
          ),
      ],
    );
  }
}

class _FullNowPlayingSheet extends StatelessWidget {
  const _FullNowPlayingSheet({
    required this.state,
    required this.showVolumeSlider,
    required this.onShowActions,
    required this.onDismiss,
    required this.onDragUpdate,
    required this.onDragEnd,
  });

  final GlassPlaybackState state;
  final bool showVolumeSlider;
  final VoidCallback? onShowActions;
  final VoidCallback onDismiss;
  final ValueChanged<double> onDragUpdate;
  final ValueChanged<double> onDragEnd;

  String _formatTime(int seconds) {
    final m = seconds ~/ 60;
    final s = seconds % 60;
    return '$m:${s.toString().padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) {
    final track = state.currentTrack;
    final palette = track.artworkColors;
    final elapsed = (state.progress * track.durationSeconds).round();
    final remaining = math.max(0, track.durationSeconds - elapsed);

    return GestureDetector(
      onVerticalDragUpdate: (d) => onDragUpdate(d.delta.dy),
      onVerticalDragEnd: (d) => onDragEnd(d.primaryVelocity ?? 0),
      child: Material(
        color: Colors.transparent,
        child: Container(
          decoration: BoxDecoration(
            borderRadius: const BorderRadius.vertical(top: Radius.circular(36)),
            gradient: LinearGradient(
              begin: Alignment.topLeft,
              end: Alignment.bottomRight,
              colors: [
                Color.lerp(palette.first, Colors.black, 0.35)!,
                Color.lerp(palette.last, Colors.black, 0.55)!,
                const Color(0xFF0E0F14),
              ],
            ),
          ),
          child: SafeArea(
            child: LayoutBuilder(
              builder: (context, constraints) {
                final artworkSide = math.min(
                  268.0,
                  math.max(140.0, constraints.maxHeight * 0.36),
                );
                return Padding(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 28,
                    vertical: 12,
                  ),
                  child: Column(
                    children: [
                      GestureDetector(
                        behavior: HitTestBehavior.opaque,
                        onTap: onDismiss,
                        child: Padding(
                          padding: const EdgeInsets.symmetric(vertical: 8),
                          child: Container(
                            width: 44,
                            height: 5,
                            decoration: BoxDecoration(
                              color: Colors.white.withValues(alpha: 0.38),
                              borderRadius: BorderRadius.circular(3),
                            ),
                          ),
                        ),
                      ),
                      const Spacer(),
                      AnimatedScale(
                        duration: const Duration(milliseconds: 360),
                        curve: Curves.easeOutBack,
                        scale: state.isPlaying ? 1.0 : 0.84,
                        child: _TrackArtwork(
                          colors: track.artworkColors,
                          size: artworkSide,
                          radius: 20,
                          elevated: true,
                        ),
                      ),
                      const Spacer(),
                      Row(
                        children: [
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  track.title,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: const TextStyle(
                                    fontSize: 22,
                                    fontWeight: FontWeight.w700,
                                    color: Colors.white,
                                  ),
                                ),
                                const SizedBox(height: 2),
                                Text(
                                  track.artist,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: TextStyle(
                                    fontSize: 16,
                                    color: Colors.white.withValues(alpha: 0.72),
                                  ),
                                ),
                              ],
                            ),
                          ),
                          GlassButton(
                            width: 40,
                            height: 40,
                            padding: EdgeInsets.zero,
                            surfaceColor: Colors.white.withValues(alpha: 0.14),
                            onPressed: onShowActions ?? onDismiss,
                            child: const Icon(
                              Icons.more_horiz_rounded,
                              color: Colors.white,
                              size: 20,
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 14),
                      GlassSlider(
                        value: state.progress,
                        accentColor: Colors.white,
                        onChanged: state.onSeek,
                      ),
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          Text(
                            _formatTime(elapsed),
                            style: TextStyle(
                              fontSize: 12,
                              color: Colors.white.withValues(alpha: 0.65),
                            ),
                          ),
                          Text(
                            '-${_formatTime(remaining)}',
                            style: TextStyle(
                              fontSize: 12,
                              color: Colors.white.withValues(alpha: 0.65),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 12),
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                        children: [
                          IconButton(
                            iconSize: 38,
                            color: Colors.white,
                            onPressed: state.onPrevious,
                            icon: const Icon(Icons.fast_rewind_rounded),
                          ),
                          IconButton(
                            iconSize: 54,
                            color: Colors.white,
                            onPressed: state.onTogglePlayPause,
                            icon: Icon(
                              state.isPlaying
                                  ? Icons.pause_circle_filled_rounded
                                  : Icons.play_circle_filled_rounded,
                            ),
                          ),
                          IconButton(
                            iconSize: 38,
                            color: Colors.white,
                            onPressed: state.onNext,
                            icon: const Icon(Icons.fast_forward_rounded),
                          ),
                        ],
                      ),
                      if (showVolumeSlider) ...[
                        const SizedBox(height: 14),
                        Row(
                          children: [
                            Icon(
                              Icons.volume_down_rounded,
                              color: Colors.white.withValues(alpha: 0.7),
                              size: 20,
                            ),
                            const SizedBox(width: 10),
                            Expanded(
                              child: GlassSlider(
                                value: state.volume,
                                accentColor: Colors.white,
                                onChanged: state.onVolumeChange,
                              ),
                            ),
                            const SizedBox(width: 10),
                            Icon(
                              Icons.volume_up_rounded,
                              color: Colors.white.withValues(alpha: 0.7),
                              size: 20,
                            ),
                          ],
                        ),
                      ],
                      const SizedBox(height: 8),
                    ],
                  ),
                );
              },
            ),
          ),
        ),
      ),
    );
  }
}

class _TrackArtwork extends StatelessWidget {
  const _TrackArtwork({
    required this.colors,
    required this.size,
    required this.radius,
    this.elevated = false,
  });

  final List<Color> colors;
  final double size;
  final double radius;
  final bool elevated;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(radius),
        gradient: LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: colors.length >= 2
              ? colors
              : const [Color(0xFF1F4E79), Color(0xFF8E44AD)],
        ),
        boxShadow: elevated
            ? const [
                BoxShadow(
                  color: Color(0x55000000),
                  blurRadius: 30,
                  offset: Offset(0, 14),
                ),
              ]
            : null,
      ),
      alignment: Alignment.center,
      child: Icon(
        Icons.music_note_rounded,
        color: Colors.white.withValues(alpha: 0.88),
        size: size * 0.45,
      ),
    );
  }
}

class _MiniIconButton extends StatelessWidget {
  const _MiniIconButton({
    required this.icon,
    required this.size,
    required this.iconSize,
    required this.color,
    required this.semanticLabel,
    required this.onTap,
  });

  final IconData icon;
  final double size;
  final double iconSize;
  final Color color;
  final String semanticLabel;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: true,
      label: semanticLabel,
      child: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: onTap,
        child: SizedBox(
          width: size,
          height: size,
          child: Center(
            child: Icon(icon, size: iconSize, color: color),
          ),
        ),
      ),
    );
  }
}

class _MiniDancingBars extends StatefulWidget {
  const _MiniDancingBars({required this.isPlaying, required this.color});

  final bool isPlaying;
  final Color color;

  @override
  State<_MiniDancingBars> createState() => _MiniDancingBarsState();
}

class _MiniDancingBarsState extends State<_MiniDancingBars>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 900),
  );

  @override
  void initState() {
    super.initState();
    if (widget.isPlaying) {
      _controller.repeat();
    }
  }

  @override
  void didUpdateWidget(covariant _MiniDancingBars oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.isPlaying && !_controller.isAnimating) {
      _controller.repeat();
    } else if (!widget.isPlaying && _controller.isAnimating) {
      _controller.stop();
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 14,
      height: 16,
      child: AnimatedBuilder(
        animation: _controller,
        builder: (context, _) {
          final phase = _controller.value * math.pi * 2;
          return Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              for (var i = 0; i < 3; i++)
                Container(
                  width: 3,
                  height: widget.isPlaying
                      ? 4.0 + 11.0 * (0.5 + 0.5 * math.sin(phase + i * 1.9))
                      : 4.0,
                  decoration: BoxDecoration(
                    color: widget.color,
                    borderRadius: BorderRadius.circular(1.5),
                  ),
                ),
            ],
          );
        },
      ),
    );
  }
}
