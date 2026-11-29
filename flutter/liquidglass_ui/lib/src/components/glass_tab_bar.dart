import 'dart:math' as math;
import 'dart:ui' show lerpDouble;

import 'package:flutter/material.dart';
import 'package:flutter/physics.dart';

import '../flclash/goo.dart';
import '../flclash/icons/icons.dart';
import '../flclash/liquid_glass.dart';
import '../flclash/navigation_dock.dart';
import '../flclash/shape.dart';
import '../flclash/surface.dart';
import 'glass_button.dart';
import 'glass_scene.dart';
import 'glass_theme.dart';

/// Single tab definition corresponding to `dev.liquidglass.GlassTab`.
class GlassTab {
  const GlassTab(this.label, {this.glyph, this.icon});

  final String label;

  /// Optional FlClash vector [Glyph].
  final Glyph? glyph;

  /// Optional custom icon builder `(context, color, selected) => Widget`.
  final Widget Function(BuildContext context, Color color, bool selected)? icon;
}

/// Sole layout owner corresponding to `dev.liquidglass.GlassTabBarLayout`.
///
/// Defaults match `MeloXBottomChrome.kt` (`height = 57`, `horizontalMargin = 12`,
/// `bottomMargin = 8`, `searchSpacing = 7`).
@immutable
class GlassTabBarLayout {
  const GlassTabBarLayout({
    this.compact = false,
    this.height = 57.0,
    this.horizontalMargin = 12.0,
    this.bottomMargin = 8.0,
    this.showSearchButton = false,
    this.searchSpacing = 7.0,
    this.avoidNavigationBar = true,
  });

  final bool compact;
  final double height;
  final double horizontalMargin;
  final double bottomMargin;
  final bool showSearchButton;
  final double searchSpacing;
  final bool avoidNavigationBar;

  GlassTabBarLayout copyWith({
    bool? compact,
    double? height,
    double? horizontalMargin,
    double? bottomMargin,
    bool? showSearchButton,
    double? searchSpacing,
    bool? avoidNavigationBar,
  }) => GlassTabBarLayout(
    compact: compact ?? this.compact,
    height: height ?? this.height,
    horizontalMargin: horizontalMargin ?? this.horizontalMargin,
    bottomMargin: bottomMargin ?? this.bottomMargin,
    showSearchButton: showSearchButton ?? this.showSearchButton,
    searchSpacing: searchSpacing ?? this.searchSpacing,
    avoidNavigationBar: avoidNavigationBar ?? this.avoidNavigationBar,
  );
}

// Native MeloXBottomChrome constants
const double _chromeCompactSize = 46.0;
const double _chromeCompactWidth = 48.0;
const double _compactGap = 8.0;
const double _navExpandLeftShare = 1 / 3;
const double _pressMaxGrowth = 8.0;
const double _pressPullStretch = 0.12;

final SpringDescription _collapseSpring = SpringDescription.withDampingRatio(
  mass: 1.0,
  stiffness: 340.0,
  ratio: 0.70,
);
final SpringDescription _expandSpring = SpringDescription.withDampingRatio(
  mass: 1.0,
  stiffness: 360.0,
  ratio: 0.755,
);
final SpringDescription _mediaRevealSpring = SpringDescription.withDampingRatio(
  mass: 1.0,
  stiffness: 320.0,
  ratio: 0.78,
);

double _smoothStep(double x, double edge0, double edge1) {
  final t = ((x - edge0) / (edge1 - edge0)).clamp(0.0, 1.0);
  return t * t * (3.0 - 2.0 * t);
}

double _lerpBouncy(double a, double b, double t) => a + (b - a) * t;

Widget _glassOpacity(double opacity, Widget child) {
  final alpha = opacity.clamp(0.0, 1.0);
  return LiquidGlassFade(opacity: AlwaysStoppedAnimation(alpha), child: child);
}

