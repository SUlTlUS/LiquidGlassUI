/// LiquidGlass UI for Flutter (iOS 27)
///
/// Adapted directly from FlClash's iOS 27 Liquid Glass engine and aligned
/// 1-to-1 with the native Compose `dev.liquidglass` component library for
/// Android < 13 and cross-platform Flutter applications.
library liquidglass_ui;

// 1-to-1 Public Component Library API (mirrors dev.liquidglass & dev.liquidglass.ios27)
export 'src/components/glass_button.dart';
export 'src/components/glass_dialog.dart';
export 'src/components/glass_glyphs.dart';
export 'src/components/glass_listening_mode.dart';
export 'src/components/glass_menu.dart';
export 'src/components/glass_mini_player.dart';
export 'src/components/glass_modal.dart';
export 'src/components/glass_popup.dart';
export 'src/components/glass_scene.dart';
export 'src/components/glass_slider.dart';
export 'src/components/glass_switch.dart';
export 'src/components/glass_tab_bar.dart';
export 'src/components/glass_theme.dart';
export 'src/components/glass_top_chrome.dart';
export 'src/components/ios27_layout.dart';

// Underlying FlClash iOS 27 primitives (exported for advanced customization)
export 'src/flclash/dialog.dart' show AlertActions, CommonDialog, showFloatingDialog;
export 'src/flclash/goo.dart' show GooPane, GooSurface;
export 'src/flclash/liquid_glass.dart'
    show
        LiquidGlass,
        LiquidGlassFade,
        LiquidGlassGlow,
        LiquidGlassGroup,
        LiquidGlassHost,
        LiquidGlassQuality,
        LiquidGlassRim,
        LiquidGlassScope,
        LiquidGlassStyle;
export 'src/flclash/navigation_dock.dart'
    show
        ElasticButton,
        ElasticHover,
        ElasticPress,
        FloatingNavigationBar,
        NavigationDock,
        NavigationDockDestination;
export 'src/flclash/popup.dart'
    show
        CommonPopupBox,
        CommonPopupMenu,
        CommonPopupMenuItem,
        CommonPopupMenuSection,
        CommonPopupRoute,
        PopupAnchorResolver,
        PopupMenuCard,
        PopupPlacement;
export 'src/flclash/shape.dart' show AppCorner, AppRadius, AppShape;
export 'src/flclash/switch.dart' show CommonSwitch;
