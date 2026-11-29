import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

const _stackBorderRadius = BorderRadius.only(
  topLeft: Radius.circular(38),
  topRight: Radius.circular(38),
  bottomLeft: Radius.circular(9.5),
  bottomRight: Radius.circular(9.5),
);

const _floatingSheetBorderRadius = BorderRadius.only(
  topLeft: Radius.circular(32),
  topRight: Radius.circular(32),
  bottomLeft: Radius.circular(38),
  bottomRight: Radius.circular(38),
);

/// Mirrors `Ios27SheetsModal.kt` 1-to-1:
/// - `Type=Fullscreen` & `Type=Inspector`: 459dp floating refractive glass
///   bottom sheet (`margin: 8/0/8/8`, `32/38dp` corners, transparent scrim for
///   Inspector, 20% scrim for Fullscreen).
/// - `Type=Fullscreen Stack`: full-height opaque stacked sheet with a 10dp
///   peeking back card (`horizontal: 16dp` inset) sliding in lockstep.
/// - All three share `OriginalSheetChrome` (`58×4` grabber, `73×44` `Label`
///   leading glass pill, centered `Title`, `44×44` blue `✓` trailing button).
class Ios27SheetsModalExample extends StatelessWidget {
  const Ios27SheetsModalExample({
    super.key,
    required this.visible,
    required this.variant,
    required this.onDismiss,
    required this.onAction,
  });

  final bool visible;
  final String variant;
  final VoidCallback onDismiss;
  final VoidCallback onAction;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final media = MediaQuery.of(context);
    final isStack = variant == 'Type=Fullscreen Stack';
    final isInspector = variant == 'Type=Inspector';

    if (isStack) {
      final topInset = media.padding.top;
      // Leave room for the 10dp peeking back card cleanly below the status bar.
      final sheetHeight = math.max(240.0, media.size.height - topInset - 14.0);
      final backCardColor = colors.dark
          ? const Color(0xFF2C2C2E)
          : const Color(0xFFEAEAEF);

      return GlassModal(
        visible: visible,
        transition: GlassModalTransition.bottomSheet,
        useSafeArea: false,
        margin: EdgeInsets.zero,
        alignment: Alignment.bottomCenter,
        solidSurface: true,
        surfaceColor: colors.group,
        scrimColor: Colors.black.withValues(alpha: colors.dark ? 0.30 : 0.20),
        borderRadius: _stackBorderRadius,
        title: '模态面板 Type=Fullscreen Stack',
        onDismissRequest: onDismiss,
        behindSurface: Transform.translate(
          offset: const Offset(0, -10),
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: DecoratedBox(
              decoration: ShapeDecoration(
                color: backCardColor,
                shape: const RoundedSuperellipseBorder(
                  borderRadius: _stackBorderRadius,
                ),
              ),
            ),
          ),
        ),
        child: SizedBox(
          width: double.infinity,
          height: sheetHeight,
          child: _OriginalSheetChrome(
            onDismiss: onDismiss,
            onAction: onAction,
          ),
        ),
      );
    }

    // Type=Fullscreen and Type=Inspector: ColorPicker-backed 459dp floating
    // refractive glass sheet (`Ios27BottomSheetDialog` in `Ios27SheetsModal.kt`).
    final maxAllowedHeight = math.max(
      240.0,
      media.size.height - media.padding.top - 24.0,
    );
    final sheetHeight = math.min(459.0, maxAllowedHeight);
    return GlassModal(
      visible: visible,
      transition: GlassModalTransition.bottomSheet,
      useSafeArea: false,
      margin: const EdgeInsets.fromLTRB(8, 0, 8, 8),
      alignment: Alignment.bottomCenter,
      solidSurface: false,
      scrimColor: Colors.black.withValues(alpha: isInspector ? 0.0 : 0.20),
      borderRadius: _floatingSheetBorderRadius,
      title: isInspector ? '模态面板 Type=Inspector' : '模态面板 Type=Fullscreen',
      onDismissRequest: onDismiss,
      child: SizedBox(
        width: double.infinity,
        height: sheetHeight,
        child: _OriginalSheetChrome(
          onDismiss: onDismiss,
          onAction: onAction,
        ),
      ),
    );
  }
}

