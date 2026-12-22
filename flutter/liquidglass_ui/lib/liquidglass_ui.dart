/// LiquidGlass UI for Flutter (iOS 27) — High-level Component Library
///
/// Aligned 1-to-1 with the native Compose `dev.liquidglass` component library
/// for Android < 13 and cross-platform Flutter applications.
///
/// For low-level FlClash rendering primitives (`LiquidGlass`, `LiquidGlassHost`,
/// `GooSurface`, `FloatingNavigationBar`, `CommonPopupMenu`, etc.), import
/// `package:liquidglass_ui/primitives.dart`.
library liquidglass_ui;

// High-level Public Component Library API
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

// Parameter enums referenced by high-level component signatures
export 'src/flclash/liquid_glass.dart' show LiquidGlassQuality;
export 'src/flclash/popup.dart' show PopupAnchorResolver, PopupPlacement;
