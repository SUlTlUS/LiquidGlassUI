import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

/// Mirrors `MeloXTabBarExamplePage.kt`, `TabBarParameterPanel.kt`, and
/// `MeloXTabBarScrollState.kt` 1-to-1:
/// - Default 4 tabs (`首页`, `发现`, `资料库`, `设置`), full width (`compact=false`),
///   mini player ON (`media=true`), search button ON, `scrollMinimize=true`,
///   `expandOnSelect=true`, `height=57dp`, `horizontalMargin=12dp`,
///   `bottomMargin=8dp`, `searchSpacing=7dp`.
/// - 18dp directional scroll accumulator collapses on scroll down and expands
///   on scroll up.
/// - Compact mode (`compact=true`) constrains BOTH the tab bar + search row AND
///   the mini player to `64*tabs + 20 + horizontalMargin*2 + searchWidth`
///   centered horizontally, matching native `MeloXTabBar.kt`.
class TabBarExamplePage extends StatefulWidget {
  const TabBarExamplePage({super.key, required this.onBack});

  final VoidCallback onBack;

  @override
  State<TabBarExamplePage> createState() => _TabBarExamplePageState();
}

class _TabBarExamplePageState extends State<TabBarExamplePage> {
  final _scroll = ScrollController();
  double _blurAlpha = 0.0;
  double _scrollAccumulator = 0.0;

  // Defaults matching native `TabBarDemoOptions` in `TabBarParameterPanel.kt`
  int _selected = 0;
  bool _compact = false;
  bool _collapsed = false;
  bool _scrollMinimize = true;
  bool _expandOnSelect = true;
  bool _frosted = false;
  bool _media = true;
  bool _showVolumeSlider = true;
  bool _showSearch = true;
  bool _searchEnabled = true;
  bool _searchSelected = false;
  bool _avoidNavigationBar = true;
  bool _showIcons = true;
  bool _showLabels = true;
  bool _showMoreFeatures = false;
  bool _customLayout = false;
  int _themeChoice = 0; // 0=跟随页面, 1=浅色, 2=深色
  int _accentChoice = 0; // 0=默认, 1=红色, 2=绿色, 3=橙色
  int _surfacePresetChoice = 0; // 0=跟随全局, 1=通透高光(regular), 2=柔雾胶囊(pill)
  int _tabCount = 4;
  double _barHeight = 57.0;
  double _horizontalMargin = 12.0;
  double _bottomMargin = 8.0;
  double _searchSpacing = 7.0;

  late final List<TextEditingController> _labelControllers = [
    for (final label in _defaultLabels) TextEditingController(text: label),
  ];

  // Playback state matching native `MeloXTabBarExamplePage.kt`
  bool _playing = false;
  int _trackIndex = 0;
  double _trackProgress = 0.28;
  double _volume = 0.5;
  String _status = '';

  static const _defaultLabels = ['首页', '发现', '资料库', '设置'];
  static const _defaultGlyphs = [
    GlassGlyphs.dashboard,
    GlassGlyphs.sparkle,
    GlassGlyphs.layers,
    GlassGlyphs.settings,
  ];

  static const _queue = [
    GlassTrack(
      id: 'demo-0',
      title: '空耳',
      artist: 'ナナツカゼ',
      artworkColors: [Color(0xFF173B61), Color(0xFF601A52)],
      durationSeconds: 242,
    ),
    GlassTrack(
      id: 'demo-1',
      title: '下一首示例',
      artist: 'MeloX',
      artworkColors: [Color(0xFF0E5E6F), Color(0xFF3A87FD)],
      durationSeconds: 198,
    ),
  ];

  @override
  void initState() {
    super.initState();
    _scroll.addListener(_onScroll);
  }

  void _onScroll() {
    final nextAlpha = (_scroll.offset / 30.0).clamp(0.0, 1.0);
    if ((nextAlpha - _blurAlpha).abs() > 0.02) {
      setState(() => _blurAlpha = nextAlpha);
    }
    if (_scrollMinimize && _scroll.offset <= 2 && _collapsed) {
      _scrollAccumulator = 0.0;
      setState(() => _collapsed = false);
    }
  }

