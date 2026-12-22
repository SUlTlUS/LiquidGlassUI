import 'package:flutter/material.dart';
import 'package:material_color_utilities/material_color_utilities.dart' show Hct;

import '../flclash/color.dart';
import '../flclash/liquid_glass.dart';
import '../flclash/shape.dart';
import '../flclash/typography.dart';

/// Color scheme style matching `dev.liquidglass.GlassColorStyle`.
enum GlassColorStyle { vivid, tinted, soft, monochrome }

/// Unified Liquid Glass surface material preset shared across [GlassTabBar],
/// [GlassMiniPlayer], [GlassButton], and [GlassButtonGroup].
enum GlassSurfacePreset {
  /// Clear refractive glass with focused rim highlight (`LiquidGlassStyle.regular`).
  regular,

  /// FlClash dock frosted-haze glass (`LiquidGlassStyle.pill`).
  pill;

  /// Resolves the underlying [LiquidGlassStyle] for [colorScheme].
  LiquidGlassStyle resolve(ColorScheme colorScheme) => switch (this) {
    GlassSurfacePreset.regular => LiquidGlassStyle.regular(colorScheme),
    GlassSurfacePreset.pill => LiquidGlassStyle.pill(colorScheme),
  };
}

/// Unified outer drop shadows shared across bottom chrome capsules (tab bar,
/// mini player, and search button) so their elevation and edges stay identical.
List<BoxShadow> glassChromeShadows(bool dark) => dark
    ? const [
        BoxShadow(
          color: Color(0x36000000),
          blurRadius: 16,
          offset: Offset(0, 5),
        ),
      ]
    : const [
        BoxShadow(
          color: Color(0x16000000),
          blurRadius: 14,
          offset: Offset(0, 4),
        ),
      ];

/// Scopes a local [GlassSurfacePreset] override to descendant glass controls
/// (such as [GlassMiniPlayer], [GlassButton], and [GlassButtonGroup]).
class GlassSurfacePresetScope extends InheritedWidget {
  const GlassSurfacePresetScope({
    super.key,
    required this.preset,
    required super.child,
  });

  final GlassSurfacePreset preset;

  static GlassSurfacePreset of(BuildContext context) {
    final scoped = context
        .dependOnInheritedWidgetOfExactType<GlassSurfacePresetScope>();
    if (scoped != null) return scoped.preset;
    return GlassTheme.maybeOf(context)?.surfacePreset ??
        GlassSurfacePreset.regular;
  }

  @override
  bool updateShouldNotify(GlassSurfacePresetScope oldWidget) =>
      preset != oldWidget.preset;
}

ColorStyle _toFlClashColorStyle(GlassColorStyle style) => switch (style) {
  GlassColorStyle.vivid => ColorStyle.vivid,
  GlassColorStyle.tinted => ColorStyle.tinted,
  GlassColorStyle.soft => ColorStyle.soft,
  GlassColorStyle.monochrome => ColorStyle.monochrome,
};

/// Generates an iOS 27 / FlClash seeded Material [ColorScheme], with optional
/// pure-black dark surface roles matching `dev.liquidglass.glassColorScheme`.
ColorScheme glassColorScheme({
  required Color seed,
  required bool dark,
  GlassColorStyle style = GlassColorStyle.vivid,
  bool pureBlack = false,
}) {
  final colors = seededColorScheme(
    seedColor: seed,
    brightness: dark ? Brightness.dark : Brightness.light,
    style: _toFlClashColorStyle(style),
  );
  if (!dark || !pureBlack) {
    return colors;
  }
  final shift = Hct.fromInt(colors.surface.toARGB32()).tone;
  Color lower(Color color) {
    final hct = Hct.fromInt(color.toARGB32());
    return Color(
      Hct.from(hct.hue, hct.chroma, (hct.tone - shift).clamp(0.0, 100.0)).toInt(),
    );
  }

  return colors.copyWith(
    surface: Colors.black,
    surfaceDim: Colors.black,
    surfaceContainerLowest: Colors.black,
    surfaceContainerLow: lower(colors.surfaceContainerLow),
    surfaceContainer: lower(colors.surfaceContainer),
    surfaceContainerHigh: lower(colors.surfaceContainerHigh),
    surfaceContainerHighest: lower(colors.surfaceContainerHighest),
    surfaceBright: lower(colors.surfaceBright),
  );
}