/// Floating iOS 27 Liquid Glass tab bar corresponding to
/// `dev.liquidglass.GlassTabBar`, `MeloXTabBar.kt`, and `MeloXBottomChrome.kt`.
///
/// - When expanded (`collapsed == false`), the nav bar and optional search
///   button sit on the bottom row while the optional [player] floats 66dp
///   above at matching chrome width.
/// - When collapsed (`collapsed == true`), the SINGLE continuous nav glass
///   capsule springs to a left-anchored 48×46dp single-icon pill (fading only
///   its inner content so the glass never blinks), the search button springs to
///   a right-anchored 46×46dp circle, and the [player] drops smoothly into the
///   same bottom row filling the space between them.
/// - When [GlassTabBarLayout.compact] is true, the entire chrome (including
///   [player]) is constrained to `64 * tabs + 20 + horizontalMargin * 2 +
///   (showSearchButton ? height + searchSpacing : 0)` and centered horizontally,
///   matching native `MeloXTabBar.kt`.
class GlassTabBar extends StatefulWidget {
  const GlassTabBar({
    super.key,
    required this.items,
    required this.selectedIndex,
    required this.onSelectedIndexChange,
    this.layout = const GlassTabBarLayout(),
    this.darkTheme,
    this.accentColor,
    this.surfacePreset,
    this.collapsed = false,
    this.frosted = false,
    this.searchSelected = false,
    this.searchEnabled = true,
    this.onSearchClick,
    this.searchItem,
    this.actionIndices = const {},
    this.showLabels = true,
    this.player,
  });

  final List<GlassTab> items;
  final int selectedIndex;
  final ValueChanged<int> onSelectedIndexChange;
  final GlassTabBarLayout layout;

  /// Optional theme brightness override (`null` follows page theme, `false`
  /// forces light bar, `true` forces dark bar).
  final bool? darkTheme;
  final Color? accentColor;

  /// Optional unified glass preset applied to the tab bar capsule, mini player,
  /// and right-hand search button (`null` follows [GlassTheme.surfacePreset]).
  final GlassSurfacePreset? surfacePreset;
  final bool collapsed;
  final bool frosted;
  final bool searchSelected;
  final bool searchEnabled;
  final VoidCallback? onSearchClick;
  final GlassTab? searchItem;
  final Set<int> actionIndices;
  final bool showLabels;
  final Widget Function(BuildContext context, double collapseProgress)? player;

  @override
  State<GlassTabBar> createState() => _GlassTabBarState();
}