  bool _handleScrollNotification(ScrollNotification notification) {
    if (!_scrollMinimize) {
      _scrollAccumulator = 0.0;
      return false;
    }
    if (notification is ScrollUpdateNotification &&
        notification.dragDetails != null) {
      final dy = notification.scrollDelta ?? 0.0;
      if (dy > 0) {
        if (_scrollAccumulator < 0) _scrollAccumulator = 0.0;
        _scrollAccumulator += dy;
        if (_scrollAccumulator >= 18.0) {
          _scrollAccumulator = 0.0;
          if (!_collapsed) setState(() => _collapsed = true);
        }
      } else if (dy < 0) {
        if (_scrollAccumulator > 0) _scrollAccumulator = 0.0;
        _scrollAccumulator += dy;
        if (_scrollAccumulator <= -18.0) {
          _scrollAccumulator = 0.0;
          if (_collapsed) setState(() => _collapsed = false);
        }
      }
    }
    return false;
  }

  @override
  void dispose() {
    _scroll
      ..removeListener(_onScroll)
      ..dispose();
    for (final c in _labelControllers) {
      c.dispose();
    }
    super.dispose();
  }

  void _reset() {
    for (var i = 0; i < _defaultLabels.length; i++) {
      _labelControllers[i].text = _defaultLabels[i];
    }
    _scrollAccumulator = 0.0;
    setState(() {
      _selected = 0;
      _compact = false;
      _collapsed = false;
      _scrollMinimize = true;
      _expandOnSelect = true;
      _frosted = false;
      _media = true;
      _showVolumeSlider = true;
      _showSearch = true;
      _searchEnabled = true;
      _searchSelected = false;
      _avoidNavigationBar = true;
      _showIcons = true;
      _showLabels = true;
      _showMoreFeatures = false;
      _customLayout = false;
      _themeChoice = 0;
      _accentChoice = 0;
      _surfacePresetChoice = 0;
      _tabCount = 4;
      _barHeight = 57.0;
      _horizontalMargin = 12.0;
      _bottomMargin = 8.0;
      _searchSpacing = 7.0;
      _status = '已恢复默认参数';
    });
  }

  Color _resolveAccent(bool barDark) => switch (_accentChoice) {
    1 => barDark ? Ios27Tokens.redDark : Ios27Tokens.redLight,
    2 => barDark ? Ios27Tokens.greenDark : Ios27Tokens.greenLight,
    3 => barDark ? Ios27Tokens.orangeDark : Ios27Tokens.orangeLight,
    _ => barDark ? Ios27Tokens.blueDark : Ios27Tokens.blueLight,
  };

  GlassTabBarLayout _buildLayout() => GlassTabBarLayout(
    compact: _compact,
    showSearchButton: _showSearch,
    avoidNavigationBar: _avoidNavigationBar,
    height: _customLayout ? _barHeight : 57.0,
    horizontalMargin: _customLayout
        ? _horizontalMargin
        : (_avoidNavigationBar ? 12.0 : 0.0),
    bottomMargin: _customLayout
        ? _bottomMargin
        : (_avoidNavigationBar ? 8.0 : 0.0),
    searchSpacing: _customLayout ? _searchSpacing : 7.0,
  );

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final topInset = MediaQuery.paddingOf(context).top;
    final bool? barDarkOverride = switch (_themeChoice) {
      1 => false,
      2 => true,
      _ => null,
    };
    final barDark = barDarkOverride ?? colors.dark;
    final accent = _resolveAccent(barDark);
    final safeSelected = _selected.clamp(0, _tabCount - 1);

