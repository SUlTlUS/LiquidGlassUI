/// Low-level iOS 27 / FlClash rendering and gesture primitives for advanced
/// customization. Regular apps should prefer `package:liquidglass_ui/liquidglass_ui.dart`.
library liquidglass_ui_primitives;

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
