import 'package:flutter/material.dart';

import '../flclash/icons/icons.dart';
import '../flclash/popup.dart';
import 'glass_button.dart';
import 'glass_theme.dart';

/// Inline menu section header corresponding to `dev.liquidglass.GlassMenuSection`.
class GlassMenuSection {
  const GlassMenuSection({this.title});

  final String? title;

  CommonPopupMenuSection _toFlClash() => CommonPopupMenuSection(title: title);
}

/// Menu row item corresponding to `dev.liquidglass.GlassMenuAction`.
class GlassMenuAction {
  const GlassMenuAction(
    this.text, {
    this.subtitle,
    this.glyph,
    this.destructive = false,
    this.selected = false,
    this.section,
    this.subActions = const [],
    this.onPressed,
  });

  final String text;
  final String? subtitle;
  final Glyph? glyph;
  final bool destructive;
  final bool selected;
  final GlassMenuSection? section;
  final List<GlassMenuAction> subActions;
  final VoidCallback? onPressed;

  CommonPopupMenuItem _toFlClash() => CommonPopupMenuItem(
    label: text,
    subtitle: subtitle,
    glyph: glyph,
    danger: destructive,
    checked: selected ? true : null,
    section: section?._toFlClash(),
    subItems: [for (final sub in subActions) sub._toFlClash()],
    onPressed: onPressed,
  );
}

/// Source-button morphing multi-level glass menu corresponding to
/// `dev.liquidglass.GlassMorphMenu`, powered directly by FlClash's
/// [CommonPopupBox] and [CommonPopupMenu].
class GlassMorphMenu extends StatelessWidget {
  const GlassMorphMenu({
    super.key,
    required this.actions,
    required this.builder,
    this.maxVisibleItems,
    this.placement = PopupPlacement.overAnchorEnd,
  });

  final List<GlassMenuAction> actions;
  final Widget Function(BuildContext context, VoidCallback open) builder;
  final int? maxVisibleItems;
  final PopupPlacement placement;

  @override
  Widget build(BuildContext context) {
    return CommonPopupBox(
      placement: placement,
      targetBuilder: (open) => builder(context, open),
      popupBuilder: (_) => CommonPopupMenu(
        items: [for (final action in actions) action._toFlClash()],
        maxVisibleItems: maxVisibleItems,
      ),
    );
  }
}

/// Ready-to-use high-level menu button corresponding to
/// `dev.liquidglass.GlassMenuButton`, combining [GlassButton] and
/// [GlassMorphMenu] without requiring a manual target builder.
class GlassMenuButton extends StatelessWidget {
  const GlassMenuButton({
    super.key,
    required this.actions,
    required this.child,
    this.maxVisibleItems,
    this.placement = PopupPlacement.overAnchorEnd,
    this.tint,
    this.surfaceColor,
    this.surfacePreset,
    this.height = 52.0,
    this.minWidth,
    this.width,
    this.padding = const EdgeInsets.symmetric(horizontal: 16),
    this.enabled = true,
  });

  final List<GlassMenuAction> actions;
  final Widget child;
  final int? maxVisibleItems;
  final PopupPlacement placement;
  final Color? tint;
  final Color? surfaceColor;
  final GlassSurfacePreset? surfacePreset;
  final double height;
  final double? minWidth;
  final double? width;
  final EdgeInsetsGeometry padding;
  final bool enabled;

  @override
  Widget build(BuildContext context) {
    return GlassMorphMenu(
      actions: actions,
      maxVisibleItems: maxVisibleItems,
      placement: placement,
      builder: (_, open) => GlassButton(
        onPressed: enabled ? open : null,
        tint: tint,
        surfaceColor: surfaceColor,
        surfacePreset: surfacePreset,
        height: height,
        minWidth: minWidth,
        width: width,
        padding: padding,
        enabled: enabled,
        child: child,
      ),
    );
  }
}

/// Imperatively presents an iOS 27 morphing glass menu anchored to [anchorOf].
Future<void> showGlassMorphMenu({
  required BuildContext context,
  required List<GlassMenuAction> actions,
  required PopupAnchorResolver anchorOf,
  int? maxVisibleItems,
  PopupPlacement placement = PopupPlacement.overAnchorEnd,
}) {
  return Navigator.of(context).push<void>(
    CommonPopupRoute<void>(
      anchorOf: anchorOf,
      placement: placement,
      barrierLabel: MaterialLocalizations.of(context).modalBarrierDismissLabel,
      builder: (_) => CommonPopupMenu(
        items: [for (final action in actions) action._toFlClash()],
        maxVisibleItems: maxVisibleItems,
      ),
    ),
  );
}