    final playback = GlassPlaybackState(
      queue: _queue,
      currentIndex: _trackIndex,
      isPlaying: _playing,
      progress: _trackProgress,
      volume: _volume,
      onTogglePlayPause: () => setState(() {
        _playing = !_playing;
        _status = _playing ? '播放状态：播放' : '播放状态：暂停';
      }),
      onNext: () => setState(() {
        _trackIndex = (_trackIndex + 1) % _queue.length;
        _trackProgress = 0.0;
        _status = '切歌：${_queue[_trackIndex].title}';
      }),
      onPrevious: () => setState(() {
        _trackIndex = (_trackIndex - 1 + _queue.length) % _queue.length;
        _trackProgress = 0.0;
        _status = '切歌：${_queue[_trackIndex].title}';
      }),
      onSeek: (v) => setState(() => _trackProgress = v),
      onVolumeChange: (v) => setState(() => _volume = v),
    );

    final items = [
      for (var i = 0; i < _tabCount; i++)
        GlassTab(
          _labelControllers[i].text,
          glyph: _showIcons ? _defaultGlyphs[i] : null,
        ),
    ];

    final currentTabName =
        _searchSelected ? '搜索' : _labelControllers[safeSelected].text;
    final extraCount = 7 + (_showSearch ? 1 : 0);