class _GlassTabBarState extends State<GlassTabBar>
    with TickerProviderStateMixin {
  late final AnimationController _collapse = AnimationController.unbounded(
    vsync: this,
    value: widget.collapsed ? 1.0 : 0.0,
  );
  late final AnimationController _mediaReveal = AnimationController.unbounded(
    vsync: this,
    value: widget.player != null ? 1.0 : 0.0,
  );
  late final AnimationController _searchReveal = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 260),
    value: widget.layout.showSearchButton ? 1.0 : 0.0,
  );
  late final AnimationController _compactReveal = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 260),
    value: widget.layout.compact ? 1.0 : 0.0,
  );

  final ValueNotifier<LiquidGlassGlow> _barGlow = ValueNotifier(
    LiquidGlassGlow.none,
  );
  final ValueNotifier<({double lift, double pull})> _barPress = ValueNotifier((
    lift: 0.0,
    pull: 0.0,
  ));

  late final Listenable _animations = Listenable.merge([
    _collapse,
    _mediaReveal,
    _searchReveal,
    _compactReveal,
  ]);

  @override
  void didUpdateWidget(covariant GlassTabBar oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.collapsed != widget.collapsed) {
      final target = widget.collapsed ? 1.0 : 0.0;
      final spring = widget.collapsed ? _collapseSpring : _expandSpring;
      _collapse.animateWith(
        SpringSimulation(spring, _collapse.value, target, _collapse.velocity),
      );
    }
    final hadMedia = oldWidget.player != null;
    final hasMedia = widget.player != null;
    if (hadMedia != hasMedia) {
      _mediaReveal.animateWith(
        SpringSimulation(
          _mediaRevealSpring,
          _mediaReveal.value,
          hasMedia ? 1.0 : 0.0,
          _mediaReveal.velocity,
        ),
      );
    }
    if (oldWidget.layout.showSearchButton != widget.layout.showSearchButton) {
      if (widget.layout.showSearchButton) {
        _searchReveal.forward();
      } else {
        _searchReveal.reverse();
      }
    }
    if (oldWidget.layout.compact != widget.layout.compact) {
      if (widget.layout.compact) {
        _compactReveal.forward();
      } else {
        _compactReveal.reverse();
      }
    }
  }

  @override
  void dispose() {
    _collapse.dispose();
    _mediaReveal.dispose();
    _searchReveal.dispose();
    _compactReveal.dispose();
    _barGlow.dispose();
    _barPress.dispose();
    super.dispose();
  }

  ThemeData _resolveTheme(BuildContext context) {
    final baseTheme = Theme.of(context);
    final effectiveAccent = widget.accentColor;
    if (widget.darkTheme != null) {
      final dark = widget.darkTheme!;
      final generated = glassColorScheme(
        seed: effectiveAccent ?? baseTheme.colorScheme.primary,
        dark: dark,
      );
      final scheme = effectiveAccent == null
          ? generated
          : generated.copyWith(primary: effectiveAccent);
      return baseTheme.copyWith(
        brightness: dark ? Brightness.dark : Brightness.light,
        colorScheme: scheme,
      );
    }
    if (effectiveAccent != null) {
      return baseTheme.copyWith(
        colorScheme: baseTheme.colorScheme.copyWith(primary: effectiveAccent),
      );
    }
    return baseTheme;
  }

  Widget _buildCompactIcon(
    BuildContext context,
    ColorScheme colorScheme,
    int safeSelected,
  ) {
    final tab = widget.searchSelected
        ? widget.items.first
        : widget.items[safeSelected];
    final color = widget.searchSelected
        ? colorScheme.onSurface
        : colorScheme.primary;
    final selected = !widget.searchSelected;
    if (tab.icon != null) {
      return tab.icon!(context, color, selected);
    }
    if (tab.glyph != null) {
      return GlyphIcon(tab.glyph!, size: 25, color: color, fill: 1);
    }
    final fallbackChar = tab.label.isNotEmpty
        ? String.fromCharCode(tab.label.runes.first)
        : '•';
    return Text(
      fallbackChar,
      maxLines: 1,
      style: TextStyle(
        fontSize: 15,
        fontWeight: FontWeight.w600,
        color: color,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    if (widget.items.isEmpty) return const SizedBox.shrink();

    final themed = _resolveTheme(context);
    final bottomPadding = widget.layout.avoidNavigationBar
        ? MediaQuery.paddingOf(context).bottom + widget.layout.bottomMargin
        : widget.layout.bottomMargin;

    final safeSelected = widget.selectedIndex.clamp(0, widget.items.length - 1);
    final destinations = [
      for (final item in widget.items)
        NavigationDockDestination(
          label: item.label,
          glyph: item.glyph,
          iconBuilder: item.icon,
          showLabel: widget.showLabels,
        ),
    ];

    final hasMedia = widget.player != null;
    final layout = widget.layout;

    Widget buildChrome(BuildContext context) {
      final colorScheme = Theme.of(context).colorScheme;
      final dark = colorScheme.brightness == Brightness.dark;
      final glass = LiquidGlassScope.of(context);
      final effectivePreset =
          widget.surfacePreset ?? GlassSurfacePresetScope.of(context);
      final surfaceStyle = effectivePreset.resolve(colorScheme);
      final chromeShadows = glassChromeShadows(dark);

      return AnimatedBuilder(
        animation: _animations,
        builder: (context, _) {
          final rawProgress = _collapse.value;
          final progress = rawProgress.clamp(0.0, 1.0);
          final bounceFrac = rawProgress.clamp(-0.25, 1.25);
          final searchPresence = Curves.easeInOut.transform(
            _searchReveal.value,
          );
          final compactPresence = Curves.easeInOutCubic.transform(
            _compactReveal.value,
          );
          final mediaReveal = _mediaReveal.value.clamp(0.0, 1.2);
          final mediaOpacity = _mediaReveal.value.clamp(0.0, 1.0);

          final dropStage = _smoothStep(progress, 0.78, 1.0);
          final expandedLayerAlpha = 1.0 - _smoothStep(progress, 0.43, 0.72);
          final compactLayerAlpha = _smoothStep(progress, 0.52, 0.82);

          final expandedBarHeight = layout.height;
          final navHeight = _lerpBouncy(
            expandedBarHeight,
            _chromeCompactSize,
            bounceFrac,
          ).clamp(36.0, 96.0);
          final searchSize = _lerpBouncy(
            expandedBarHeight,
            _chromeCompactSize,
            bounceFrac.clamp(0.0, 1.25),
          ).clamp(36.0, 96.0);

          final expandedChromeHeight = lerpDouble(
            expandedBarHeight + 7.0,
            expandedBarHeight + 67.0,
            mediaOpacity,
          )!;
          final chromeHeight = lerpDouble(
            expandedChromeHeight,
            56.0,
            dropStage,
          )!;

          final compactMaxWidth =
              64.0 * widget.items.length +
              20.0 +
              layout.horizontalMargin * 2 +
              (layout.height + layout.searchSpacing) * searchPresence;

          return LayoutBuilder(
            builder: (context, constraints) {
              final fullWidth = constraints.maxWidth.isFinite
                  ? constraints.maxWidth
                  : 360.0;
              final constrainedCompactWidth = math.min(
                fullWidth,
                compactMaxWidth,
              );
              final maxWidth = lerpDouble(
                fullWidth,
                constrainedCompactWidth,
                compactPresence,
              )!;

              final horizontalMargin = layout.horizontalMargin;
              final searchSpacing = layout.searchSpacing * searchPresence;
              final expandedNavWidth = math.max(
                48.0,
                maxWidth -
                    horizontalMargin * 2 -
                    searchSpacing -
                    expandedBarHeight * searchPresence,
              );
              final navWidth = _lerpBouncy(
                expandedNavWidth,
                _chromeCompactWidth,
                bounceFrac,
              ).clamp(40.0, fullWidth);

              final navOvershoot = math.max(0.0, navWidth - expandedNavWidth);
              final navLeft =
                  horizontalMargin - navOvershoot * _navExpandLeftShare;

              final compactMiniWidth = math.max(
                80.0,
                maxWidth -
                    horizontalMargin * 2 -
                    _chromeCompactWidth -
                    _compactGap -
                    (_chromeCompactSize + _compactGap) * searchPresence,
              );
              final compactMiniX =
                  horizontalMargin + _chromeCompactWidth + _compactGap;
              final miniWidth = _lerpBouncy(
                math.max(80.0, maxWidth - horizontalMargin * 2),
                compactMiniWidth,
                bounceFrac,
              ).clamp(64.0, fullWidth);
              final miniX = _lerpBouncy(
                horizontalMargin,
                compactMiniX,
                bounceFrac,
              );
              final expandedMiniLift = expandedBarHeight + 9.0;
              final miniLift =
                  _lerpBouncy(expandedMiniLift, 0.0, bounceFrac) * mediaReveal;
              final miniNudge = _lerpBouncy(0.0, 1.0, bounceFrac) * mediaReveal;

              final searchTab =
                  widget.searchItem ??
                  const GlassTab('搜索', glyph: AppGlyphs.search);
              final searchColor = widget.searchSelected
                  ? colorScheme.primary
                  : colorScheme.onSurface;

              // Keep the lifted upper selection lens completely unclipped when
              // expanded (so vertical lens growth and horizontal edge rubber-band
              // paint freely outside the bar capsule); only clip overflowing tab
              // labels while actually collapsing/expanding.
              final shouldClipMorph = progress > 0.01;
              final navInner = ClipRSuperellipse(
                borderRadius: AppRadius.full,
                clipBehavior: shouldClipMorph ? Clip.antiAlias : Clip.none,
                child: Stack(
                  clipBehavior: shouldClipMorph ? Clip.hardEdge : Clip.none,
                  fit: StackFit.expand,
                  children: [
                    if (expandedLayerAlpha > 0.01)
                      IgnorePointer(
                        ignoring: progress > 0.5,
                        child: _glassOpacity(
                          expandedLayerAlpha,
                          OverflowBox(
                            alignment: Alignment.centerLeft,
                            minWidth: expandedNavWidth,
                            maxWidth: expandedNavWidth,
                            minHeight: expandedBarHeight,
                            maxHeight: expandedBarHeight,
                            child: FloatingNavigationBar(
                              destinations: destinations,
                              selectedIndex: safeSelected,
                              hasSelection: !widget.searchSelected,
                              actionIndices: widget.actionIndices,
                              drawSurface: false,
                              glowNotifier: _barGlow,
                              pressNotifier: _barPress,
                              onSelected: widget.onSelectedIndexChange,
                            ),
                          ),
                        ),
                      ),
                    if (compactLayerAlpha > 0.01)
                      IgnorePointer(
                        ignoring: progress <= 0.5,
                        child: Opacity(
                          opacity: compactLayerAlpha,
                          child: Semantics(
                            button: true,
                            selected: !widget.searchSelected,
                            label: widget.items[safeSelected].label,
                            child: GestureDetector(
                              behavior: HitTestBehavior.opaque,
                              onTap: () => widget.onSelectedIndexChange(
                                widget.searchSelected ? 0 : safeSelected,
                              ),
                              child: Center(
                                child: _buildCompactIcon(
                                  context,
                                  colorScheme,
                                  safeSelected,
                                ),
                              ),
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              );

              // ONE continuous GooPane pill inside the shared bottom-row
              // GooSurface so the tab bar capsule and right-hand search button
              // flow together into a unified liquid glass surface on press/drag
              // and never blink during collapse/expand.
              final navCapsule = GooPane(
                repaint: _barPress,
                lift: () => _barPress.value.lift,
                child: navInner,
              );

              final transformedNavCapsule =
                  ValueListenableBuilder<({double lift, double pull})>(
                    valueListenable: _barPress,
                    builder: (_, press, child) {
                      final Matrix4 matrix;
                      if (press.lift == 0 && press.pull == 0) {
                        matrix = Matrix4.identity();
                      } else {
                        final longest = math.max(navWidth, navHeight);
                        final swell =
                            1 +
                            press.lift *
                                ElasticPress.growthOf(
                                  longest,
                                  maxGrowth: _pressMaxGrowth,
                                );
                        final scaleX =
                            swell *
                            (1 +
                                press.pull.abs() /
                                    math.max(1.0, navWidth) *
                                    _pressPullStretch);
                        final cx = navWidth / 2;
                        final cy = navHeight / 2;
                        matrix = Matrix4.diagonal3Values(scaleX, swell, 1)
                          ..setTranslationRaw(
                            cx * (1 - scaleX) + press.pull,
                            cy * (1 - swell),
                            0,
                          );
                      }
                      return Transform(transform: matrix, child: child);
                    },
                    child: navCapsule,
                  );

              return Align(
                alignment: Alignment.bottomCenter,
                child: SizedBox(
                  width: maxWidth,
                  height: chromeHeight,
                  child: Stack(
                    clipBehavior: Clip.none,
                    children: [
                      // 1. Mini player (top row when expanded -> drops into center bottom row when collapsed)
                      if (hasMedia || mediaOpacity > 0.01)
                        Positioned(
                          left: miniX,
                          bottom: math.max(0.0, miniLift - miniNudge),
                          width: miniWidth,
                          child: _glassOpacity(
                            mediaOpacity,
                            widget.player != null
                                ? widget.player!(context, progress)
                                : const SizedBox.shrink(),
                          ),
                        ),

                      // 2 & 3. Shared GooSurface fusing the Navigation Capsule
                      // and the right-hand Search Circle Button into one
                      // continuous smooth-min Liquid Glass surface on press/drag.
                      Positioned.fill(
                        child: GooSurface(
                          glass: glass ? surfaceStyle : null,
                          color: SurfaceLevel.floatingOf(
                            colorScheme,
                          ).colorOf(colorScheme),
                          shadows: glass
                              ? chromeShadows
                              : dockShadows(colorScheme),
                          child: Stack(
                            clipBehavior: Clip.none,
                            children: [
                              Positioned(
                                left: navLeft,
                                bottom: 0,
                                width: navWidth,
                                height: navHeight,
                                child: transformedNavCapsule,
                              ),
                              if (searchPresence > 0.01)
                                Positioned(
                                  right: horizontalMargin,
                                  bottom: 0,
                                  width: searchSize,
                                  height: searchSize,
                                  child: _glassOpacity(
                                    searchPresence,
                                    Transform.scale(
                                      scale: 0.72 + 0.28 * searchPresence,
                                      child: GlassButton(
                                        width: searchSize,
                                        height: searchSize,
                                        padding: EdgeInsets.zero,
                                        surfacePreset: effectivePreset,
                                        shadows: chromeShadows,
                                        enabled: widget.searchEnabled,
                                        semanticLabel: searchTab.label,
                                        onPressed: widget.searchEnabled
                                            ? (widget.onSearchClick ?? () {})
                                            : null,
                                        child: searchTab.icon != null
                                            ? searchTab.icon!(
                                                context,
                                                searchColor,
                                                widget.searchSelected,
                                              )
                                            : GlyphIcon(
                                                searchTab.glyph ??
                                                    AppGlyphs.search,
                                                size: lerpDouble(
                                                  23,
                                                  20,
                                                  progress,
                                                ),
                                                color: searchColor,
                                                fill: widget.searchSelected
                                                    ? 1
                                                    : 0,
                                              ),
                                      ),
                                    ),
                                  ),
                                ),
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
        },
      );
    }

    Widget chrome = Builder(builder: buildChrome);
    if (widget.surfacePreset != null) {
      chrome = GlassSurfacePresetScope(
        preset: widget.surfacePreset!,
        child: chrome,
      );
    }
    if (widget.frosted) {
      chrome = LiquidGlassScope(
        enabled: true,
        quality: LiquidGlassQuality.standard,
        child: chrome,
      );
    }

    return Theme(
      data: themed,
      child: Padding(
        padding: EdgeInsets.only(bottom: bottomPadding),
        child: RepaintBoundary(child: chrome),
      ),
    );
  }
}

/// Full-screen scaffold corresponding to `dev.liquidglass.GlassTabBarScaffold`.
///
/// Hosts [body] and the floating [GlassTabBar] inside a single [GlassScene]
/// so the bar always refracts real scrolling page content behind it.
class GlassTabBarScaffold extends StatelessWidget {
  const GlassTabBarScaffold({
    super.key,
    required this.items,
    required this.selectedIndex,
    required this.onSelectedIndexChange,
    required this.body,
    this.layout = const GlassTabBarLayout(),
    this.darkTheme,
    this.accentColor,
    this.surfacePreset,
    this.collapsed = false,
    this.frosted = false,
    this.searchSelected = false,
    this.searchEnabled = true,
    this.onSearchClick,
    this.searchItem,
    this.actionIndices = const {},
    this.showLabels = true,
    this.player,
    this.backgroundColor,
    this.overlay,
  });

  final List<GlassTab> items;
  final int selectedIndex;
  final ValueChanged<int> onSelectedIndexChange;
  final Widget body;
  final GlassTabBarLayout layout;
  final bool? darkTheme;
  final Color? accentColor;
  final GlassSurfacePreset? surfacePreset;
  final bool collapsed;
  final bool frosted;
  final bool searchSelected;
  final bool searchEnabled;
  final VoidCallback? onSearchClick;
  final GlassTab? searchItem;
  final Set<int> actionIndices;
  final bool showLabels;
  final Widget Function(BuildContext context, double collapseProgress)? player;
  final Color? backgroundColor;
  final Widget? overlay;

  @override
  Widget build(BuildContext context) {
    final bg =
        backgroundColor ??
        GlassTheme.maybeOf(context)?.backgroundColor ??
        Theme.of(context).scaffoldBackgroundColor;

    return Scaffold(
      backgroundColor: bg,
      body: GlassScene(
        child: Stack(
          fit: StackFit.expand,
          children: [
            body,
            ?overlay,
            Align(
              alignment: Alignment.bottomCenter,
              child: GlassTabBar(
                items: items,
                selectedIndex: selectedIndex,
                onSelectedIndexChange: onSelectedIndexChange,
                layout: layout,
                darkTheme: darkTheme,
                accentColor: accentColor,
                surfacePreset: surfacePreset,
                collapsed: collapsed,
                frosted: frosted,
                searchSelected: searchSelected,
                searchEnabled: searchEnabled,
                onSearchClick: onSearchClick,
                searchItem: searchItem,
                actionIndices: actionIndices,
                showLabels: showLabels,
                player: player,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
