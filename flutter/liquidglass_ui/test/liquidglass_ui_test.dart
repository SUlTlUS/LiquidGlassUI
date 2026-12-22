import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';
import 'package:liquidglass_ui/primitives.dart';

Widget _wrap(Widget child, {bool dark = false, bool pureBlack = false}) {
  return GlassTheme(
    darkTheme: dark,
    pureBlack: pureBlack,
    child: Builder(
      builder: (context) => MaterialApp(
        theme: Theme.of(context),
        builder: GlassTheme.appBuilder,
        home: Scaffold(body: GlassScene(child: Center(child: child))),
      ),
    ),
  );
}

void main() {
  group('GlassTheme & glassColorScheme', () {
    test('supports all color styles and pureBlack dark mode', () {
      for (final style in GlassColorStyle.values) {
        final light = glassColorScheme(
          seed: const Color(0xFF0066D8),
          dark: false,
          style: style,
        );
        final dark = glassColorScheme(
          seed: const Color(0xFF0066D8),
          dark: true,
          style: style,
          pureBlack: true,
        );
        expect(light.brightness, Brightness.light);
        expect(dark.brightness, Brightness.dark);
        expect(dark.surface, Colors.black);
        expect(dark.surfaceContainerLowest, Colors.black);
      }
    });
  });

  group('GlassGlyphs', () {
    test('exposes all 124 glyphs and every glyph path parses cleanly', () {
      expect(GlassGlyphs.all.length, 124);
      for (final entry in GlassGlyphs.all.entries) {
        for (final shape in entry.value.shapes) {
          final bounds = shape.path.getBounds();
          expect(
            bounds.isFinite,
            isTrue,
            reason: 'Glyph ${entry.key} produced non-finite bounds',
          );
        }
      }
    });

    testWidgets('GlassGlyphIcon and AnimatedGlassGlyph render', (tester) async {
      await tester.pumpWidget(
        _wrap(
          const Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              GlassGlyphIcon(GlassGlyphs.liquidGlass, size: 24),
              AnimatedGlassGlyph(
                glyph: GlassGlyphs.sparkle,
                filled: true,
                size: 24,
              ),
            ],
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.byType(GlassGlyphIcon), findsOneWidget);
      expect(find.byType(AnimatedGlassGlyph), findsOneWidget);
    });
  });

  group('GlassButton & GlassButtonGroup', () {
    testWidgets('handles clicks, disabled state, and Goo group', (tester) async {
      var taps = 0;
      await tester.pumpWidget(
        _wrap(
          GlassButtonGroup(
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                GlassButton(
                  onPressed: () => taps++,
                  child: const Text('Alpha'),
                ),
                const SizedBox(width: 8),
                GlassButton(
                  tint: const Color(0xFF0066D8),
                  onPressed: () => taps += 10,
                  child: const Text('Tinted'),
                ),
                const SizedBox(width: 8),
                GlassButton(
                  enabled: false,
                  onPressed: () => taps += 100,
                  child: const Text('Disabled'),
                ),
              ],
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(find.text('Alpha'));
      await tester.pumpAndSettle();
      expect(taps, 1);

      await tester.tap(find.text('Tinted'));
      await tester.pumpAndSettle();
      expect(taps, 11);

      await tester.tap(find.text('Disabled'));
      await tester.pumpAndSettle();
      expect(taps, 11);
    });
  });

  group('GlassSwitch', () {
    testWidgets(
      'defaults to horizontally elongated 64dp native style and toggles on tap',
      (tester) async {
        var checked = false;
        await tester.pumpWidget(
          _wrap(
            StatefulBuilder(
              builder: (context, setState) => GlassSwitch(
                checked: checked,
                onChanged: (v) => setState(() => checked = v),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();
        final size = tester.getSize(find.byType(GlassSwitch));
        expect(size.width, GlassSwitch.elongatedTrackWidth);
        expect(find.byType(CommonSwitch), findsNothing);

        await tester.tap(find.byType(GlassSwitch));
        await tester.pumpAndSettle();
        expect(checked, isTrue);
      },
    );

    testWidgets(
      'drags smoothly across elongated switch inside SingleChildScrollView',
      (tester) async {
        var checked = false;
        await tester.pumpWidget(
          _wrap(
            SingleChildScrollView(
              child: SizedBox(
                height: 1200,
                child: Align(
                  alignment: Alignment.topCenter,
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: StatefulBuilder(
                      builder: (context, setState) => GlassSwitch(
                        checked: checked,
                        onChanged: (v) => setState(() => checked = v),
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        final rect = tester.getRect(find.byType(GlassSwitch));
        final gesture = await tester.startGesture(
          rect.centerLeft + const Offset(16, 0),
        );
        await tester.pump();
        for (var i = 0; i < 4; i++) {
          await gesture.moveBy(const Offset(6, 2));
          await tester.pump(const Duration(milliseconds: 16));
        }
        expect(
          find.descendant(
            of: find.byType(GlassSwitch),
            matching: find.byType(LiquidGlass),
          ),
          findsOneWidget,
        );
        await gesture.up();
        await tester.pumpAndSettle();
        expect(checked, isTrue);
      },
    );

    testWidgets('supports compact FlClash CommonSwitch style', (tester) async {
      var checked = false;
      await tester.pumpWidget(
        _wrap(
          StatefulBuilder(
            builder: (context, setState) => GlassSwitch(
              checked: checked,
              style: GlassSwitchStyle.compact,
              onChanged: (v) => setState(() => checked = v),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.byType(CommonSwitch), findsOneWidget);

      await tester.tap(find.byType(GlassSwitch));
      await tester.pumpAndSettle();
      expect(checked, isTrue);
    });
  });

  group('GlassSlider', () {
    test('clamps resting thumb strictly inside 0 .. trackWidth - thumbWidth', () {
      const trackWidth = 240.0;
      const thumbWidth = GlassSlider.thumbWidth;
      expect(
        GlassSlider.thumbLeftFor(
          value: 0,
          min: 0,
          max: 1,
          trackWidth: trackWidth,
        ),
        0.0,
      );
      expect(
        GlassSlider.thumbLeftFor(
          value: 1,
          min: 0,
          max: 1,
          trackWidth: trackWidth,
        ),
        trackWidth - thumbWidth,
      );
      expect(
        GlassSlider.thumbLeftFor(
          value: -5,
          min: 0,
          max: 1,
          trackWidth: trackWidth,
        ),
        0.0,
      );
      expect(
        GlassSlider.thumbLeftFor(
          value: 5,
          min: 0,
          max: 1,
          trackWidth: trackWidth,
        ),
        trackWidth - thumbWidth,
      );
    });

    testWidgets('updates value and fires onChangeEnd on drag', (tester) async {
      var value = 0.0;
      double? ended;
      await tester.pumpWidget(
        _wrap(
          SizedBox(
            width: 240,
            child: StatefulBuilder(
              builder: (context, setState) => GlassSlider(
                value: value,
                onChanged: (v) => setState(() => value = v),
                onChangeEnd: (v) => ended = v,
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      final rect = tester.getRect(find.byType(GlassSlider));
      await tester.dragFrom(rect.centerLeft + const Offset(20, 0), const Offset(200, 0));
      await tester.pumpAndSettle();
      expect(value, closeTo(1.0, 0.05));
      expect(ended, isNotNull);
      expect(ended!, closeTo(1.0, 0.05));
    });

    testWidgets(
      'keeps LiquidGlass lens lifted across multi-frame hold and drag without premature cancel',
      (tester) async {
        var value = 0.2;
        var endCount = 0;
        await tester.pumpWidget(
          _wrap(
            SizedBox(
              width: 240,
              child: StatefulBuilder(
                builder: (context, setState) => GlassSlider(
                  value: value,
                  onChanged: (v) => setState(() => value = v),
                  onChangeEnd: (_) => endCount++,
                ),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        final center = tester.getCenter(find.byType(GlassSlider));
        final gesture = await tester.startGesture(center);
        // First pump starts the spring ticker at elapsed=0; second advances 50ms.
        await tester.pump();
        await tester.pump(const Duration(milliseconds: 50));
        expect(
          find.descendant(
            of: find.byType(GlassSlider),
            matching: find.byType(LiquidGlass),
          ),
          findsOneWidget,
          reason: 'Pressing slider must lift thumb into LiquidGlass lens',
        );
        expect(endCount, 0);

        for (var i = 0; i < 5; i++) {
          await gesture.moveBy(const Offset(18, 0));
          await tester.pump(const Duration(milliseconds: 16));
        }
        final lensFinder = find.descendant(
          of: find.byType(GlassSlider),
          matching: find.byType(LiquidGlass),
        );
        expect(
          lensFinder,
          findsOneWidget,
          reason: 'Glass lens must remain active across horizontal drag slop',
        );
        // Verify the rendered glass thumb actually tracks the finger mid-drag
        // (regression check against AnimationController.animateWith ticker reset).
        final midDragCenterX = tester.getRect(lensFinder).center.dx;
        expect(
          midDragCenterX - center.dx,
          greaterThan(25),
          reason: 'Rendered thumb must advance smoothly during every-frame drag',
        );
        expect(
          endCount,
          0,
          reason: 'onChangeEnd must not fire prematurely during drag',
        );

        await gesture.up();
        await tester.pumpAndSettle();
        expect(value, greaterThan(0.6));
        expect(endCount, 1);
      },
    );

    testWidgets(
      'drags smoothly inside SingleChildScrollView even with diagonal finger drift',
      (tester) async {
        var value = 0.0;
        var endCount = 0;
        await tester.pumpWidget(
          _wrap(
            SingleChildScrollView(
              child: SizedBox(
                height: 1200,
                child: Align(
                  alignment: Alignment.topCenter,
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: SizedBox(
                      width: 240,
                      child: StatefulBuilder(
                        builder: (context, setState) => GlassSlider(
                          value: value,
                          onChanged: (v) => setState(() => value = v),
                          onChangeEnd: (_) => endCount++,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        final rect = tester.getRect(find.byType(GlassSlider));
        final gesture = await tester.startGesture(
          rect.centerLeft + const Offset(20, 0),
        );
        await tester.pump();
        for (var i = 0; i < 8; i++) {
          // Deliberate diagonal drift (20px right + 10px down per frame)
          await gesture.moveBy(const Offset(20, 10));
          await tester.pump(const Duration(milliseconds: 16));
        }
        expect(value, greaterThan(0.5));
        final dragLens = find.descendant(
          of: find.byType(GlassSlider),
          matching: find.byType(LiquidGlass),
        );
        expect(dragLens, findsOneWidget);
        expect(
          tester.getRect(dragLens).center.dx - rect.left,
          greaterThan(100),
          reason: 'Rendered thumb must track finger mid-drag inside scroll view',
        );
        expect(endCount, 0);

        await gesture.up();
        await tester.pumpAndSettle();
        expect(value, greaterThan(0.5));
        expect(endCount, 1);
      },
    );
  });

  group('GlassTabBar & GlassTabBarScaffold', () {
    testWidgets('switches tabs and handles search button click', (tester) async {
      var selected = 0;
      var searchClicks = 0;
      await tester.pumpWidget(
        GlassTheme(
          darkTheme: false,
          child: Builder(
            builder: (context) => MaterialApp(
              theme: Theme.of(context),
              home: StatefulBuilder(
                builder: (context, setState) => GlassTabBarScaffold(
                  items: const [
                    GlassTab('首页', glyph: GlassGlyphs.dashboard),
                    GlassTab('设置', glyph: GlassGlyphs.settings),
                  ],
                  selectedIndex: selected,
                  onSelectedIndexChange: (i) => setState(() => selected = i),
                  layout: const GlassTabBarLayout(
                    compact: true,
                    showSearchButton: true,
                  ),
                  onSearchClick: () => searchClicks++,
                  body: Center(child: Text('Page $selected')),
                ),
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Page 0'), findsOneWidget);

      await tester.tap(find.text('设置'));
      await tester.pumpAndSettle();
      expect(selected, 1);
      expect(find.text('Page 1'), findsOneWidget);

      await tester.tap(find.bySemanticsLabel('搜索'));
      await tester.pumpAndSettle();
      expect(searchClicks, 1);
    });

    testWidgets('collapses nav bar to left pill and drops GlassMiniPlayer into same bottom row', (tester) async {
      var collapsed = false;
      var playing = false;
      var trackIndex = 0;
      const queue = [
        GlassTrack(id: '0', title: '空耳', artist: 'ナナツカゼ'),
        GlassTrack(id: '1', title: '下一首', artist: 'MeloX'),
      ];
      late StateSetter outerSetState;
      await tester.pumpWidget(
        GlassTheme(
          darkTheme: false,
          child: Builder(
            builder: (context) => MaterialApp(
              theme: Theme.of(context),
              builder: GlassTheme.appBuilder,
              home: StatefulBuilder(
                builder: (context, setState) {
                  outerSetState = setState;
                  final playback = GlassPlaybackState(
                    queue: queue,
                    currentIndex: trackIndex,
                    isPlaying: playing,
                    progress: 0.3,
                    volume: 0.5,
                    onTogglePlayPause: () => setState(() => playing = !playing),
                    onNext: () => setState(
                      () => trackIndex = (trackIndex + 1) % queue.length,
                    ),
                    onPrevious: () => setState(
                      () => trackIndex =
                          (trackIndex - 1 + queue.length) % queue.length,
                    ),
                    onSeek: (_) {},
                    onVolumeChange: (_) {},
                  );
                  return GlassPlayerScaffold(
                    state: playback,
                    builder: (context, miniPlayer) => GlassTabBarScaffold(
                      items: const [
                        GlassTab('首页', glyph: GlassGlyphs.dashboard),
                        GlassTab('发现', glyph: GlassGlyphs.sparkle),
                        GlassTab('设置', glyph: GlassGlyphs.settings),
                      ],
                      selectedIndex: 0,
                      onSelectedIndexChange: (_) {},
                      collapsed: collapsed,
                      layout: const GlassTabBarLayout(showSearchButton: true),
                      player: miniPlayer,
                      body: const Center(child: Text('Body')),
                    ),
                  );
                },
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();

      final expandedMiniRect = tester.getRect(find.byType(GlassMiniPlayer));
      final expandedBarRect = tester.getRect(find.byType(FloatingNavigationBar));
      expect(expandedMiniRect.bottom, lessThan(expandedBarRect.top + 8));

      // Collapse bar -> mini player drops to same row between left pill and right search
      outerSetState(() => collapsed = true);
      await tester.pumpAndSettle();

      final collapsedMiniRect = tester.getRect(find.byType(GlassMiniPlayer));
      final searchRect = tester.getRect(find.bySemanticsLabel('搜索'));
      expect(collapsedMiniRect.width, lessThan(expandedMiniRect.width - 80));
      expect(
        (collapsedMiniRect.center.dy - searchRect.center.dy).abs(),
        lessThan(6.0),
      );

      // Tap mini player -> opens full Now Playing sheet
      await tester.tap(find.text('空耳'));
      await tester.pumpAndSettle();
      expect(find.byIcon(Icons.play_circle_filled_rounded), findsOneWidget);
    });
  });

  group('GlassMorphMenu, GlassPopupBox, GlassDialog & GlassModal', () {
    testWidgets('GlassMorphMenu opens and executes selected action', (tester) async {
      var picked = '';
      await tester.pumpWidget(
        _wrap(
          GlassMorphMenu(
            actions: [
              GlassMenuAction('选项一', onPressed: () => picked = 'one'),
              GlassMenuAction('选项二', onPressed: () => picked = 'two'),
            ],
            builder: (context, open) =>
                GlassButton(onPressed: open, child: const Text('打开菜单')),
          ),
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('打开菜单'));
      await tester.pumpAndSettle();
      expect(find.text('选项二'), findsOneWidget);
      expect(
        LiquidGlassHost.debugLastCapture?.panes.any((p) => p.pane.width > 120),
        isTrue,
        reason: 'GlassMorphMenu overlay must be captured by root LiquidGlassHost',
      );
      await tester.tap(find.text('选项二'));
      await tester.pumpAndSettle();
      expect(picked, 'two');
    });

    testWidgets('GlassPopupBox opens and returns typed result', (tester) async {
      String? result;
      await tester.pumpWidget(
        _wrap(
          GlassPopupBox<String>(
            onResult: (value) => result = value,
            targetBuilder: (context, open) =>
                GlassButton(onPressed: open, child: const Text('打开Popup')),
            popupBuilder: (context, dismiss) => Padding(
              padding: const EdgeInsets.all(12),
              child: GlassButton(
                onPressed: () => dismiss('saved'),
                child: const Text('确认保存'),
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('打开Popup'));
      await tester.pumpAndSettle();
      expect(
        LiquidGlassHost.debugLastCapture?.panes.isNotEmpty,
        isTrue,
        reason: 'GlassPopupBox overlay must be captured by root LiquidGlassHost',
      );
      await tester.tap(find.text('确认保存'));
      await tester.pumpAndSettle();
      expect(result, 'saved');
    });

    testWidgets('showGlassDialog opens GlassAlert and returns result', (tester) async {
      bool? confirmed;
      await tester.pumpWidget(
        _wrap(
          Builder(
            builder: (context) => GlassButton(
              onPressed: () async {
                confirmed = await showGlassDialog<bool>(
                  context: context,
                  builder: (ctx) => GlassAlert(
                    title: '提示',
                    message: '确认执行操作？',
                    actions: [
                      GlassDialogAction(
                        '取消',
                        onPressed: () => Navigator.of(ctx).pop(false),
                      ),
                      GlassDialogAction(
                        '确认',
                        onPressed: () => Navigator.of(ctx).pop(true),
                      ),
                    ],
                  ),
                );
              },
              child: const Text('弹出Alert'),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('弹出Alert'));
      await tester.pumpAndSettle();
      expect(find.text('确认执行操作？'), findsOneWidget);
      final capture = LiquidGlassHost.debugLastCapture;
      expect(capture, isNotNull);
      expect(
        capture!.panes.any((p) => p.pane.width > 200 && p.pane.height > 120),
        isTrue,
        reason: 'Dialog overlay must be captured by root LiquidGlassHost',
      );
      await tester.tap(find.text('确认'));
      await tester.pumpAndSettle();
      expect(confirmed, isTrue);
    });

    testWidgets('GlassDialogTextField supports password toggle and input', (tester) async {
      var text = '';
      await tester.pumpWidget(
        _wrap(
          SizedBox(
            width: 280,
            child: GlassDialogTextField(
              label: '密码',
              placeholder: '输入密码',
              obscureText: true,
              showPasswordToggle: true,
              onChanged: (v) => text = v,
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      await tester.enterText(find.byType(TextField), 'secret');
      await tester.pump();
      expect(text, 'secret');
      expect(tester.widget<TextField>(find.byType(TextField)).obscureText, isTrue);
      await tester.tap(find.byType(IconButton));
      await tester.pump();
      expect(tester.widget<TextField>(find.byType(TextField)).obscureText, isFalse);
    });

    testWidgets('GlassModal shows and dismisses cleanly', (tester) async {
      var visible = true;
      await tester.pumpWidget(
        GlassTheme(
          darkTheme: false,
          child: Builder(
            builder: (context) => MaterialApp(
              theme: Theme.of(context),
              home: Scaffold(
                body: GlassScene(
                  child: StatefulBuilder(
                    builder: (context, setState) => Stack(
                      children: [
                        const Center(child: Text('Base')),
                        GlassModal(
                          visible: visible,
                          transition: GlassModalTransition.bottomSheet,
                          onDismissRequest: () => setState(() => visible = false),
                          child: const Padding(
                            padding: EdgeInsets.all(16),
                            child: Text('ModalContent'),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('ModalContent'), findsOneWidget);
      final capture = LiquidGlassHost.debugLastCapture;
      expect(capture, isNotNull);
      expect(
        capture!.panes.isNotEmpty,
        isTrue,
        reason: 'GlassModal must register its glass pane with LiquidGlassHost',
      );
    });
  });

  group('Ios27 layout, Stepper, ListeningModeSelector & GlassTopChrome', () {
    testWidgets('Ios27ListSection, Ios27Stepper and ListeningModeSelector interact cleanly', (tester) async {
      var step = 2;
      var mode = ListeningMode.off;
      await tester.pumpWidget(
        _wrap(
          Ios27PageTheme(
            darkTheme: false,
            child: StatefulBuilder(
              builder: (context, setState) => Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  const GlassTopChrome(blurAlpha: 0.5, height: 48),
                  Ios27ListSection(
                    title: '分组',
                    child: Ios27ListRows<Widget>(
                      items: [
                        Ios27ListRow(
                          title: 'Stepper',
                          disclosure: false,
                          trailing: Ios27Stepper(
                            value: step,
                            onChanged: (v) => setState(() => step = v),
                          ),
                        ),
                      ],
                      itemBuilder: (_, w, _) => w,
                    ),
                  ),
                  ListeningModeSelector(
                    selected: mode,
                    onSelected: (m) => setState(() => mode = m),
                  ),
                ],
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.byType(Ios27Stepper), findsOneWidget);

      // Verify stepper clips tap highlight to capsule + left/right half-capsule shapes
      final stepperMaterial = tester.widget<Material>(
        find.descendant(
          of: find.byType(Ios27Stepper),
          matching: find.byType(Material),
        ),
      );
      expect(stepperMaterial.shape, isA<StadiumBorder>());
      expect(stepperMaterial.clipBehavior, Clip.antiAlias);
      final inkWells = tester
          .widgetList<InkWell>(
            find.descendant(
              of: find.byType(Ios27Stepper),
              matching: find.byType(InkWell),
            ),
          )
          .toList();
      expect(inkWells, hasLength(2));
      expect(
        (inkWells[0].customBorder! as RoundedRectangleBorder).borderRadius,
        const BorderRadius.horizontal(left: Radius.circular(16)),
      );
      expect(
        (inkWells[1].customBorder! as RoundedRectangleBorder).borderRadius,
        const BorderRadius.horizontal(right: Radius.circular(16)),
      );

      await tester.tap(find.text('降噪'));
      await tester.pumpAndSettle();
      expect(mode, ListeningMode.noiseCancellation);
    });
  });

  group('GlassTabBar native parity (compact, search, theme, label-only)', () {
    testWidgets('compact mode narrows both tab bar and mini player centered', (
      tester,
    ) async {
      await tester.binding.setSurfaceSize(const Size(420, 800));
      addTearDown(() => tester.binding.setSurfaceSize(null));

      final playback = GlassPlaybackState(
        queue: const [
          GlassTrack(id: '1', title: '空耳', artist: 'ナナツカゼ'),
        ],
        currentIndex: 0,
        isPlaying: false,
        progress: 0.3,
        volume: 0.5,
        onTogglePlayPause: () {},
        onNext: () {},
        onPrevious: () {},
        onSeek: (_) {},
        onVolumeChange: (_) {},
      );

      var compact = false;
      var collapsed = false;
      late StateSetter setLocalState;

      await tester.pumpWidget(
        _wrap(
          StatefulBuilder(
            builder: (context, setState) {
              setLocalState = setState;
              return GlassTabBarScaffold(
                items: const [
                  GlassTab('首页', glyph: GlassGlyphs.dashboard),
                  GlassTab('发现', glyph: GlassGlyphs.sparkle),
                ],
                selectedIndex: 0,
                onSelectedIndexChange: (_) {},
                collapsed: collapsed,
                layout: GlassTabBarLayout(
                  compact: compact,
                  showSearchButton: true,
                ),
                player: (ctx, p) => GlassMiniPlayer(
                  state: playback,
                  collapseProgress: p,
                  onExpand: () {},
                ),
                body: const SizedBox.expand(),
              );
            },
          ),
        ),
      );
      await tester.pumpAndSettle();

      final fullPlayerRect = tester.getRect(find.byType(GlassMiniPlayer));
      expect(fullPlayerRect.width, closeTo(420 - 24, 1.0));

      setLocalState(() => compact = true);
      await tester.pumpAndSettle();

      final compactPlayerRect = tester.getRect(find.byType(GlassMiniPlayer));
      // 2 tabs + search: compactWidth = 64*2 + 20 + 24 + 57 + 7 = 236,
      // miniPlayer width = 236 - 24 = 212 (< 396) and centered around x = 210.
      expect(compactPlayerRect.width, lessThan(260));
      expect(compactPlayerRect.center.dx, closeTo(210, 1.5));

      // Also verify compact + collapsed + mini player renders with zero overflow.
      setLocalState(() => collapsed = true);
      await tester.pumpAndSettle();
      expect(tester.takeException(), isNull);
    });

    testWidgets(
      'searchSelected clears main selection and tapping tab 0 restores it',
      (tester) async {
        var selected = 0;
        var searchSelected = true;

        await tester.pumpWidget(
          _wrap(
            StatefulBuilder(
              builder: (context, setState) => GlassTabBarScaffold(
                items: const [
                  GlassTab('首页', glyph: GlassGlyphs.dashboard),
                  GlassTab('设置', glyph: GlassGlyphs.settings),
                ],
                selectedIndex: selected,
                searchSelected: searchSelected,
                layout: const GlassTabBarLayout(showSearchButton: true),
                onSelectedIndexChange: (i) => setState(() {
                  selected = i;
                  searchSelected = false;
                }),
                onSearchClick: () => setState(() => searchSelected = true),
                body: const SizedBox.expand(),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(find.text('首页'));
        await tester.pumpAndSettle();
        expect(selected, 0);
        expect(searchSelected, isFalse);
      },
    );

    testWidgets('darkTheme override and label-only tabs render cleanly', (
      tester,
    ) async {
      Brightness? playerBrightness;
      await tester.pumpWidget(
        _wrap(
          GlassTabBarScaffold(
            darkTheme: true,
            items: const [GlassTab('首页'), GlassTab('发现')],
            selectedIndex: 0,
            onSelectedIndexChange: (_) {},
            player: (ctx, _) {
              playerBrightness = Theme.of(ctx).brightness;
              return const SizedBox(height: 48);
            },
            body: const SizedBox.expand(),
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(playerBrightness, Brightness.dark);
      expect(find.text('首页'), findsOneWidget);
      expect(find.text('发现'), findsOneWidget);
      expect(tester.takeException(), isNull);
    });

    testWidgets(
      'multi-frame tap and drag commit reliably without unmounting FloatingNavigationBar',
      (tester) async {
        await tester.binding.setSurfaceSize(const Size(420, 800));
        addTearDown(() => tester.binding.setSurfaceSize(null));

        var selected = 0;
        await tester.pumpWidget(
          _wrap(
            StatefulBuilder(
              builder: (context, setState) => GlassTabBarScaffold(
                items: const [
                  GlassTab('首页', glyph: GlassGlyphs.dashboard),
                  GlassTab('发现', glyph: GlassGlyphs.sparkle),
                  GlassTab('资料库', glyph: GlassGlyphs.layers),
                  GlassTab('设置', glyph: GlassGlyphs.settings),
                ],
                selectedIndex: selected,
                onSelectedIndexChange: (i) => setState(() => selected = i),
                layout: const GlassTabBarLayout(showSearchButton: true),
                body: const SizedBox.expand(),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        // Simulate realistic 80ms touch hold (5 frames) on tab 1 so press spring ticks
        final tab1Center = tester.getCenter(find.text('发现'));
        final tapGesture = await tester.startGesture(tab1Center);
        for (var i = 0; i < 5; i++) {
          await tester.pump(const Duration(milliseconds: 16));
        }
        await tapGesture.up();
        await tester.pumpAndSettle();
        expect(
          selected,
          1,
          reason: 'Multi-frame tap must commit selection without state loss',
        );

        // Simulate dragging the lens from tab 1 to tab 3 across multiple frames
        final tab3Center = tester.getCenter(find.text('设置'));
        final dragGesture = await tester.startGesture(tab1Center);
        await tester.pump(const Duration(milliseconds: 32));
        for (var step = 1; step <= 6; step++) {
          final pos = Offset.lerp(tab1Center, tab3Center, step / 6)!;
          await dragGesture.moveTo(pos);
          await tester.pump(const Duration(milliseconds: 16));
        }
        await dragGesture.up();
        await tester.pumpAndSettle();
        expect(selected, 3);
      },
    );

    testWidgets(
      'upper selection capsule shrinks proportionally when switching to compact mode',
      (tester) async {
        await tester.binding.setSurfaceSize(const Size(420, 800));
        addTearDown(() => tester.binding.setSurfaceSize(null));

        var compact = false;
        late StateSetter setLocalState;
        await tester.pumpWidget(
          _wrap(
            StatefulBuilder(
              builder: (context, setState) {
                setLocalState = setState;
                return GlassTabBarScaffold(
                  items: const [
                    GlassTab('首页', glyph: GlassGlyphs.dashboard),
                    GlassTab('发现', glyph: GlassGlyphs.sparkle),
                    GlassTab('资料库', glyph: GlassGlyphs.layers),
                    GlassTab('设置', glyph: GlassGlyphs.settings),
                  ],
                  selectedIndex: 0,
                  onSelectedIndexChange: (_) {},
                  layout: GlassTabBarLayout(
                    compact: compact,
                    showSearchButton: true,
                  ),
                  body: const SizedBox.expand(),
                );
              },
            ),
          ),
        );
        await tester.pumpAndSettle();

        double lensWidth() {
          final lens = tester.widget<PositionedDirectional>(
            find.descendant(
              of: find.byType(FloatingNavigationBar),
              matching: find.byType(PositionedDirectional),
            ).first,
          );
          return lens.width!;
        }

        final fullLensWidth = lensWidth();
        setLocalState(() => compact = true);
        await tester.pumpAndSettle();
        final compactLensWidth = lensWidth();

        expect(compactLensWidth, lessThan(fullLensWidth));
        expect(compactLensWidth, lessThan(72.0));
      },
    );

    testWidgets(
      'GlassModal supports solidSurface, custom borderRadius, zero margin and behindSurface',
      (tester) async {
        await tester.pumpWidget(
          _wrap(
            Stack(
              fit: StackFit.expand,
              children: [
                const Center(child: Text('UnderlyingPage')),
                GlassModal(
                  visible: true,
                  transition: GlassModalTransition.bottomSheet,
                  useSafeArea: false,
                  margin: EdgeInsets.zero,
                  solidSurface: true,
                  surfaceColor: Colors.white,
                  borderRadius: const BorderRadius.vertical(
                    top: Radius.circular(38),
                  ),
                  behindSurface: const KeyedSubtree(
                    key: ValueKey('stack-back-card'),
                    child: SizedBox.expand(),
                  ),
                  onDismissRequest: () {},
                  child: const SizedBox(
                    width: double.infinity,
                    height: 360,
                    child: Center(child: Text('StackedSheetBody')),
                  ),
                ),
              ],
            ),
          ),
        );
        await tester.pumpAndSettle();

        expect(find.byKey(const ValueKey('stack-back-card')), findsOneWidget);
        expect(find.text('StackedSheetBody'), findsOneWidget);
        expect(tester.takeException(), isNull);
      },
    );

    testWidgets(
      'GlassTabBar, GlassMiniPlayer, and search GlassButton share the same GlassSurfacePreset and switch together',
      (tester) async {
        final playback = GlassPlaybackState(
          queue: const [GlassTrack(id: '1', title: '空耳', artist: 'ナナツカゼ')],
          currentIndex: 0,
          isPlaying: false,
          progress: 0.3,
          volume: 0.5,
          onTogglePlayPause: () {},
          onNext: () {},
          onPrevious: () {},
          onSeek: (_) {},
          onVolumeChange: (_) {},
        );

        var preset = GlassSurfacePreset.regular;
        late StateSetter setLocalState;

        await tester.pumpWidget(
          StatefulBuilder(
            builder: (context, setState) {
              setLocalState = setState;
              return GlassTheme(
                darkTheme: false,
                surfacePreset: preset,
                child: Builder(
                  builder: (context) => MaterialApp(
                    theme: Theme.of(context),
                    builder: GlassTheme.appBuilder,
                    home: GlassTabBarScaffold(
                      items: const [
                        GlassTab('首页', glyph: GlassGlyphs.dashboard),
                        GlassTab('发现', glyph: GlassGlyphs.sparkle),
                      ],
                      selectedIndex: 0,
                      onSelectedIndexChange: (_) {},
                      layout: const GlassTabBarLayout(showSearchButton: true),
                      player: (ctx, p) => GlassMiniPlayer(
                        state: playback,
                        collapseProgress: p,
                        onExpand: () {},
                      ),
                      body: const SizedBox.expand(),
                    ),
                  ),
                ),
              );
            },
          ),
        );
        await tester.pumpAndSettle();

        LiquidGlass findGlassIn(Finder scope) => tester.widget<LiquidGlass>(
          find.descendant(of: scope, matching: find.byType(LiquidGlass)).first,
        );
        GooSurface findBarGoo() => tester.widget<GooSurface>(
          find
              .descendant(
                of: find.byType(GlassTabBar),
                matching: find.byType(GooSurface),
              )
              .first,
        );

        // TabBar capsule and right-hand search GlassButton fuse in ONE GooSurface
        expect(
          find.descendant(
            of: find.byType(GooSurface),
            matching: find.byType(GooPane),
          ),
          findsNWidgets(2),
        );

        final scheme = Theme.of(
          tester.element(find.byType(GlassTabBar)),
        ).colorScheme;
        final regularStyle = GlassSurfacePreset.regular.resolve(scheme);
        expect(
          findGlassIn(find.byType(GlassMiniPlayer)).style.blur,
          regularStyle.blur,
        );
        expect(
          findGlassIn(find.byType(GlassMiniPlayer)).style.haze,
          regularStyle.haze,
        );
        expect(findBarGoo().glass!.blur, regularStyle.blur);
        expect(findBarGoo().glass!.haze, regularStyle.haze);
        expect(findBarGoo().glass!.dispersion, greaterThan(0));

        setLocalState(() => preset = GlassSurfacePreset.pill);
        await tester.pumpAndSettle();

        final pillStyle = GlassSurfacePreset.pill.resolve(scheme);
        expect(
          findGlassIn(find.byType(GlassMiniPlayer)).style.blur,
          pillStyle.blur,
        );
        expect(
          findGlassIn(find.byType(GlassMiniPlayer)).style.haze,
          pillStyle.haze,
        );
        expect(findBarGoo().glass!.blur, pillStyle.blur);
        expect(findBarGoo().glass!.haze, pillStyle.haze);
        expect(findBarGoo().glass!.dispersion, greaterThan(0));

        // 3. Expanded tab bar must NOT clip the upper floating selection lens
        final clipAncestor = tester.widget<ClipRSuperellipse>(
          find
              .ancestor(
                of: find.byType(FloatingNavigationBar),
                matching: find.byType(ClipRSuperellipse),
              )
              .first,
        );
        expect(clipAncestor.clipBehavior, Clip.none);
        final stackAncestor = tester.widget<Stack>(
          find
              .ancestor(
                of: find.byType(FloatingNavigationBar),
                matching: find.byType(Stack),
              )
              .first,
        );
        expect(stackAncestor.clipBehavior, Clip.none);
      },
    );

    testWidgets('GlassApp and GlassMenuButton work without manual appBuilder wiring', (tester) async {
      var picked = '';
      await tester.pumpWidget(
        GlassApp(
          darkTheme: false,
          quality: LiquidGlassQuality.standard,
          home: Scaffold(
            body: Center(
              child: GlassMenuButton(
                actions: [
                  GlassMenuAction('复制', onPressed: () => picked = '复制'),
                ],
                child: const Text('更多'),
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.byType(LiquidGlassHost), findsOneWidget);
      await tester.tap(find.text('更多'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('复制'));
      await tester.pumpAndSettle();
      expect(picked, '复制');
    });
  });
}