    return GlassPlayerScaffold(
      state: playback,
      showVolumeSlider: _showVolumeSlider,
      onShowActions: () =>
          setState(() => _status = '当前曲目：${playback.currentTrack.title}'),
      builder: (context, miniPlayer) => GlassTabBarScaffold(
        backgroundColor: colors.page,
        items: items,
        selectedIndex: safeSelected,
        onSelectedIndexChange: (index) => setState(() {
          _selected = index;
          _searchSelected = false;
          if (_expandOnSelect && _collapsed) {
            _collapsed = false;
            _scrollAccumulator = 0.0;
          }
        }),
        darkTheme: barDarkOverride,
        accentColor: accent,
        surfacePreset: switch (_surfacePresetChoice) {
          1 => GlassSurfacePreset.regular,
          2 => GlassSurfacePreset.pill,
          _ => null,
        },
        collapsed: _collapsed,
        frosted: _frosted,
        searchSelected: _searchSelected,
        searchEnabled: _searchEnabled,
        showLabels: _showLabels,
        onSearchClick: () => setState(() {
          _searchSelected = true;
          if (_expandOnSelect && _collapsed) {
            _collapsed = false;
            _scrollAccumulator = 0.0;
          }
        }),
        layout: _buildLayout(),
        player: _media ? miniPlayer : null,
        overlay: Positioned(
          top: 0,
          left: 0,
          right: 0,
          child: GlassTopChrome(
            blurAlpha: _blurAlpha,
            height: topInset + 56,
            surfaceColor: colors.page,
            child: Padding(
              padding: EdgeInsets.fromLTRB(16, topInset + 4, 16, 4),
              child: Align(
                alignment: Alignment.centerLeft,
                child: Ios27BackButton(onPressed: widget.onBack),
              ),
            ),
          ),
        ),
        body: NotificationListener<ScrollNotification>(
          onNotification: _handleScrollNotification,
          child: SingleChildScrollView(
            controller: _scroll,
            padding: EdgeInsets.only(
              top: topInset + 60,
              bottom: _media ? 200 : 140,
            ),
            child: Ios27PageContent(
              children: [
                Ios27PageHeader(
                  title: '标签栏',
                  subtitle:
                      'iOS 27 (Flutter) · 当前：$currentTabName · 拖动水珠切换标签${_status.isEmpty ? '' : '\n$_status'}',
                ),
                Ios27ListSection(
                  title: '功能',
                  footer: '修改只影响本页预览。开关使用液态玻璃组件。',
                  child: Ios27ListRows<Widget>(
                    items: [
                      Ios27SwitchRow(
                        title: '紧凑模式',
                        checked: _compact,
                        onChanged: (v) => setState(() => _compact = v),
                      ),
                      Ios27SwitchRow(
                        title: '收缩标签栏',
                        checked: _collapsed,
                        onChanged: (v) {
                          _scrollAccumulator = 0.0;
                          setState(() => _collapsed = v);
                        },
                      ),
                      Ios27SwitchRow(
                        title: '毛玻璃模式',
                        checked: _frosted,
                        onChanged: (v) => setState(() => _frosted = v),
                      ),
                      Ios27SwitchRow(
                        title: '显示播放器',
                        checked: _media,
                        onChanged: (v) => setState(() => _media = v),
                      ),
                      Ios27SwitchRow(
                        title: '显示播放器音量滑块',
                        checked: _showVolumeSlider,
                        onChanged: (v) =>
                            setState(() => _showVolumeSlider = v),
                      ),
                      Ios27ListRow(
                        title: '更多功能',
                        detail: _showMoreFeatures ? '收起' : '$extraCount 项',
                        disclosure: false,
                        onTap: () => setState(
                          () => _showMoreFeatures = !_showMoreFeatures,
                        ),
                      ),
                      if (_showMoreFeatures) ...[
                        Ios27SwitchRow(
                          title: '滚动时自动收缩',
                          checked: _scrollMinimize,
                          onChanged: (v) =>
                              setState(() => _scrollMinimize = v),
                        ),
                        Ios27SwitchRow(
                          title: '选择后自动展开',
                          checked: _expandOnSelect,
                          onChanged: (v) =>
                              setState(() => _expandOnSelect = v),
                        ),
                        Ios27SwitchRow(
                          title: '显示搜索按钮',
                          checked: _showSearch,
                          onChanged: (v) => setState(() {
                            _showSearch = v;
                            if (!v && _searchSelected) _searchSelected = false;
                          }),
                        ),
                        Ios27SwitchRow(
                          title: '允许点击搜索',
                          checked: _searchEnabled,
                          onChanged: (v) => setState(() => _searchEnabled = v),
                        ),
                        Ios27SwitchRow(
                          title: '避让系统导航区',
                          checked: _avoidNavigationBar,
                          onChanged: (v) =>
                              setState(() => _avoidNavigationBar = v),
                        ),
                        Ios27SwitchRow(
                          title: '显示图标',
                          checked: _showIcons,
                          onChanged: (v) => setState(() => _showIcons = v),
                        ),
                        Ios27SwitchRow(
                          title: '显示标签文字',
                          checked: _showLabels,
                          onChanged: (v) => setState(() => _showLabels = v),
                        ),
                        if (_showSearch)
                          Ios27SwitchRow(
                            title: '选中搜索',
                            checked: _searchSelected,
                            onChanged: (v) =>
                                setState(() => _searchSelected = v),
                          ),
                      ],
                    ],
                    itemBuilder: (_, w, _) => w,
                  ),
                ),
                Ios27ListSection(
                  title: '样式',
                  footer: '点击选项切换。标签栏主题默认跟随页面。',
                  child: Ios27ListRows<Widget>(
                    items: [
                      Ios27ListRow(
                        title: '玻璃材质预设',
                        detail: const [
                          '跟随全局',
                          '通透高光 (regular)',
                          '柔雾胶囊 (pill)',
                        ][_surfacePresetChoice],
                        onTap: () => setState(
                          () => _surfacePresetChoice =
                              (_surfacePresetChoice + 1) % 3,
                        ),
                      ),
                      Ios27ListRow(
                        title: '标签栏主题',
                        detail: ['跟随页面', '浅色', '深色'][_themeChoice],
                        onTap: () => setState(
                          () => _themeChoice = (_themeChoice + 1) % 3,
                        ),
                      ),
                      Ios27ListRow(
                        title: '选中颜色',
                        detail: ['默认', '红色', '绿色', '橙色'][_accentChoice],
                        onTap: () => setState(
                          () => _accentChoice = (_accentChoice + 1) % 4,
                        ),
                      ),
                    ],
                    itemBuilder: (_, w, _) => w,
                  ),
                ),
                Ios27ListSection(
                  title: '布局',
                  footer: '关闭自定义尺寸后恢复默认布局。',
                  child: Ios27ListRows<Widget>(
                    items: [
                      Ios27SwitchRow(
                        title: '自定义尺寸',
                        checked: _customLayout,
                        onChanged: (v) => setState(() => _customLayout = v),
                      ),
                      if (_customLayout) ...[
                        Ios27SliderRow(
                          title: '展开高度',
                          valueLabel: '${_barHeight.round()} dp',
                          value: _barHeight,
                          min: 48,
                          max: 80,
                          onChanged: (v) => setState(() => _barHeight = v),
                        ),
                        Ios27SliderRow(
                          title: '水平外边距',
                          valueLabel: '${_horizontalMargin.round()} dp',
                          value: _horizontalMargin,
                          min: 0,
                          max: 32,
                          onChanged: (v) =>
                              setState(() => _horizontalMargin = v),
                        ),
                        Ios27SliderRow(
                          title: '底部外边距',
                          valueLabel: '${_bottomMargin.round()} dp',
                          value: _bottomMargin,
                          min: 0,
                          max: 32,
                          onChanged: (v) => setState(() => _bottomMargin = v),
                        ),
                        Ios27SliderRow(
                          title: '搜索按钮间距',
                          valueLabel: '${_searchSpacing.round()} dp',
                          value: _searchSpacing,
                          min: 0,
                          max: 32,
                          onChanged: (v) => setState(() => _searchSpacing = v),
                        ),
                      ],
                    ],
                    itemBuilder: (_, w, _) => w,
                  ),
                ),
                Ios27ListSection(
                  title: '标签内容',
                  child: Ios27ListRows<Widget>(
                    items: [
                      Ios27ListRow(
                        title: '标签数量',
                        detail: '$_tabCount',
                        disclosure: false,
                        trailing: Ios27Stepper(
                          value: _tabCount,
                          min: 2,
                          max: 4,
                          onChanged: (v) => setState(() {
                            _tabCount = v;
                            if (_selected >= v) _selected = 0;
                          }),
                        ),
                      ),
                      for (var i = 0; i < _tabCount; i++)
                        Padding(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 16,
                            vertical: 6,
                          ),
                          child: Row(
                            children: [
                              SizedBox(
                                width: 64,
                                child: Text(
                                  '标签 ${i + 1}',
                                  style: Ios27Tokens.body.copyWith(
                                    color: colors.label,
                                  ),
                                ),
                              ),
                              Expanded(
                                child: TextField(
                                  controller: _labelControllers[i],
                                  onChanged: (_) => setState(() {}),
                                  style: Ios27Tokens.body.copyWith(
                                    color: colors.label,
                                  ),
                                  decoration: InputDecoration(
                                    isDense: true,
                                    border: InputBorder.none,
                                    hintText: '输入标签名称',
                                    hintStyle: Ios27Tokens.body.copyWith(
                                      color: colors.secondaryLabel,
                                    ),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                    ],
                    itemBuilder: (_, w, _) => w,
                  ),
                ),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    GlassButton(
                      onPressed: _reset,
                      child: Text(
                        '恢复默认参数',
                        style: Ios27Tokens.body.copyWith(color: colors.label),
                      ),
                    ),
                    const SizedBox(height: 12),
                    Text(
                      '向下滚动查看标签栏在不同背景上的效果。',
                      style: Ios27Tokens.footnote.copyWith(
                        color: colors.secondaryLabel,
                      ),
                    ),
                  ],
                ),
                // Exact 20 alternating gradient backdrop cards matching MeloXTabBarExamplePage.kt
                for (var index = 1; index <= 20; index++)
                  Container(
                    height: 110,
                    decoration: BoxDecoration(
                      gradient: LinearGradient(
                        colors: index.isEven
                            ? const [Color(0xFF173B61), Color(0xFF601A52)]
                            : const [Color(0xFFFFBC72), Color(0xFF83D4FB)],
                      ),
                    ),
                    padding: const EdgeInsets.all(16),
                    alignment: Alignment.topLeft,
                    child: Text(
                      '$currentTabName · 内容 $index',
                      style: Ios27Tokens.body.copyWith(
                        color: index.isEven ? Colors.white : Colors.black,
                      ),
                    ),
                  ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
