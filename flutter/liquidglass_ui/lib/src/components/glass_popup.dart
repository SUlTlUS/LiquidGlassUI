import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';

import '../flclash/liquid_glass.dart';
import '../flclash/popup.dart';
import '../flclash/surface.dart';

/// Configuration corresponding to `dev.liquidglass.GlassPopupProperties`.
@immutable
class GlassPopupProperties {
  const GlassPopupProperties({
    this.modal = true,
    this.elevated = false,
    this.placement = PopupPlacement.overAnchorEnd,
  });

  final bool modal;
  final bool elevated;
  final PopupPlacement placement;
}

/// Controller for tracking and programmatically opening/dismissing a
/// [GlassPopupBox], corresponding to `dev.liquidglass.GlassPopupState<T>`.
class GlassPopupController<T> extends ChangeNotifier {
  bool _open = false;
  Future<T?> Function()? _opener;
  void Function([T? result])? _dismisser;

  bool get isOpen => _open;

  Future<T?> open() async {
    final opener = _opener;
    if (opener == null) return null;
    return opener();
  }

  void dismiss([T? result]) {
    _dismisser?.call(result);
  }

  void _attach({
    required Future<T?> Function() opener,
    required void Function([T? result]) dismisser,
  }) {
    _opener = opener;
    _dismisser = dismisser;
  }

  void _detach() {
    _opener = null;
    _dismisser = null;
  }

  void _setOpen(bool value) {
    if (_open == value) return;
    _open = value;
    notifyListeners();
  }
}

/// Source-anchored morphing glass popup returning a typed result [T],
/// corresponding to `dev.liquidglass.GlassPopupBox` + `GlassPopup`.
///
/// Uses FlClash's [CommonPopupRoute] so the source button morphs smoothly into
/// the popup platter and returns as a droplet on dismiss.
class GlassPopupBox<T> extends StatefulWidget {
  const GlassPopupBox({
    super.key,
    required this.targetBuilder,
    required this.popupBuilder,
    this.controller,
    this.properties = const GlassPopupProperties(),
    this.onResult,
    this.hideWhileOpen = true,
  });

  final Widget Function(BuildContext context, Future<T?> Function() open)
  targetBuilder;
  final Widget Function(
    BuildContext context,
    void Function([T? result]) dismiss,
  )
  popupBuilder;
  final GlassPopupController<T>? controller;
  final GlassPopupProperties properties;
  final ValueChanged<T?>? onResult;
  final bool hideWhileOpen;

  @override
  State<GlassPopupBox<T>> createState() => _GlassPopupBoxState<T>();
}

class _GlassPopupBoxState<T> extends State<GlassPopupBox<T>> {
  final _sourceKey = GlobalKey();
  bool _sourceHidden = false;
  CommonPopupRoute<T>? _route;

  @override
  void initState() {
    super.initState();
    widget.controller?._attach(opener: _open, dismisser: _dismiss);
  }

  @override
  void didUpdateWidget(covariant GlassPopupBox<T> oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.controller != widget.controller) {
      oldWidget.controller?._detach();
      widget.controller?._attach(opener: _open, dismisser: _dismiss);
    }
  }

  @override
  void dispose() {
    widget.controller?._detach();
    super.dispose();
  }

  Rect? _sourceRect() {
    if (!mounted) return null;
    final box = context.findRenderObject() as RenderBox?;
    if (box == null || !box.attached || !box.hasSize) return null;
    final navBox =
        Navigator.maybeOf(context)?.context.findRenderObject() as RenderBox?;
    final origin = box.localToGlobal(Offset.zero, ancestor: navBox);
    return origin & box.size;
  }

  Future<ui.Image?> _captureSource() async {
    final boundary = _sourceKey.currentContext?.findRenderObject();
    if (boundary is! RenderRepaintBoundary || !boundary.hasSize) return null;
    try {
      final ratio = MediaQuery.devicePixelRatioOf(context);
      return await LiquidGlass.withoutPanes(
        () => boundary.toImage(pixelRatio: ratio),
      );
    } catch (_) {
      return null;
    }
  }

  void _dismiss([T? result]) {
    final route = _route;
    if (route != null && route.isActive && mounted) {
      Navigator.of(context).pop<T>(result);
    }
  }

  Future<T?> _open() async {
    if (!mounted || (_route?.isActive ?? false)) return null;
    final navigator = Navigator.of(context);
    final colorScheme = Theme.of(context).colorScheme;
    final snapshot = ValueNotifier<ui.Image?>(null);
    final captured = await _captureSource();
    if (!mounted) {
      captured?.dispose();
      snapshot.dispose();
      return null;
    }
    snapshot.value = captured;

    final route = CommonPopupRoute<T>(
      anchorOf: _sourceRect,
      placement: widget.properties.placement,
      elevated: widget.properties.elevated,
      modal: widget.properties.modal,
      sourceColor: LiquidGlassScope.of(context)
          ? Colors.transparent
          : SurfaceLevel.floatingOf(colorScheme).colorOf(colorScheme),
      sourceImage: snapshot,
      barrierLabel: MaterialLocalizations.of(context).modalBarrierDismissLabel,
      builder: (routeContext) => PopupCardSurface(
        child: widget.popupBuilder(
          routeContext,
          ([result]) => Navigator.of(routeContext).pop<T>(result),
        ),
      ),
    );
    _route = route;
    widget.controller?._setOpen(true);
    if (widget.hideWhileOpen) {
      setState(() => _sourceHidden = true);
    }

    var cleaned = false;
    void cleanup() {
      if (cleaned) return;
      cleaned = true;
      if (_route == route) {
        _route = null;
      }
      widget.controller?._setOpen(false);
      if (mounted && _sourceHidden) {
        setState(() => _sourceHidden = false);
      }
      snapshot.value?.dispose();
      snapshot.dispose();
    }

    route.completed.whenComplete(cleanup);

    try {
      final result = await navigator.push<T>(route);
      if (mounted) {
        widget.onResult?.call(result);
      }
      return result;
    } catch (_) {
      cleanup();
      rethrow;
    }
  }

  @override
  Widget build(BuildContext context) {
    return RepaintBoundary(
      key: _sourceKey,
      child: Visibility(
        visible: !_sourceHidden,
        maintainSize: true,
        maintainAnimation: true,
        maintainState: true,
        child: widget.targetBuilder(context, _open),
      ),
    );
  }
}

/// Imperatively presents a custom iOS 27 glass popup anchored to [anchorOf].
Future<T?> showGlassPopup<T>({
  required BuildContext context,
  required PopupAnchorResolver anchorOf,
  required Widget Function(
    BuildContext context,
    void Function([T? result]) dismiss,
  )
  builder,
  GlassPopupProperties properties = const GlassPopupProperties(),
}) {
  return Navigator.of(context).push<T>(
    CommonPopupRoute<T>(
      anchorOf: anchorOf,
      placement: properties.placement,
      elevated: properties.elevated,
      modal: properties.modal,
      barrierLabel: MaterialLocalizations.of(context).modalBarrierDismissLabel,
      builder: (routeContext) => PopupCardSurface(
        child: builder(
          routeContext,
          ([result]) => Navigator.of(routeContext).pop<T>(result),
        ),
      ),
    ),
  );
}