class _OriginalSheetChrome extends StatelessWidget {
  const _OriginalSheetChrome({
    required this.onDismiss,
    required this.onAction,
  });

  final VoidCallback onDismiss;
  final VoidCallback onAction;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final contentColor = colors.dark ? colors.label : const Color(0xFF1A1A1A);

    return Stack(
      children: [
        // Grabber: centered at top=5, 58x4dp, #CCCCCC
        Positioned(
          top: 5,
          left: 0,
          right: 0,
          child: Center(
            child: Container(
              width: 58,
              height: 4,
              decoration: BoxDecoration(
                color: const Color(0xFFCCCCCC),
                borderRadius: BorderRadius.circular(100),
              ),
            ),
          ),
        ),
        // Leading 73x44 glass pill button ("Label") at (16, 16)
        Positioned(
          top: 16,
          left: 16,
          child: GlassButton(
            width: 73,
            height: 44,
            padding: EdgeInsets.zero,
            semanticLabel: '关闭模态页面',
            onPressed: onDismiss,
            child: Text(
              'Label',
              maxLines: 1,
              style: Ios27Tokens.body.copyWith(
                color: contentColor,
                fontWeight: FontWeight.w500,
              ),
            ),
          ),
        ),
        // Centered Title at top=29
        Positioned(
          top: 29,
          left: 100,
          right: 100,
          child: Center(
            child: Text(
              'Title',
              maxLines: 1,
              style: Ios27Tokens.headline.copyWith(color: contentColor),
            ),
          ),
        ),
        // Trailing 44x44 accent blue checkmark button at (right=16, top=16)
        Positioned(
          top: 16,
          right: 16,
          child: GlassButton(
            width: 44,
            height: 44,
            padding: EdgeInsets.zero,
            tint: colors.accent,
            semanticLabel: '模态页面操作',
            onPressed: onAction,
            child: const GlassGlyphIcon(
              GlassGlyphs.check,
              size: 20,
              color: Color(0xFFF5F5F5),
            ),
          ),
        ),
      ],
    );
  }
}

/// Mirrors `Ios27ActivityViewExample.kt` 1-to-1:
/// - Full-height opaque bottom sheet (`top: topInset`, `38dp` top corners,
///   `#FFFFFF` / `#1C1C1E` surface, 20% / 30% scrim).
/// - 161dp Header with 58×4 grabber, 64×64 shadowed thumbnail, Title/Subtitle,
///   152×34 glass Collaborate toggle button, edit-permission link, and 44×44
///   circular glass Close button.
/// - Horizontal Contacts row (5 contacts + green Messages badges),
///   horizontal Apps row (AirDrop, Messages, Mail, Notes, Reminders),
///   4 circular Quick Actions, 2 grouped Action Lists (4 + 2 rows),
///   and bottom centered 139×50 glass `Edit Actions` button.
class Ios27ActivityViewExample extends StatelessWidget {
  const Ios27ActivityViewExample({
    super.key,
    required this.visible,
    required this.collaborate,
    required this.onToggleCollaborate,
    required this.onAction,
    required this.onDismiss,
  });

  final bool visible;
  final bool collaborate;
  final VoidCallback onToggleCollaborate;
  final ValueChanged<String> onAction;
  final VoidCallback onDismiss;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final media = MediaQuery.of(context);
    final topInset = media.padding.top;
    final bottomInset = media.padding.bottom;
    final sheetHeight = math.max(280.0, media.size.height - topInset);
    final surface = colors.dark ? const Color(0xFF1C1C1E) : Colors.white;
    final actionSurface = const Color(0xFF787880).withValues(
      alpha: colors.dark ? 0.20 : 0.10,
    );
    final groupSurface = const Color(0xFF787880).withValues(
      alpha: colors.dark ? 0.28 : 0.16,
    );

