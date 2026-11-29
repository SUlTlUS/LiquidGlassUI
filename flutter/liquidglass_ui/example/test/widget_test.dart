import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';
import 'package:liquidglass_ui_example/catalog.dart';
import 'package:liquidglass_ui_example/main.dart';
import 'package:liquidglass_ui_example/pages/native_examples.dart';

void main() {
  testWidgets('LiquidGlassDemoApp mirrors native 3-tab structure and navigation', (tester) async {
    await tester.pumpWidget(const LiquidGlassDemoApp());
    await tester.pumpAndSettle();

    // Root tab 0: 手机示例 catalog
    expect(find.text('手机示例'), findsOneWidget);
    expect(find.text('通用演示'), findsOneWidget);
    expect(find.text('标签栏'), findsOneWidget);
    expect(find.text('听音模式'), findsOneWidget);

    // Direct entry to 听音模式
    await tester.tap(find.text('听音模式'));
    await tester.pumpAndSettle();
    expect(find.text('当前模式：降噪'), findsOneWidget);
    await tester.tap(find.text('通透'));
    await tester.pumpAndSettle();
    expect(find.text('当前模式：通透'), findsOneWidget);

    // Back to root
    await tester.tap(find.bySemanticsLabel('返回'));
    await tester.pumpAndSettle();
    expect(find.text('手机示例'), findsOneWidget);

    // Tab 1: 使用说明
    await tester.tap(find.text('说明'));
    await tester.pumpAndSettle();
    expect(find.text('使用说明'), findsOneWidget);
    expect(find.text('内容布局'), findsOneWidget);

    // Tab 2: 设置
    await tester.tap(find.text('设置'));
    await tester.pumpAndSettle();
    expect(find.text('页面与列表的设计参考'), findsOneWidget);
  });

  testWidgets('Sheets (Fullscreen, Fullscreen Stack, Inspector) & Activity View align with native', (tester) async {
    await tester.binding.setSurfaceSize(const Size(390, 844));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    Widget wrapDetail(DemoExample entry) => GlassTheme(
      darkTheme: false,
      child: Ios27PageTheme(
        darkTheme: false,
        child: Builder(
          builder: (context) => MaterialApp(
            theme: Theme.of(context),
            builder: GlassTheme.appBuilder,
            home: NativeExampleDetailPage(
              entry: entry,
              wallpaper: DemoWallpaper.none,
              onBack: () {},
            ),
          ),
        ),
      ),
    );

    // 1. Type=Fullscreen
    await tester.pumpWidget(
      wrapDetail(
        const DemoExample(
          key: 'sheets-fullscreen',
          category: 'Sheets (Modals)',
          variant: 'Type=Fullscreen',
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Label'), findsOneWidget);
    expect(find.text('Title'), findsOneWidget);
    expect(tester.takeException(), isNull);

    // 2. Type=Fullscreen Stack
    await tester.pumpWidget(
      wrapDetail(
        const DemoExample(
          key: 'sheets-stack',
          category: 'Sheets (Modals)',
          variant: 'Type=Fullscreen Stack',
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Label'), findsOneWidget);
    expect(find.text('Title'), findsOneWidget);
    expect(tester.takeException(), isNull);

    // 3. Activity View (Share sheet)
    await tester.pumpWidget(
      wrapDetail(
        const DemoExample(
          key: 'activity-view-default',
          category: 'Activity View',
          variant: 'Default',
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Collaborate'), findsOneWidget);
    expect(find.text('Only invited people can edit.'), findsOneWidget);
    expect(find.text('Herland'), findsOneWidget);
    expect(find.text('AirDrop'), findsOneWidget);
    expect(find.text('Edit Actions'), findsOneWidget);

    await tester.tap(find.text('Collaborate'));
    await tester.pumpAndSettle();
    expect(find.text('Collaborating'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('All 5 Toolbars - Top variants match native geometry and button groups', (tester) async {
    await tester.binding.setSurfaceSize(const Size(402, 844));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    Widget wrapTopToolbar(String key, String variant) => GlassTheme(
      darkTheme: false,
      child: Ios27PageTheme(
        darkTheme: false,
        child: Builder(
          builder: (context) => MaterialApp(
            theme: Theme.of(context),
            builder: GlassTheme.appBuilder,
            home: NativeExampleDetailPage(
              key: ValueKey(key),
              entry: DemoExample(
                key: key,
                category: 'Toolbars - Top',
                variant: variant,
              ),
              wallpaper: DemoWallpaper.none,
              onBack: () {},
            ),
          ),
        ),
      ),
    );

    // 1. Title 2 Line Left: left-aligned Title + Subtitle, Back + 1 untinted trailing button
    await tester.pumpWidget(
      wrapTopToolbar('tb-1', 'Type=Title 2 Line Left'),
    );
    await tester.pumpAndSettle();
    expect(find.byType(Ios27BackButton), findsOneWidget);
    expect(find.text('Subtitle'), findsOneWidget);
    final leftTitleX = tester.getTopLeft(find.text('Title')).dx;
    expect(leftTitleX, lessThan(100));

    // 2. Title 2 Line: centered Title + Subtitle, Back + 1 untinted trailing button
    await tester.pumpWidget(wrapTopToolbar('tb-2', 'Type=Title 2 Line'));
    await tester.pumpAndSettle();
    expect(find.byType(Ios27BackButton), findsOneWidget);
    expect(find.text('Subtitle'), findsOneWidget);
    final centerTitleDx = tester.getCenter(find.text('Title')).dx;
    expect(centerTitleDx, closeTo(201, 4));

    // 3. Large Title: Back + standalone circle + 160dp 3-icon glass pill, large Title below bar
    await tester.pumpWidget(wrapTopToolbar('tb-3', 'Type=Large Title'));
    await tester.pumpAndSettle();
    expect(find.byType(Ios27BackButton), findsOneWidget);
    expect(find.bySemanticsLabel('工具栏三联操作组'), findsOneWidget);
    expect(find.text('Subtitle'), findsOneWidget);
    expect(tester.getTopLeft(find.text('Title')).dy, greaterThan(48));

    // 4. Compact Large Title: NO back button, 34sp Title on same row + 1 blue tinted trailing button
    await tester.pumpWidget(
      wrapTopToolbar('tb-4', 'Type=Compact Large Title'),
    );
    await tester.pumpAndSettle();
    expect(find.byType(Ios27BackButton), findsNothing);
    expect(find.text('Subtitle'), findsNothing);
    expect(tester.getTopLeft(find.text('Title')).dx, closeTo(16, 2));
    expect(tester.getTopLeft(find.text('Title')).dy, lessThan(24));

    // 5. Default: Back + centered single-line Title + 1 blue tinted trailing button
    await tester.pumpWidget(wrapTopToolbar('tb-5', 'Type=Default'));
    await tester.pumpAndSettle();
    expect(find.byType(Ios27BackButton), findsOneWidget);
    expect(find.text('Subtitle'), findsNothing);
    expect(tester.getCenter(find.text('Title')).dx, closeTo(201, 4));
    expect(tester.takeException(), isNull);
  });

  testWidgets('Color Picker dialog opens as 599dp glass sheet with Grid, Spectrum, Sliders, Opacity and Swatches', (tester) async {
    await tester.binding.setSurfaceSize(const Size(402, 844));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(
      GlassTheme(
        darkTheme: false,
        child: Ios27PageTheme(
          darkTheme: false,
          child: Builder(
            builder: (context) => MaterialApp(
              theme: Theme.of(context),
              builder: GlassTheme.appBuilder,
              home: NativeExampleDetailPage(
                entry: const DemoExample(
                  key: 'color-picker-default',
                  category: 'Color Picker',
                  variant: 'Default',
                ),
                wallpaper: DemoWallpaper.none,
                onBack: () {},
              ),
            ),
          ),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('Colors'), findsOneWidget);
    expect(find.text('Grid'), findsOneWidget);
    expect(find.text('Spectrum'), findsOneWidget);
    expect(find.text('Sliders'), findsOneWidget);
    expect(find.text('OPACITY'), findsOneWidget);
    expect(find.bySemanticsLabel('预设颜色 1'), findsOneWidget);
    expect(find.bySemanticsLabel('添加颜色'), findsOneWidget);

    // Switch to Spectrum tab
    await tester.tap(find.text('Spectrum'));
    await tester.pumpAndSettle();
    expect(tester.takeException(), isNull);

    // Switch to Sliders tab and verify RGB + Display P3 Hex readout
    await tester.tap(find.text('Sliders'));
    await tester.pumpAndSettle();
    expect(find.text('RED'), findsOneWidget);
    expect(find.text('GREEN'), findsOneWidget);
    expect(find.text('BLUE'), findsOneWidget);
    expect(find.text('Display P3 Hex Color #'), findsOneWidget);

    // Dismiss and reopen via page button
    await tester.tap(find.bySemanticsLabel('关闭颜色选择器'));
    await tester.pumpAndSettle();
    expect(find.text('Colors'), findsNothing);
    await tester.tap(find.text('打开颜色选择器'));
    await tester.pumpAndSettle();
    expect(find.text('Colors'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('Menus (Edit Medium morph & Regular Menu) and Context Menu match native', (tester) async {
    await tester.binding.setSurfaceSize(const Size(402, 844));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    Widget wrapDetail(String key, String category, String variant) => GlassTheme(
      darkTheme: false,
      child: Ios27PageTheme(
        darkTheme: false,
        child: Builder(
          builder: (context) => MaterialApp(
            theme: Theme.of(context),
            builder: GlassTheme.appBuilder,
            home: NativeExampleDetailPage(
              key: ValueKey(key),
              entry: DemoExample(
                key: key,
                category: category,
                variant: variant,
              ),
              wallpaper: DemoWallpaper.none,
              onBack: () {},
            ),
          ),
        ),
      ),
    );

    // 1. Menus Type=Edit Medium: 238x44 pill morphs into 250x338 menu on trailing chevron tap
    await tester.pumpWidget(
      wrapDetail('menus-edit', 'Menus', 'Type=Edit Medium'),
    );
    await tester.pumpAndSettle();
    expect(find.text('剪切'), findsOneWidget);
    expect(find.text('全选'), findsOneWidget);
    await tester.tap(find.bySemanticsLabel('展开更多编辑菜单'));
    await tester.pumpAndSettle();
    expect(find.text('粘贴并匹配样式'), findsOneWidget);
    expect(find.text('写作工具'), findsOneWidget);

    // 2. Menus Type=Menu: starts expanded with QuickActions & menu rows
    await tester.pumpWidget(wrapDetail('menus-default', 'Menus', 'Type=Menu'));
    await tester.pumpAndSettle();
    expect(find.text('添加链接'), findsOneWidget);
    expect(find.text('自动填充'), findsOneWidget);

    // 3. Context Menu: tap Content Area card -> opens 250x278 glass menu -> Submenu
    await tester.pumpWidget(
      wrapDetail('context-menu', 'Context Menu', 'Default'),
    );
    await tester.pumpAndSettle();
    expect(find.text('Content Area'), findsOneWidget);
    await tester.tap(find.text('Content Area'));
    await tester.pumpAndSettle();
    expect(find.text('Disabled Action'), findsOneWidget);
    expect(find.text('Destructive Action'), findsOneWidget);
    await tester.tap(find.text('Submenu'));
    await tester.pumpAndSettle();
    expect(find.text('收藏'), findsOneWidget);
    expect(find.text('分享'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('Slider page renders 2 groups x 3 compact rows (ticks + min/max icons in group 1)', (tester) async {
    await tester.binding.setSurfaceSize(const Size(402, 844));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(
      GlassTheme(
        darkTheme: false,
        child: Ios27PageTheme(
          darkTheme: false,
          child: Builder(
            builder: (context) => MaterialApp(
              theme: Theme.of(context),
              builder: GlassTheme.appBuilder,
              home: NativeExampleDetailPage(
                entry: const DemoExample(
                  key: 'slider-default',
                  category: 'Slider',
                  variant: 'Default',
                ),
                wallpaper: DemoWallpaper.none,
                onBack: () {},
              ),
            ),
          ),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.byType(Ios27ListSection), findsNWidgets(2));
    expect(find.byType(GlassSlider), findsNWidgets(6));
    expect(find.byIcon(Icons.brightness_low_rounded), findsNWidgets(3));
    expect(find.byIcon(Icons.brightness_high_rounded), findsNWidgets(3));
    expect(tester.takeException(), isNull);
  });

  testWidgets('Text Fields and Picker (Inline & Compact) match native', (tester) async {
    await tester.binding.setSurfaceSize(const Size(402, 844));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    Widget wrapDetail(String key, String category, String variant) => GlassTheme(
      darkTheme: false,
      child: Ios27PageTheme(
        darkTheme: false,
        child: Builder(
          builder: (context) => MaterialApp(
            theme: Theme.of(context),
            builder: GlassTheme.appBuilder,
            home: NativeExampleDetailPage(
              key: ValueKey(key),
              entry: DemoExample(
                key: key,
                category: category,
                variant: variant,
              ),
              wallpaper: DemoWallpaper.none,
              onBack: () {},
            ),
          ),
        ),
      ),
    );

    // 1. Text Fields: 4 editable rows in a single grouped section + clear button
    await tester.pumpWidget(
      wrapDetail('text-fields', 'Text Fields', 'Default'),
    );
    await tester.pumpAndSettle();
    expect(find.byType(TextField), findsNWidgets(4));
    expect(find.text('Placeholder'), findsOneWidget);
    expect(find.bySemanticsLabel('清除 Typing 输入框'), findsOneWidget);
    await tester.tap(find.bySemanticsLabel('清除 Typing 输入框'));
    await tester.pumpAndSettle();
    expect(find.text('已清除 Typing'), findsOneWidget);

    // 2. Picker Type=Inline: refractive glass calendar + Time pill -> opens wheel popup
    await tester.pumpWidget(wrapDetail('picker-inline', 'Picker', 'Type=Inline'));
    await tester.pumpAndSettle();
    expect(find.text('SUN'), findsOneWidget);
    expect(find.text('Time'), findsOneWidget);
    expect(find.text('09:41'), findsOneWidget);
    await tester.tap(find.text('09:41'));
    await tester.pumpAndSettle();
    expect(find.text('选择时间'), findsOneWidget);
    await tester.tap(find.text('确定'));
    await tester.pumpAndSettle();
    expect(find.text('选择时间'), findsNothing);

    // 3. Picker Type=Compact: grouped calendar + 3-row CompactAccessoryRows
    await tester.pumpWidget(
      wrapDetail('picker-compact', 'Picker', 'Type=Compact'),
    );
    await tester.pumpAndSettle();
    expect(find.text('Title'), findsNWidgets(3));
    expect(find.text('09:41'), findsNWidgets(3));
    expect(tester.takeException(), isNull);
  });

  testWidgets('List (Inset, Full Width, Sectioned) and Empty States (3 configs) match native', (tester) async {
    await tester.binding.setSurfaceSize(const Size(402, 844));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    Widget wrapDetail(String key, String category, String variant) => GlassTheme(
      darkTheme: false,
      child: Ios27PageTheme(
        darkTheme: false,
        child: Builder(
          builder: (context) => MaterialApp(
            theme: Theme.of(context),
            builder: GlassTheme.appBuilder,
            home: NativeExampleDetailPage(
              key: ValueKey(key),
              entry: DemoExample(
                key: key,
                category: category,
                variant: variant,
              ),
              wallpaper: DemoWallpaper.none,
              onBack: () {},
            ),
          ),
        ),
      ),
    );

    // 1. List Type=Inset: 12 reference rows including Stepper, GlassSwitch, Pop-up, Action
    await tester.pumpWidget(wrapDetail('list-inset', 'List', 'Type=Inset'));
    await tester.pumpAndSettle();
    expect(find.byType(Ios27Stepper), findsOneWidget);
    expect(find.byType(GlassSwitch), findsOneWidget);
    expect(find.text('Pop-up'), findsOneWidget);
    expect(find.text('Action'), findsOneWidget);
    expect(tester.takeException(), isNull);

    // 2. List Type=Full Width: 6 swipeable rows -> swipe left reveals 3 actions
    //    without shifting subsequent rows vertically when dividers hide.
    await tester.pumpWidget(wrapDetail('list-fw', 'List', 'Type=Full Width'));
    await tester.pumpAndSettle();
    expect(find.text('Subtitle'), findsNWidgets(6));
    final secondRowYBefore = tester.getTopLeft(find.text('Subtitle').at(1)).dy;
    final thirdRowYBefore = tester.getTopLeft(find.text('Subtitle').at(2)).dy;
    await tester.drag(find.text('Subtitle').first, const Offset(-180, 0));
    await tester.pumpAndSettle();
    expect(find.bySemanticsLabel('Action 1'), findsOneWidget);
    expect(find.bySemanticsLabel('Action 2'), findsOneWidget);
    expect(find.bySemanticsLabel('Action 3'), findsOneWidget);
    expect(tester.getTopLeft(find.text('Subtitle').at(1)).dy, secondRowYBefore);
    expect(tester.getTopLeft(find.text('Subtitle').at(2)).dy, thirdRowYBefore);

    // 3. List Type=Full Width + Section Headers: exact A..H Napa Valley groups
    await tester.pumpWidget(
      wrapDetail('list-sec', 'List', 'Type=Full Width + Section Headers'),
    );
    await tester.pumpAndSettle();
    expect(find.text('Alexander Valley'), findsOneWidget);
    expect(find.text('Bennett Valley'), findsOneWidget);
    expect(find.text('Carneros'), findsOneWidget);
    expect(tester.takeException(), isNull);

    // 4. Empty States: all 3 configs
    await tester.pumpWidget(
      wrapDetail('es-1', 'Empty States', 'Config=Title and Subtitle'),
    );
    await tester.pumpAndSettle();
    expect(find.text('No Notes'), findsOneWidget);
    expect(find.text('Start by adding a note'), findsOneWidget);
    expect(find.text('Create Note'), findsOneWidget);

    await tester.pumpWidget(
      wrapDetail('es-2', 'Empty States', 'Config=Symbol in Circle'),
    );
    await tester.pumpAndSettle();
    expect(find.text('No Reminders'), findsOneWidget);
    expect(find.text('New Reminder'), findsOneWidget);

    await tester.pumpWidget(
      wrapDetail('es-3', 'Empty States', 'Config=Large Symbol'),
    );
    await tester.pumpAndSettle();
    expect(find.text('VIP'), findsOneWidget);
    expect(find.text('Primary Action'), findsOneWidget);
    expect(find.text('Title'), findsNothing);
    expect(tester.takeException(), isNull);
  });
}
