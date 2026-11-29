import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

import '../catalog.dart';

/// Mirrors `ListeningModeExamplePage.kt` 1-to-1.
class ListeningModeExamplePage extends StatefulWidget {
  const ListeningModeExamplePage({super.key, required this.onBack});

  final VoidCallback onBack;

  @override
  State<ListeningModeExamplePage> createState() =>
      _ListeningModeExamplePageState();
}

class _ListeningModeExamplePageState extends State<ListeningModeExamplePage> {
  ListeningMode _selected = ListeningMode.noiseCancellation;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return DemoSubpageScaffold(
      onBack: widget.onBack,
      bodyBuilder: (context, scroll, topInset) => SingleChildScrollView(
        controller: scroll,
        padding: EdgeInsets.only(top: topInset + 72, bottom: 24),
        child: Ios27PageContent(
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 2, vertical: 14),
              child: ListeningModeSelector(
                selected: _selected,
                onSelected: (mode) => setState(() => _selected = mode),
              ),
            ),
            const SizedBox(height: 14),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 20),
              child: Text(
                '当前模式：${_selected.label}',
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 20),
              child: Text(
                '跟随应用配色；这里只演示选择状态，不控制耳机。',
                style: Ios27Tokens.subheadline.copyWith(
                  color: colors.secondaryLabel,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
