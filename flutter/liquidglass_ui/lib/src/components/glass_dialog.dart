import 'package:flutter/material.dart';

import '../flclash/dialog.dart';
import '../flclash/icons/icons.dart';
import '../flclash/input.dart';
import '../flclash/liquid_glass.dart';
import '../flclash/shape.dart';

/// Action button descriptor corresponding to `dev.liquidglass.GlassDialogAction`.
class GlassDialogAction {
  const GlassDialogAction(
    this.text, {
    this.enabled = true,
    required this.onPressed,
  });

  final String text;
  final bool enabled;
  final VoidCallback onPressed;
}

/// iOS 27 Liquid Glass dialog corresponding to `dev.liquidglass.GlassDialog`,
/// powered directly by FlClash's [CommonDialog].
class GlassDialog extends StatelessWidget {
  const GlassDialog({
    super.key,
    required this.title,
    this.actions = const [],
    this.trailing,
    this.hasFields = false,
    this.destructive = false,
    this.padding,
    this.child,
  });

  final String title;
  final List<GlassDialogAction> actions;
  final Widget? trailing;
  final bool hasFields;
  final bool destructive;
  final EdgeInsets? padding;
  final Widget? child;

  @override
  Widget build(BuildContext context) {
    return CommonDialog(
      title: title,
      trailing: trailing,
      hasFields: hasFields,
      destructive: destructive,
      padding: padding,
      actions: [
        for (final action in actions)
          TextButton(
            onPressed: action.enabled ? action.onPressed : null,
            child: Text(action.text),
          ),
      ],
      child: child,
    );
  }
}

/// Convenience iOS 27 alert widget corresponding to `dev.liquidglass.GlassAlert`.
class GlassAlert extends StatelessWidget {
  const GlassAlert({
    super.key,
    required this.title,
    required this.message,
    this.actions = const [],
    this.destructive = false,
  });

  final String title;
  final String message;
  final List<GlassDialogAction> actions;
  final bool destructive;

  @override
  Widget build(BuildContext context) {
    return GlassDialog(
      title: title,
      actions: actions,
      destructive: destructive,
      child: Text(message),
    );
  }
}

/// Presents a [GlassDialog] / [GlassAlert] with FlClash's UIKit alert spring
/// motion (`showFloatingDialog`).
Future<T?> showGlassDialog<T>({
  required BuildContext context,
  required WidgetBuilder builder,
  bool dismissible = true,
}) {
  return showFloatingDialog<T>(
    context: context,
    dismissible: dismissible,
    child: Builder(builder: builder),
  );
}

/// Filled iOS 27 dialog / popup text field corresponding to
/// `dev.liquidglass.GlassDialogTextField` (including 2.0.1 password mask,
/// label, supporting/error text, enabled state and trailing icon).
class GlassDialogTextField extends StatefulWidget {
  const GlassDialogTextField({
    super.key,
    this.controller,
    this.initialValue,
    this.onChanged,
    this.onSubmitted,
    this.placeholder,
    this.label,
    this.supportingText,
    this.errorText,
    this.enabled = true,
    this.obscureText = false,
    this.showPasswordToggle = false,
    this.trailingIcon,
    this.keyboardType,
    this.textInputAction,
    this.autofocus = false,
  });

  final TextEditingController? controller;
  final String? initialValue;
  final ValueChanged<String>? onChanged;
  final ValueChanged<String>? onSubmitted;
  final String? placeholder;
  final String? label;
  final String? supportingText;
  final String? errorText;
  final bool enabled;
  final bool obscureText;
  final bool showPasswordToggle;
  final Widget? trailingIcon;
  final TextInputType? keyboardType;
  final TextInputAction? textInputAction;
  final bool autofocus;

  @override
  State<GlassDialogTextField> createState() => _GlassDialogTextFieldState();
}

class _GlassDialogTextFieldState extends State<GlassDialogTextField> {
  TextEditingController? _internalController;
  late bool _obscured = widget.obscureText;

  TextEditingController get _controller =>
      widget.controller ??
      (_internalController ??= TextEditingController(
        text: widget.initialValue ?? '',
      ));

  @override
  void didUpdateWidget(covariant GlassDialogTextField oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.obscureText != widget.obscureText) {
      _obscured = widget.obscureText;
    }
    if (widget.controller == null &&
        widget.initialValue != null &&
        widget.initialValue != oldWidget.initialValue &&
        _internalController != null &&
        _internalController!.text != widget.initialValue) {
      _internalController!.text = widget.initialValue!;
    }
  }

  @override
  void dispose() {
    _internalController?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final glass = LiquidGlassScope.of(context);
    final fill = glass ? glassFillOf(colorScheme) : null;

    Widget? suffix = widget.trailingIcon;
    if (suffix == null && widget.showPasswordToggle) {
      suffix = IconButton(
        onPressed: widget.enabled
            ? () => setState(() => _obscured = !_obscured)
            : null,
        icon: GlyphIcon(_obscured ? AppGlyphs.eye : AppGlyphs.eyeOff, size: 20),
      );
    }

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (widget.label != null)
          Padding(
            padding: const EdgeInsets.only(left: 4, bottom: 6),
            child: Text(
              widget.label!,
              style: TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w500,
                color: colorScheme.onSurfaceVariant,
              ),
            ),
          ),
        FilledInputTheme(
          fillColor: fill,
          borderRadius: AppRadius.all(24),
          contentPadding: const EdgeInsets.symmetric(
            horizontal: 14,
            vertical: 12,
          ),
          child: TextField(
            controller: _controller,
            enabled: widget.enabled,
            autofocus: widget.autofocus,
            obscureText: _obscured,
            keyboardType: widget.keyboardType,
            textInputAction: widget.textInputAction,
            onChanged: widget.onChanged,
            onSubmitted: widget.onSubmitted,
            decoration: InputDecoration(
              hintText: widget.placeholder,
              helperText: widget.supportingText,
              errorText: widget.errorText,
              suffixIcon: suffix,
            ),
          ),
        ),
      ],
    );
  }
}