    return GlassModal(
      visible: visible,
      transition: GlassModalTransition.bottomSheet,
      useSafeArea: false,
      margin: EdgeInsets.only(top: topInset),
      alignment: Alignment.bottomCenter,
      solidSurface: true,
      surfaceColor: surface,
      scrimColor: Colors.black.withValues(alpha: colors.dark ? 0.30 : 0.20),
      borderRadius: const BorderRadius.vertical(top: Radius.circular(38)),
      title: '分享面板',
      onDismissRequest: onDismiss,
      child: SizedBox(
        width: double.infinity,
        height: sheetHeight,
        child: SingleChildScrollView(
          padding: EdgeInsets.only(bottom: bottomInset + 32),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              _ActivityHeader(
                collaborate: collaborate,
                actionSurface: actionSurface,
                onToggleCollaborate: onToggleCollaborate,
                onAction: onAction,
                onDismiss: onDismiss,
              ),
              _ActivitySeparator(dark: colors.dark),
              _ActivityContactsRow(onAction: onAction),
              _ActivitySeparator(dark: colors.dark),
              _ActivityAppsRow(onAction: onAction),
              _ActivitySeparator(dark: colors.dark),
              _ActivityQuickActionsRow(
                surface: groupSurface,
                onAction: onAction,
              ),
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 2, 16, 0),
                child: Column(
                  children: [
                    _ActivityActionGroup(
                      surface: groupSurface,
                      items: const [
                        ('Add to Reading List', Icons.menu_book_outlined),
                        ('Add Bookmark', Icons.bookmark_border_rounded),
                        ('Add to Favorites', Icons.star_border_rounded),
                        ('Add to Home Screen', Icons.add_box_outlined),
                      ],
                      onAction: onAction,
                    ),
                    const SizedBox(height: 20),
                    _ActivityActionGroup(
                      surface: groupSurface,
                      items: const [
                        ('Markup', Icons.edit_outlined),
                        ('Print', Icons.print_outlined),
                      ],
                      onAction: onAction,
                    ),
                    const SizedBox(height: 20),
                    GlassButton(
                      width: 139,
                      height: 50,
                      padding: EdgeInsets.zero,
                      surfaceColor: actionSurface,
                      semanticLabel: 'Edit Actions',
                      onPressed: () => onAction('Edit Actions'),
                      child: Text(
                        'Edit Actions',
                        style: Ios27Tokens.body.copyWith(
                          color: colors.label,
                          height: 18 / 17,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _ActivityHeader extends StatelessWidget {
  const _ActivityHeader({
    required this.collaborate,
    required this.actionSurface,
    required this.onToggleCollaborate,
    required this.onAction,
    required this.onDismiss,
  });

  final bool collaborate;
  final Color actionSurface;
  final VoidCallback onToggleCollaborate;
  final ValueChanged<String> onAction;
  final VoidCallback onDismiss;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return SizedBox(
      height: 161,
      child: Stack(
        children: [
          // Grabber 58x4 at top=5
          Positioned(
            top: 5,
            left: 0,
            right: 0,
            child: Center(
              child: Container(
                width: 58,
                height: 4,
                decoration: BoxDecoration(
                  color: colors.dark
                      ? Colors.white.withValues(alpha: 0.28)
                      : const Color(0xFF3C3C43).withValues(alpha: 0.30),
                  borderRadius: BorderRadius.circular(2.5),
                ),
              ),
            ),
          ),
          // Thumbnail 64x64 at (24, 30) with soft drop shadow
          Positioned(
            left: 24,
            top: 30,
            child: Container(
              width: 64,
              height: 64,
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(16),
                boxShadow: const [
                  BoxShadow(
                    color: Color(0x28000000),
                    blurRadius: 12,
                    offset: Offset(0, 4),
                  ),
                ],
                gradient: LinearGradient(
                  begin: Alignment.topLeft,
                  end: Alignment.bottomRight,
                  colors: colors.dark
                      ? const [Color(0xFF3A506B), Color(0xFF1C2541)]
                      : const [Color(0xFFCDE6F7), Color(0xFF6EA8E5)],
                ),
              ),
              child: Center(
                child: Container(
                  width: 34,
                  height: 34,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: colors.dark
                        ? const Color(0xFF78A9E6)
                        : const Color(0xFF2156C8),
                  ),
                ),
              ),
            ),
          ),
          // Title, Subtitle, Collaborate pill, Edit permission row
          Positioned(
            left: 104,
            top: 28,
            right: 72,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Title',
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: Ios27Tokens.body.copyWith(
                    height: 20 / 17,
                    fontWeight: FontWeight.w500,
                    color: colors.label,
                  ),
                ),
                const SizedBox(height: 1),
                Text(
                  'Subtitle',
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: Ios27Tokens.subheadline.copyWith(
                    height: 18 / 15,
                    color: colors.secondaryLabel,
                  ),
                ),
                const SizedBox(height: 12),
                GlassButton(
                  width: 156,
                  height: 34,
                  padding: const EdgeInsets.symmetric(horizontal: 12),
                  surfaceColor: actionSurface,
                  semanticLabel: 'Collaborate',
                  onPressed: onToggleCollaborate,
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Icon(Icons.group_outlined, size: 18, color: colors.label),
                      const SizedBox(width: 6),
                      Flexible(
                        child: Text(
                          collaborate ? 'Collaborating' : 'Collaborate',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: Ios27Tokens.subheadline.copyWith(
                            fontWeight: FontWeight.w600,
                            color: colors.label,
                          ),
                        ),
                      ),
                      const SizedBox(width: 4),
                      Icon(
                        Icons.chevron_right_rounded,
                        size: 16,
                        color: colors.secondaryLabel,
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 12),
                GestureDetector(
                  behavior: HitTestBehavior.opaque,
                  onTap: () => onAction('Only invited people can edit.'),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Flexible(
                        child: Text(
                          'Only invited people can edit.',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: Ios27Tokens.subheadline.copyWith(
                            height: 18 / 15,
                            color: colors.secondaryLabel,
                          ),
                        ),
                      ),
                      const SizedBox(width: 2),
                      Icon(
                        Icons.chevron_right_rounded,
                        size: 16,
                        color: colors.secondaryLabel,
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
          // Top-right 44x44 Close glass button at (right=16, top=16)
          Positioned(
            top: 16,
            right: 16,
            child: GlassButton(
              width: 44,
              height: 44,
              padding: EdgeInsets.zero,
              surfaceColor: actionSurface,
              semanticLabel: '关闭分享面板',
              onPressed: onDismiss,
              child: GlassGlyphIcon(
                GlassGlyphs.close,
                size: 18,
                color: colors.label,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _ActivitySeparator extends StatelessWidget {
  const _ActivitySeparator({required this.dark});

  final bool dark;

  @override
  Widget build(BuildContext context) {
    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 24),
      height: 1,
      color: dark
          ? Colors.white.withValues(alpha: 0.14)
          : const Color(0xFFE6E6E6),
    );
  }
}

class _ActivityContactsRow extends StatelessWidget {
  const _ActivityContactsRow({required this.onAction});

  final ValueChanged<String> onAction;

  static const _contacts = [
    ('Herland', 'Antezana', [Color(0xFF4F8FF7), Color(0xFF2B59C3)]),
    ('Rigo', 'Rangel', [Color(0xFFFF9F43), Color(0xFFEE5253)]),
    ('Magico and...', '2 People', [Color(0xFF8E8E93), Color(0xFF636366)]),
    ('Jenny', 'Court', [Color(0xFF54A0FF), Color(0xFF5F27CD)]),
    ('Alejandra', 'Delgado', [Color(0xFF1DD1A1), Color(0xFF10AC84)]),
  ];

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final greenBadge = colors.dark
        ? Ios27Tokens.greenDark
        : Ios27Tokens.greenLight;

    return SizedBox(
      height: 134,
      child: ListView.separated(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.fromLTRB(24, 14, 24, 0),
        itemCount: _contacts.length,
        separatorBuilder: (_, _) => const SizedBox(width: 14),
        itemBuilder: (context, index) {
          final (first, second, palette) = _contacts[index];
          final isGroup = index == 2;
          return GestureDetector(
            behavior: HitTestBehavior.opaque,
            onTap: () => onAction('$first $second'),
            child: SizedBox(
              width: 78,
              height: 108,
              child: Column(
                children: [
                  SizedBox(
                    width: 70,
                    height: 70,
                    child: Stack(
                      clipBehavior: Clip.none,
                      children: [
                        if (isGroup)
                          Container(
                            width: 70,
                            height: 70,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              color: colors.dark
                                  ? const Color(0xFF3A3A3C)
                                  : const Color(0xFFE5E5EA),
                            ),
                            child: Stack(
                              children: [
                                Positioned(
                                  left: 9,
                                  top: 9,
                                  child: _AvatarDisc(
                                    size: 37,
                                    initials: 'M',
                                    palette: const [
                                      Color(0xFF6C5CE7),
                                      Color(0xFFA29BFE),
                                    ],
                                  ),
                                ),
                                Positioned(
                                  left: 39,
                                  top: 39,
                                  child: _AvatarDisc(
                                    size: 22,
                                    initials: 'S',
                                    fontSize: 10,
                                    palette: const [
                                      Color(0xFF00B894),
                                      Color(0xFF55EFC4),
                                    ],
                                  ),
                                ),
                              ],
                            ),
                          )
                        else
                          _AvatarDisc(
                            size: 70,
                            initials: '${first[0]}${second[0]}',
                            palette: palette,
                          ),
                        Positioned(
                          right: 0,
                          bottom: 0,
                          child: Container(
                            width: 20,
                            height: 20,
                            decoration: BoxDecoration(
                              color: greenBadge,
                              borderRadius: BorderRadius.circular(5),
                            ),
                            child: const Icon(
                              Icons.chat_bubble_rounded,
                              size: 11,
                              color: Colors.white,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 5),
                  Text(
                    first,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    textAlign: TextAlign.center,
                    style: Ios27Tokens.caption2.copyWith(color: colors.label),
                  ),
                  Text(
                    second,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    textAlign: TextAlign.center,
                    style: Ios27Tokens.caption2.copyWith(
                      color: isGroup ? colors.secondaryLabel : colors.label,
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}

class _AvatarDisc extends StatelessWidget {
  const _AvatarDisc({
    required this.size,
    required this.initials,
    required this.palette,
    this.fontSize = 20,
  });

  final double size;
  final String initials;
  final List<Color> palette;
  final double fontSize;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        shape: BoxShape.circle,
        gradient: LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: palette,
        ),
      ),
      alignment: Alignment.center,
      child: Text(
        initials,
        style: TextStyle(
          color: Colors.white,
          fontSize: fontSize,
          fontWeight: FontWeight.w600,
        ),
      ),
    );
  }
}

class _ActivityAppsRow extends StatelessWidget {
  const _ActivityAppsRow({required this.onAction});

  final ValueChanged<String> onAction;

  static const _apps = [
    ('AirDrop', Icons.wifi_tethering_rounded, [Color(0xFFFFFFFF), Color(0xFFE8EEF5)], Color(0xFF007AFF)),
    ('Messages', Icons.chat_bubble_rounded, [Color(0xFF53E56C), Color(0xFF28CD41)], Colors.white),
    ('Mail', Icons.mail_rounded, [Color(0xFF47B5FF), Color(0xFF007AFF)], Colors.white),
    ('Notes', Icons.sticky_note_2_rounded, [Color(0xFFFFD60A), Color(0xFFFFB800)], Colors.white),
    ('Reminders', Icons.format_list_bulleted_rounded, [Color(0xFFFFFFFF), Color(0xFFF2F2F7)], Color(0xFFFF3B30)),
  ];

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return SizedBox(
      height: 128,
      child: ListView.separated(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.fromLTRB(24, 18, 24, 0),
        itemCount: _apps.length,
        separatorBuilder: (_, _) => const SizedBox(width: 14),
        itemBuilder: (context, index) {
          final (label, icon, bg, fg) = _apps[index];
          return GestureDetector(
            behavior: HitTestBehavior.opaque,
            onTap: () => onAction(label),
            child: SizedBox(
              width: 78,
              height: 92,
              child: Column(
                children: [
                  Container(
                    width: 66,
                    height: 66,
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(15),
                      gradient: LinearGradient(
                        begin: Alignment.topCenter,
                        end: Alignment.bottomCenter,
                        colors: bg,
                      ),
                      boxShadow: const [
                        BoxShadow(
                          color: Color(0x16000000),
                          blurRadius: 6,
                          offset: Offset(0, 2),
                        ),
                      ],
                    ),
                    child: Icon(icon, size: 34, color: fg),
                  ),
                  const SizedBox(height: 9),
                  Text(
                    label,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    textAlign: TextAlign.center,
                    style: Ios27Tokens.caption2.copyWith(color: colors.label),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}

class _ActivityQuickActionsRow extends StatelessWidget {
  const _ActivityQuickActionsRow({
    required this.surface,
    required this.onAction,
  });

  final Color surface;
  final ValueChanged<String> onAction;

  static const _actions = [
    ('Copy', Icons.copy_rounded),
    ('Add to Favorites', Icons.star_border_rounded),
    ('Add to Reading List', Icons.menu_book_outlined),
    ('Add Bookmark', Icons.bookmark_border_rounded),
  ];

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return SizedBox(
      height: 118,
      child: ListView.separated(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.fromLTRB(24, 14, 24, 0),
        itemCount: _actions.length,
        separatorBuilder: (_, _) => const SizedBox(width: 14),
        itemBuilder: (context, index) {
          final (label, icon) = _actions[index];
          return GestureDetector(
            behavior: HitTestBehavior.opaque,
            onTap: () => onAction(label),
            child: SizedBox(
              width: 78,
              height: 90,
              child: Column(
                children: [
                  Container(
                    width: 66,
                    height: 66,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: surface,
                    ),
                    child: Icon(icon, size: 28, color: colors.label),
                  ),
                  const SizedBox(height: 7),
                  Text(
                    label,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    textAlign: TextAlign.center,
                    style: Ios27Tokens.caption2.copyWith(color: colors.label),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}

class _ActivityActionGroup extends StatelessWidget {
  const _ActivityActionGroup({
    required this.surface,
    required this.items,
    required this.onAction,
  });

  final Color surface;
  final List<(String, IconData)> items;
  final ValueChanged<String> onAction;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final dividerColor = colors.dark
        ? Colors.white.withValues(alpha: 0.14)
        : const Color(0xFFD1D1D6);

    return ClipRRect(
      borderRadius: BorderRadius.circular(26),
      child: ColoredBox(
        color: surface,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (var i = 0; i < items.length; i++)
              InkWell(
                onTap: () => onAction(items[i].$1),
                child: SizedBox(
                  height: 52,
                  child: Stack(
                    children: [
                      if (i > 0)
                        Positioned(
                          top: 0,
                          left: 56,
                          right: 16,
                          child: Container(height: 1, color: dividerColor),
                        ),
                      Row(
                        children: [
                          SizedBox(
                            width: 56,
                            child: Center(
                              child: Icon(
                                items[i].$2,
                                size: 22,
                                color: colors.label,
                              ),
                            ),
                          ),
                          Expanded(
                            child: Padding(
                              padding: const EdgeInsets.only(right: 16),
                              child: Text(
                                items[i].$1,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: Ios27Tokens.body.copyWith(
                                  color: colors.label,
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}