/// Configuration resolved from [GlassTheme].
@immutable
class GlassThemeData {
  const GlassThemeData({
    required this.darkTheme,
    required this.accentColor,
    required this.colorStyle,
    required this.pureBlack,
    required this.backgroundColor,
    required this.quality,
    required this.surfacePreset,
    required this.limitButtonDrag,
    required this.colorScheme,
  });

  final bool darkTheme;
  final Color accentColor;
  final GlassColorStyle colorStyle;
  final bool pureBlack;
  final Color backgroundColor;
  final LiquidGlassQuality quality;
  final GlassSurfacePreset surfacePreset;
  final bool limitButtonDrag;
  final ColorScheme colorScheme;

  @override
  bool operator ==(Object other) =>
      other is GlassThemeData &&
      other.darkTheme == darkTheme &&
      other.accentColor == accentColor &&
      other.colorStyle == colorStyle &&
      other.pureBlack == pureBlack &&
      other.backgroundColor == backgroundColor &&
      other.quality == quality &&
      other.surfacePreset == surfacePreset &&
      other.limitButtonDrag == limitButtonDrag &&
      other.colorScheme == colorScheme;

  @override
  int get hashCode => Object.hash(
    darkTheme,
    accentColor,
    colorStyle,
    pureBlack,
    backgroundColor,
    quality,
    surfacePreset,
    limitButtonDrag,
    colorScheme,
  );
}

/// Top-level iOS 27 Liquid Glass theme provider corresponding to
/// `dev.liquidglass.GlassTheme`.
class GlassTheme extends StatelessWidget {
  const GlassTheme({
    super.key,
    this.darkTheme,
    this.accentColor = const Color(0xFF0066D8),
    this.colorStyle = GlassColorStyle.vivid,
    this.pureBlack = false,
    this.backgroundColor,
    this.quality = LiquidGlassQuality.ultra,
    this.surfacePreset = GlassSurfacePreset.regular,
    this.limitButtonDrag = true,
    this.enabled = true,
    required this.child,
  });

  final bool? darkTheme;
  final Color accentColor;
  final GlassColorStyle colorStyle;
  final bool pureBlack;
  final Color? backgroundColor;
  final LiquidGlassQuality quality;
  final GlassSurfacePreset surfacePreset;
  final bool limitButtonDrag;
  final bool enabled;
  final Widget child;

  static GlassThemeData? maybeOf(BuildContext context) =>
      context.dependOnInheritedWidgetOfExactType<_GlassThemeScope>()?.data;

  static GlassThemeData of(BuildContext context) {
    final existing = maybeOf(context);
    if (existing != null) {
      return existing;
    }
    final brightness = Theme.of(context).brightness;
    final dark = brightness == Brightness.dark;
    const accent = Color(0xFF0066D8);
    return GlassThemeData(
      darkTheme: dark,
      accentColor: accent,
      colorStyle: GlassColorStyle.vivid,
      pureBlack: false,
      backgroundColor: dark ? Colors.black : const Color(0xFFF2F2F7),
      quality: LiquidGlassQuality.ultra,
      surfacePreset: GlassSurfacePreset.regular,
      limitButtonDrag: true,
      colorScheme: glassColorScheme(seed: accent, dark: dark),
    );
  }

  /// Pass to `MaterialApp(builder: GlassTheme.appBuilder, ...)` so a single
  /// root [LiquidGlassHost] encloses the entire [Navigator] and [Overlay].
  /// This guarantees dialogs, alerts, menus, popups, and modals all refract
  /// the live page behind them (identical to FlClash's root host setup).
  static Widget appBuilder(BuildContext context, Widget? child) {
    final enabled = LiquidGlassScope.of(context);
    return LiquidGlassHost(
      enabled: enabled,
      child: child ?? const SizedBox.shrink(),
    );
  }

