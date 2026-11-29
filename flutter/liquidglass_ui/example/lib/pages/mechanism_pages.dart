import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

import '../catalog.dart';

/// Mirrors `Ios27NativeExamples.kt`: 多级菜单, Popup, 主题与图标.
class Ios27MechanismPage extends StatefulWidget {
  const Ios27MechanismPage({
    super.key,
    required this.exampleKey,
    required this.onBack,
    required this.colorStyle,
    required this.onColorStyleChanged,
  });

  final String exampleKey;
  final VoidCallback onBack;
  final GlassColorStyle colorStyle;
  final ValueChanged<GlassColorStyle> onColorStyleChanged;

  @override
  State<Ios27MechanismPage> createState() => _Ios27MechanismPageState();
}

class _Ios27MechanismPageState extends State<Ios27MechanismPage> {
  String _result = '尚未操作';
  int _count = 0;
  int _selected = 0;
  bool _longMenu = false;
  bool _modal = true;
  String _saved = '';
  String _selectedGlyph = '';

  String get _title => switch (widget.exampleKey) {
    'ios27-menu' => '多级菜单',
    'ios27-popup' => 'Popup',
    _ => '主题与图标',
  };

  String get _hint => switch (widget.exampleKey) {
    'ios27-menu' => '从按钮展开菜单，选择子菜单或长列表中的项目。',
    'ios27-popup' => '从来源按钮展开内容，填写后保存，结果返回本页。',
    _ => '配色跟随应用；切换色彩风格，点击图标查看填充动画。',
  };

  String get _tryIt => switch (widget.exampleKey) {
    'ios27-menu' => '进入排序子菜单，再进入高级排序；切换到长列表并选择靠后的项目；点击外部或按返回键关闭。',
    'ios27-popup' => '保存与取消应有不同结果；切换非模态后可操作页面计数。',
    _ => '浅深色沿用应用设置；图标选中后同时显示文字状态。',
  };

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final colorScheme = Theme.of(context).colorScheme;