  @override
  Widget build(BuildContext context) {
    final resolvedDark =
        darkTheme ?? MediaQuery.platformBrightnessOf(context) == Brightness.dark;
    final resolvedBg =
        backgroundColor ??
        (resolvedDark ? Colors.black : const Color(0xFFF2F2F7));
    final scheme = glassColorScheme(
      seed: accentColor,
      dark: resolvedDark,
      style: colorStyle,
      pureBlack: pureBlack,
    );
    final data = GlassThemeData(
      darkTheme: resolvedDark,
      accentColor: accentColor,
      colorStyle: colorStyle,
      pureBlack: pureBlack,
      backgroundColor: resolvedBg,
      quality: quality,
      surfacePreset: surfacePreset,
      limitButtonDrag: limitButtonDrag,
      colorScheme: scheme,
    );
    final theme = ThemeData(
      useMaterial3: true,
      colorScheme: scheme,
      scaffoldBackgroundColor: resolvedBg,
    ).withAppShapes.withAppTypography;

    return _GlassThemeScope(
      data: data,
      child: Theme(
        data: theme,
        child: LiquidGlassScope(
          enabled: enabled,
          quality: quality,
          child: child,
        ),
      ),
    );
  }
}

class _GlassThemeScope extends InheritedWidget {
  const _GlassThemeScope({required this.data, required super.child});

  final GlassThemeData data;

  @override
  bool updateShouldNotify(_GlassThemeScope oldWidget) => data != oldWidget.data;
}

/// One-step root application widget combining [GlassTheme], [MaterialApp], and
/// [GlassTheme.appBuilder] so dialogs, alerts, menus, popups, and modals
/// automatically refract the live page behind them without 3-level nesting.
class GlassApp extends StatelessWidget {
  const GlassApp({
    super.key,
    this.title = '',
    this.home,
    this.routes = const <String, WidgetBuilder>{},
    this.initialRoute,
    this.onGenerateRoute,
    this.debugShowCheckedModeBanner = true,
    this.builder,
    this.darkTheme,
    this.accentColor = const Color(0xFF0066D8),
    this.colorStyle = GlassColorStyle.vivid,
    this.pureBlack = false,
    this.backgroundColor,
    this.quality = LiquidGlassQuality.ultra,
    this.surfacePreset = GlassSurfacePreset.regular,
    this.limitButtonDrag = true,
    this.enabled = true,
  });

  final String title;
  final Widget? home;
  final Map<String, WidgetBuilder> routes;
  final String? initialRoute;
  final RouteFactory? onGenerateRoute;
  final bool debugShowCheckedModeBanner;
  final TransitionBuilder? builder;
  final bool? darkTheme;
  final Color accentColor;
  final GlassColorStyle colorStyle;
  final bool pureBlack;
  final Color? backgroundColor;
  final LiquidGlassQuality quality;
  final GlassSurfacePreset surfacePreset;
  final bool limitButtonDrag;
  final bool enabled;

  @override
  Widget build(BuildContext context) {
    return GlassTheme(
      darkTheme: darkTheme,
      accentColor: accentColor,
      colorStyle: colorStyle,
      pureBlack: pureBlack,
      backgroundColor: backgroundColor,
      quality: quality,
      surfacePreset: surfacePreset,
      limitButtonDrag: limitButtonDrag,
      enabled: enabled,
      child: Builder(
        builder: (context) => MaterialApp(
          title: title,
          theme: Theme.of(context),
          debugShowCheckedModeBanner: debugShowCheckedModeBanner,
          home: home,
          routes: routes,
          initialRoute: initialRoute,
          onGenerateRoute: onGenerateRoute,
          builder: (context, child) {
            final wrapped = GlassTheme.appBuilder(context, child);
            return builder != null ? builder!(context, wrapped) : wrapped;
          },
        ),
      ),
    );
  }
}