    return DemoSubpageScaffold(
      onBack: widget.onBack,
      bodyBuilder: (context, scroll, topInset) => SingleChildScrollView(
        controller: scroll,
        padding: EdgeInsets.only(top: topInset + 56, bottom: 28),
        child: Ios27PageContent(
          children: [
            Ios27PageHeader(title: _title, subtitle: 'iOS 27 · $_hint'),
            DemoRefractionPreviewCard(
              child: switch (widget.exampleKey) {
                'ios27-menu' => _buildMenuControls(colorScheme),
                'ios27-popup' => _buildPopupControls(colors, colorScheme),
                _ => _buildThemeControls(colorScheme),
              },
            ),
            Ios27ListSection(
              title: '操作结果',
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Text(
                  _result,
                  style: Ios27Tokens.body.copyWith(color: colors.label),
                ),
              ),
            ),
            Ios27ListSection(
              title: '试一试',
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Text(
                  _tryIt,
                  style: Ios27Tokens.body.copyWith(color: colors.label),
                ),
              ),
            ),
            if (widget.exampleKey == 'ios27-theme') _buildGlyphGrid(colors),
          ],
        ),
      ),
    );
  }

  Widget _buildMenuControls(ColorScheme colorScheme) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        GlassButton(
          onPressed: () => setState(() => _longMenu = !_longMenu),
          child: Text(_longMenu ? '切换为多级菜单' : '切换为长列表'),
        ),
        const SizedBox(height: 16),
        GlassMorphMenu(
          maxVisibleItems: _longMenu ? 7 : null,
          actions: _longMenu
              ? List.generate(
                  40,
                  (index) => GlassMenuAction(
                    '示例 ${index + 1}',
                    selected: _selected == index,
                    onPressed: () => setState(() {
                      _selected = index;
                      _result = '已选择示例 ${index + 1}';
                    }),
                  ),
                )
              : [
                  GlassMenuAction(
                    '收藏示例',
                    glyph: GlassGlyphs.add,
                    onPressed: () => setState(() => _result = '已收藏示例'),
                  ),
                  GlassMenuAction(
                    '排序',
                    glyph: GlassGlyphs.swap,
                    subActions: [
                      GlassMenuAction(
                        '按名称',
                        selected: _selected == 0,
                        onPressed: () => setState(() {
                          _selected = 0;
                          _result = '排序：按名称';
                        }),
                      ),
                      GlassMenuAction(
                        '按最近使用',
                        selected: _selected == 1,
                        onPressed: () => setState(() {
                          _selected = 1;
                          _result = '排序：按最近使用';
                        }),
                      ),
                      GlassMenuAction(
                        '高级排序',
                        subActions: [
                          GlassMenuAction(
                            '升序',
                            selected: _selected == 2,
                            onPressed: () => setState(() {
                              _selected = 2;
                              _result = '高级排序：升序';
                            }),
                          ),
                          GlassMenuAction(
                            '降序',
                            selected: _selected == 3,
                            onPressed: () => setState(() {
                              _selected = 3;
                              _result = '高级排序：降序';
                            }),
                          ),
                        ],
                      ),
                    ],
                  ),
                  const GlassMenuAction(
                    '暂不可用',
                    subtitle: '没有动作时保持禁用',
                  ),
                ],
          builder: (context, open) => GlassButton(
            onPressed: open,
            child: const Text('打开菜单'),
          ),
        ),
      ],
    );
  }

  Widget _buildPopupControls(Ios27PageColors colors, ColorScheme colorScheme) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        GlassButton(
          onPressed: () => setState(() => _modal = !_modal),
          child: Text(_modal ? '模式：模态' : '模式：非模态'),
        ),
        const SizedBox(height: 16),
        GlassButtonGroup(
          child: Row(
            children: [
              Expanded(
                child: GlassPopupBox<String>(
                  properties: GlassPopupProperties(modal: _modal),
                  onResult: (value) => setState(() {
                    if (value != null) {
                      _saved = value;
                      _result = '备注已保存：$value';
                    } else {
                      _result = '已取消，备注未更改';
                    }
                  }),
                  targetBuilder: (context, open) => GlassButton(
                    onPressed: open,
                    child: const Text('编辑备注'),
                  ),
                  popupBuilder: (context, dismiss) {
                    var draft = _saved;
                    return SizedBox(
                      width: 268,
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            Text(
                              '示例备注',
                              style: Ios27Tokens.headline.copyWith(
                                color: colors.label,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Text(
                              '备注内容',
                              style: Ios27Tokens.subheadline.copyWith(
                                color: colors.label,
                              ),
                            ),
                            const SizedBox(height: 8),
                            GlassDialogTextField(
                              initialValue: _saved,
                              placeholder: '输入备注',
                              onChanged: (v) => draft = v,
                            ),
                            const SizedBox(height: 12),
                            GlassButton(
                              tint: colorScheme.primary,
                              onPressed: () => dismiss(draft),
                              child: const Text('保存备注'),
                            ),
                            const SizedBox(height: 8),
                            GlassButton(
                              onPressed: () => dismiss(null),
                              child: const Text('取消'),
                            ),
                          ],
                        ),
                      ),
                    );
                  },
                ),
              ),
              const SizedBox(width: 10),
              GlassButton(
                width: 52,
                height: 52,
                padding: EdgeInsets.zero,
                semanticLabel: '增加计数',
                onPressed: () => setState(() {
                  _count++;
                  _result = '页面计数：$_count';
                }),
                child: GlassGlyphIcon(
                  GlassGlyphs.add,
                  color: colors.label,
                  size: 24,
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 16),
        GlassButton(
          onPressed: () => setState(() {
            _count++;
            _result = '页面计数：$_count';
          }),
          child: Text('页面计数 · $_count'),
        ),
      ],
    );
  }

  Widget _buildThemeControls(ColorScheme colorScheme) {
    return GlassButton(
      tint: colorScheme.primary,
      onPressed: () {
        final next =
            GlassColorStyle.values[(widget.colorStyle.index + 1) %
                GlassColorStyle.values.length];
        widget.onColorStyleChanged(next);
        setState(() => _result = '色彩风格：${next.name}');
      },
      child: Text('色彩风格：${widget.colorStyle.name}'),
    );
  }

  Widget _buildGlyphGrid(Ios27PageColors colors) {
    final entries = GlassGlyphs.all.entries.toList();
    return Ios27ListSection(
      title: '${entries.length} 个矢量图标',
      child: Padding(
        padding: const EdgeInsets.all(8),
        child: GridView.builder(
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          itemCount: entries.length,
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 3,
            mainAxisExtent: 80,
          ),
          itemBuilder: (context, index) {
            final entry = entries[index];
            final filled = _selectedGlyph == entry.key;
            return InkWell(
              borderRadius: BorderRadius.circular(14),
              onTap: () => setState(() {
                _selectedGlyph = filled ? '' : entry.key;
                _result = filled ? '已取消选择 ${entry.key}' : '已选择图标 ${entry.key}';
              }),
              child: Padding(
                padding: const EdgeInsets.all(8),
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    AnimatedGlassGlyph(
                      glyph: entry.value,
                      filled: filled,
                      color: colors.accent,
                      size: 28,
                    ),
                    const SizedBox(height: 4),
                    Text(
                      entry.key,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: Ios27Tokens.caption2.copyWith(color: colors.label),
                    ),
                  ],
                ),
              ),
            );
          },
        ),
      ),
    );
  }
}
