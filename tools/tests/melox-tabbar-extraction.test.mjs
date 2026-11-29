import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const read = file => fs.readFileSync(path.join(root, file), 'utf8');
const prefix = 'android/melox-tabbar/src/main/kotlin/com/lladlam/melox/';
const manifest = JSON.parse(read('docs/baselines/melox-tabbar-extracted/manifest.json'));
const reviews = JSON.parse(read('docs/audits/melox-tabbar-merged-files.json')).files;
test('extracted source and binary assets match their recorded hashes', () => {
  for (const file of manifest.extractedFiles) {
    const review = reviews.find(entry => entry.path === file.path);
    if (review) assert.equal(review.baselineSha256, file.sha256, file.path);
    if (review?.removed) {
      assert.equal(review.mergedSha256, null, file.path);
      assert.ok(!fs.existsSync(path.join(root, file.path)), file.path);
      continue;
    }
    const bytes = fs.readFileSync(path.join(root, file.path));
    assert.equal(crypto.createHash('sha256').update(bytes).digest('hex'), review?.mergedSha256 ?? file.sha256, file.path);
  }
});
test('unified chrome retains original spring and drag lifecycle', () => {
  const original = read('docs/baselines/melox-tabbar-extracted/source/ui/MeloXApp.kt').replaceAll('\r\n', '\n');
  const output = read(prefix + 'ui/MeloXBottomChrome.kt');
  const start = 'internal fun MeloXBottomChrome(';
  const stop = '\n@Composable\nprivate fun RowScope.RootTabButton';
  const extractedBody = output.slice(output.indexOf(start), output.indexOf(stop));
  const originalBody = original.slice(original.indexOf('private fun MeloXBottomChrome('), original.indexOf(stop))
    .replace('private fun MeloXBottomChrome(', start)
    .replace('    source: MusicSource,\n', '')
    .replaceAll('.titleFor(source)', '.titleFor()')
    .replace('val searchContentDescription = stringResource(R.string.tab_search)', 'val searchContentDescription = AppTab.Search.titleFor()');
  for (const [from, to] of [
    ['    val rawProgress by animateFloatAsState(', '    val navHeight ='],
    ['                val dampedDock = remember(', '                LaunchedEffect('],
  ]) {
    const startAt = originalBody.indexOf(from);
    const endAt = originalBody.indexOf(to, startAt + from.length);
    assert.ok(startAt >= 0 && endAt > startAt, from);
    assert.ok(extractedBody.includes(originalBody.slice(startAt, endAt)), from);
  }
});
test('unified optics use shared core and keep custom highlight outside sampling transforms', () => {
  const output = read(prefix + 'ui/glass/MeloXBackdropComponents.kt');
  assert.match(output, /import com.zeaze.tianyinwallpaper.backdrop.drawBackdrop/);
  assert.doesNotMatch(output, /import com.kyant.backdrop/);
  assert.match(output, /surfaceLayerBlock = decoration\?\.let/);
  assert.match(output, /rememberCombinedBackdrop\(backdrop, panelBackdrop \?: backdrop\)/);
  assert.match(output, /if \(p > 0.001f\)/);
});
test('mini-player preserves original layout outside the reviewed player changes', () => {
  const original = read('docs/baselines/melox-tabbar-extracted/source/ui/player/MeloXIOSMiniPlayer.kt').replaceAll('\r\n', '\n')
    .replace('import com.lladlam.melox.playback.MeloXAudioReactiveRuntime\n', '')
    .replace('    applyPlayerArtworkScale: Boolean = true,\n',
      '    applyPlayerArtworkScale: Boolean = true,\n    audioSample: (String?) -> MeloXAudioReactiveSample = { MeloXAudioReactiveSample.Idle },\n')
    .replace('MeloXAudioReactiveRuntime.sample(state.mediaId)', 'audioSample(state.mediaId)');
  const miniPlayer = read(prefix + 'ui/player/MeloXIOSMiniPlayer.kt');
  const outsideReviewedChanges = source => source.replaceAll('\r\n', '\n')
    .replace(/^import (?:androidx\.compose\.runtime\.(?:collectAsState|withFrameNanos)|androidx\.compose\.ui\.text\.style\.TextAlign|androidx\.lifecycle\.(?:Lifecycle|compose\.LocalLifecycleOwner)|kotlinx\.coroutines\.delay|kotlin\.math\.(?:abs|exp))\n/gm, '')
    .replace(/^import (?:androidx\.compose\.foundation\.gestures\.(?:detectHorizontalDragGestures|awaitEachGesture|awaitFirstDown)|androidx\.compose\.ui\.input\.pointer\.PointerEventPass|androidx\.compose\.runtime\.(?:mutableFloatStateOf|mutableIntStateOf|rememberUpdatedState|snapshotFlow)|kotlinx\.coroutines\.(?:CoroutineStart|Job|channels\.Channel|flow\.first|withTimeoutOrNull))\n/gm, '')
    .replace(/@OptIn\(ExperimentalSharedTransitionApi::class\)\n@Composable\nfun MeloXIOSMiniPlayer\([\s\S]*?(?=    val scope)/, '')
    .replace(/    (?:val latestState|var accumulatedDrag)[\s\S]*?(    val expansionProgress)/, '$1')
    .replace('    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()\n', '')
    .replace(/    \/\/ The mini visualizer[\s\S]*?(?=    \/\/ All source chrome)/, '')
    .replace(/^ {12}(?:if \(leadingControl != null\)|MiniDancingBars\()[\s\S]*?(?=^ {12}\/\/ ── 控件舞台)/m, '')
    .replace(/private fun MiniDancingBars\([\s\S]*?(?=private enum class MiniGlyph)/, '')
    .replace(/^    val title(?:Alignment|Modifier) = .*\n/gm, '')
    .replace(/^\s+(?:modifier = titleModifier|textAlign = titleAlignment|modifier = titleModifier, textAlign = titleAlignment),\n/gm, '')
    .replaceAll('if (showArtist) Text(', 'Text(')
    .replace(/if \(trailingControl != null\) \{\s*trailingControl\(\)\s*\} else if /, 'if ')
    .replace(/(\/\/ actual MiniPlay glass fades before the full-screen scene owns the\n            \/\/ surface\.\n)[\s\S]*?(?=\n        \}\n\n        \/\/ The glass draws)/, '$1')
    .replace(/@Composable\nprivate fun MiniPlayerSurface\([\s\S]*?(?=private data class MiniTrackSwipe)/, '')
    .replace(/    \/\/ Keep (?:the song|both rows)[\s\S]*?(    val dragProgress)/, '$1')
    .replace(/                        \.pointerInput\((?:state\.mediaId|swipeWidth)[^\n]*\n[\s\S]*?(                        \.clickable\()/, '$1')
    .replace('onClick = { trackSwipes.trySend(MiniTrackSwipe(-1, offset = null)) },', 'onClick = state::next,')
    .replace(/private data class MiniTrackSwipe[\s\S]*?(?=private fun MeloXPlaybackUiState\.adjacentMiniTrack)/, '')
    .replace(/private fun MeloXPlaybackUiState\.adjacentMiniTrack[\s\S]*?\n\}\n\n/, '');
  assert.equal(outsideReviewedChanges(miniPlayer), outsideReviewedChanges(original));
  assert.match(miniPlayer, /for \(swipe in trackSwipes\) \{\s+val outgoing = latestState/);
  assert.match(miniPlayer, /awaitPointerEvent\(PointerEventPass\.Initial\)[\s\S]*?settleJob\?\.cancel\(\)[\s\S]*?change\.consume\(\)/);
  assert.match(miniPlayer, /else trackSwipes\.trySend\(MiniTrackSwipe\(direction, offset\)\)/);
  assert.match(miniPlayer, /snapshotFlow \{ latestState\.currentIndex to latestState\.mediaId \}\s+\.first \{ \(index, mediaId\) -> index != outgoing\.currentIndex \|\| mediaId != outgoing\.mediaId \}/);
  assert.match(miniPlayer, /active = lifecycle\.isAtLeast\(Lifecycle\.State\.STARTED\) && expansionProgress <= 0\.01f/);
  assert.match(miniPlayer, /while \(isPlaying \|\| bars\.any \{ it != restHeight \}\)/);
  assert.match(miniPlayer, /Canvas\(modifier\) \{\s+@Suppress\("UNUSED_EXPRESSION"\)\s+redraw\.intValue/);
  for (const file of ['ui/player/MeloXPlayerTransitionSpec.kt', 'ui/player/MeloXPlayerTransitionKeys.kt']) {
    assert.equal(read(prefix + file), read('docs/baselines/melox-tabbar-extracted/source/' + file).replaceAll('\r\n', '\n'));
  }
  const glass = read('docs/baselines/melox-tabbar-extracted/source/ui/glass/MeloXBackdropComponents.kt').replaceAll('\r\n', '\n');
  const output = read(prefix + 'ui/glass/MeloXBackdropComponents.kt');
  for (const [start, stop] of [['/** Shared interaction state', '/**\n * Official LiquidButton'],
    ['/** Applies the same optical', '/** Shared material entry']]) {
    const originalBlock = glass.slice(glass.indexOf(start), glass.indexOf(stop))
      .replaceAll('PublicInteractiveHighlight', 'InteractiveHighlight')
      .replace('InteractiveHighlight(animationScope)', 'InteractiveHighlight(animationScope, cancelOnConsumed = false)');
    assert.ok(output.includes(originalBlock));
  }
});

test('mini-player draws the spectrum only on changes and the glass fade only during transitions', () => {
  const mini = read(prefix + 'ui/player/MeloXIOSMiniPlayer.kt');
  assert.doesNotMatch(mini, /withFrameNanos/);
  assert.match(mini, /if \(changed\) redraw\.intValue\+\+\s+if \(!isPlaying && !moving\) break/);
  assert.match(mini, /delay\(if \(moving\) 16L else 50L\)/);
  assert.match(mini, /private fun MiniPlayerSurface\([\s\S]*?if \(alpha <= 0f\) return[\s\S]*?if \(alpha < 1f\) Modifier\.graphicsLayer[\s\S]*?\.meloXLiquidBottomBar\(/);
});
test('motion and tone sampler are unchanged', () => {
  for (const file of ['ui/animation/MeloXMotion.kt', 'ui/glass/BottomBarToneSampler.kt']) {
    assert.equal(read(prefix + file), read('docs/baselines/melox-tabbar-extracted/source/' + file).replaceAll('\r\n', '\n'), file);
  }
});
test('navigation icons work without a bundled font', () => {
  const symbols = read(prefix + 'ui/glass/MeloXSymbol.kt');
  const paths = read(prefix + 'ui/glass/MeloXMaterialIconPaths.kt');
  for (const [, icon] of symbols.matchAll(/^\s+\w+\("[^"]+", "([^"]+)"\),/gm)) {
    assert.ok(paths.includes(`"${icon}" ->`), icon);
  }
  assert.doesNotMatch(symbols, /R\.font|Typeface/);
  for (const module of ['android/liquidglass', 'android/liquidglass-ios27', 'android/melox-tabbar']) {
    const fonts = path.join(root, module, 'src/main/res/font');
    assert.ok(!fs.existsSync(fonts) || fs.readdirSync(fonts).length === 0, module);
  }
});

test('shared drag state keeps indicator tap, consumed-event and search-return policies', () => {
  const drag = read(prefix + 'ui/glass/publicdemo/PublicDampedDragAnimation.kt');
  assert.match(drag, /: DampedDragState\(/);
  assert.match(drag, /cancelOnConsumed = false/);
  assert.match(drag, /if \(movedDuringGesture\) onDragStopped\(\) else onTap\(downPosition\)/);
  assert.match(drag, /animateValue\(value, bouncyValueAnimationSpec, pressFeedback = false\)/);
  assert.match(read(prefix + 'ui/MeloXBottomChrome.kt'), /InteractiveHighlight\([\s\S]*?cancelOnConsumed = false/);
});
test('safe scaffold captures content before drawing its sibling bar', () => {
  const source = read(prefix + 'ui/MeloXTabBar.kt');
  const facade = read('android/liquidglass-ios27/src/main/java/dev/liquidglass/GlassTabBar.kt');
  assert.match(facade, /Box\(Modifier.fillMaxSize\(\).layerBackdrop\(backdrop\), content = content\)\s+GlassTabBar\(/);
  assert.match(source, /onDispose \{ toneState.release\(\) \}/);
  assert.match(source, /LocalMeloXFrostedGlass provides frostedGlass/);
  assert.match(source, /if \(layout.compact\)\s*Modifier.wrapContentWidth\(Alignment.CenterHorizontally\)/);
  assert.match(source, /widthIn\(max = compactWidth\)/);
  assert.match(source, /64.dp \* tabs.size/);
  assert.match(source, /measuredModifier = measuredModifier.onGloballyPositioned/);
  assert.match(read('android/melox-tabbar/src/main/kotlin/dev/liquidglass/GlassTabBarStyle.kt'), /val compact: Boolean = false/);
});
test('host catalog routes the extracted bar to its own live page without editing Figma assets', () => {
  const router = read('android/sample/src/main/java/dev/liquidglass/sample/IphoneExamples.kt');
  assert.match(router, /filterNot \{ it.category in HiddenPhoneExampleCategories \|\| it.category == "Tab Bar" \} \+ MeloXTabBarExampleEntry/);
  assert.match(router, /entry\?\.key == MeloXTabBarExampleKey[\s\S]*MeloXTabBarExamplePage\(onBack = popBack\)/);
  assert.match(router, /MeloXTabBarExampleKey, "Tab Bar"/);
  assert.match(router, /entries.count \{ it.file.isNotBlank\(\) \}.*entries.count \{ it.file.isBlank\(\) \}.*个源码示例/);
  const page = read('android/sample/src/main/java/dev/liquidglass/sample/MeloXTabBarExamplePage.kt');
  assert.doesNotMatch(page, /Build.VERSION.SDK_INT < 26/);
  assert.match(page, /GlassTabBarScaffold\(/);
  assert.match(page, /onSelectedIndexChange = \{ selected = visibleTabs\[it\]; if \(options.expandOnSelect\) tabBarScrollState.expand\(\) \}/);
  assert.match(page, /TabBarParameterPanel\(/);
  assert.match(page, /layout = options.layout\(preset\)/);
  assert.match(page, /searchEnabled = options.searchEnabled/);
  const panel = read('android/sample/src/main/java/dev/liquidglass/sample/TabBarParameterPanel.kt');
  assert.match(panel, /GlassSwitch\(item.checked, item.change/);
  assert.match(panel, /GlassSlider\(/);
  assert.match(panel, /rememberCanvasBackdrop/);
  assert.doesNotMatch(panel, /layerBackdrop\(/);
  assert.doesNotMatch(page, /rememberPopupBackground|\.popupBackground\(/);
  assert.match(page, /ExampleTopChrome\(/);
  assert.match(page, /surfaceColor = colors.page/);
  assert.match(page, /blurAlpha = topBlurAlpha/);
  assert.match(page, /scrollDriven = true/);
  assert.match(page, /firstVisibleItemIndex > 0/);
  assert.match(page, /MeloXPlayerScaffold\(\s*state = playback,\s*showVolumeSlider = options\.showVolumeSlider/);
  assert.match(page, /player = if \(options.media\) miniPlayer else null/);
  assert.match(page, /nestedScroll\(tabBarMinimizeConnection\)/);
  assert.doesNotMatch(page, /Slot demonstration|播放器插槽|点击关闭/);
  assert.doesNotMatch(page, /FigmaSceneView|Ios27TabBarExample\(/);
});
test('original host fraction curves, gesture settling and shared artwork are carried over', () => {
  const app = read('docs/baselines/melox-tabbar-extracted/source/ui/MeloXApp.kt').replaceAll('\r\n', '\n');
  const host = read('docs/baselines/melox-tabbar-extracted/source/ui/player/MeloXIOSNowPlayingSharedHost.kt').replaceAll('\r\n', '\n');
  const output = read(prefix + 'ui/player/MeloXIOSNowPlayingSharedHost.kt')
    .replace(/    val switchBounce = remember[\s\S]*?(?=    val shadowElevation)/, '')
    .replace('maxHeight - contentTop - controlsHeight', 'maxHeight - contentTop - MeloXNowPlayingControlsHeight.dp')
    .replace(/                        val bounce = if[\s\S]*?(?=\n                    \})/,
      '                        scaleX = effectiveScale\n                        scaleY = effectiveScale');
  const curves = read(prefix + 'ui/player/MeloXPlayerFractionSpecs.kt');
  assert.ok(curves.includes(app.slice(app.indexOf('private fun playerAutomaticFractionSpec()'), app.indexOf('private fun smoothStep'))
    .replace('private fun playerAutomaticFractionSpec', 'internal fun playerAutomaticFractionSpec')
    .replace('private fun playerGestureSettleSpec', 'internal fun playerGestureSettleSpec')));
  for (const [start, stop] of [
    ['    val expansionProgress by animatedVisibilityScope', '    // NowPlaying owns'],
    ['        val dragRangePx', '        Box(\n            modifier = Modifier'],
    ['    val playbackScale by animateFloatAsState', '        // Transition overlay: dual cover slide animation'],
  ]) {
    const from = host.indexOf(start), to = host.indexOf(stop, from);
    assert.ok(output.includes(host.slice(from, to)), `Original fragment missing: ${start}`);
  }
  const wiring = read(prefix + 'ui/player/MeloXPlayerScaffold.kt');
  const updatedHost = read(prefix + 'ui/player/MeloXIOSNowPlayingSharedHost.kt');
  assert.match(updatedHost, /LaunchedEffect\(state\.mediaId, artworkMotionEnabled\)/);
  assert.match(updatedHost, /if \(expansionProgress >= 1f\) switchBounce\.value else 1f/);
  assert.match(wiring, /if \(showVolumeSlider\) \{\s+Spacer\(Modifier\.height\(31\.dp\)\)\s+SceneVolumeControl\(playbackState\)/);
  assert.match(wiring, /controlsHeight = controlsHeight/);
  assert.match(wiring, /SharedTransitionLayout/);
  assert.match(wiring, /playerTransition\.AnimatedVisibility/g);
  assert.match(wiring, /sharedTransitionScope = sharedScope, animatedVisibilityScope = this/);
  assert.match(wiring, /playerTransitionState\.seekTo\(fraction = fraction.coerceIn\(0f, 0.999f\), targetState = false\)/);
  assert.doesNotMatch(wiring, /status\s*=/);
});
test('automatic scroll shrink is the original 18px direction accumulator, not an onScroll approximation', () => {
  const app = read('docs/baselines/melox-tabbar-extracted/source/ui/MeloXApp.kt').replaceAll('\r\n', '\n');
  const original = app.slice(app.indexOf('    val tabBarMinimizeConnection = remember {'), app.indexOf('\n    LaunchedEffect(openNowPlayingRequest'))
    .replace('val tabBarMinimizeConnection = remember {', 'val tabBarMinimizeConnection = remember(this) {')
    .replace('tabBarMinimized = true', 'minimized = true').replace('tabBarMinimized = false', 'minimized = false');
  assert.ok(read(prefix + 'ui/MeloXTabBarScrollState.kt').includes(original));
});

test('play/pause transport animation and artwork springs are original source fragments', () => {
  const core = read('docs/baselines/melox-tabbar-extracted/source/ui/player/MeloXNowPlayingCoreControls.kt').replaceAll('\r\n', '\n');
  const parts = read(prefix + 'ui/player/MeloXArtworkSceneParts.kt');
  const from = core.indexOf('@Composable\nprivate fun SceneTransportControls');
  const to = core.indexOf('@Composable\ninternal fun ScenePageSelector', from);
  assert.ok(parts.replace('.height(MeloXNowPlayingVolumeRowHeight)', '.height(42.dp)').includes(core.slice(from, to)
    .replace('private fun SceneTransportControls', 'internal fun SceneTransportControls')
    .replace('private fun SceneVolumeControl', 'internal fun SceneVolumeControl')));
  const mini = read(prefix + 'ui/player/MeloXIOSMiniPlayer.kt');
  assert.match(mini, /applyPlayerArtworkScale/);
  const scaffold = read(prefix + 'ui/player/MeloXPlayerScaffold.kt');
  assert.match(scaffold, /playerArtworkPageUsesScale by remember \{ mutableStateOf\(false\) \}/);
  assert.match(scaffold, /LaunchedEffect\(Unit\) \{ playerArtworkPageUsesScale = true \}/);
  assert.match(scaffold, /Idle.copy\(isPlaying = state.isPlaying\)/);
});

test('mini-player slots replace spectrum and next while titles stay centered in both swipe layers', () => {
  const mini = read(prefix + 'ui/player/MeloXIOSMiniPlayer.kt');
  assert.equal((mini.match(/if \(showArtist\) Text\(/g) ?? []).length, 2);
  assert.equal((mini.match(/textAlign = titleAlignment/g) ?? []).length, 2);
  assert.match(mini, /if \(leadingControl != null\) \{\s*leadingControl\(\)\s*\} else \{[\s\S]*?MiniDancingBars\(/);
  assert.match(mini, /if \(trailingControl != null\) \{\s*trailingControl\(\)\s*\} else if \(compactNextAlpha > 0\.05f\)/);
  assert.match(mini, /swipe\.direction < 0 -> outgoing\.nextFromMiniPlayer\(\)/);
});

test('flowing-light rendering changes only audio/foreground service injection', () => {
  const original = read('docs/baselines/melox-tabbar-extracted/source/ui/player/MeloXFlowingLightBackdrop.kt').replaceAll('\r\n', '\n')
    .replace('import com.lladlam.melox.playback.MeloXAudioReactiveRuntime\n', '')
    .replace('import com.lladlam.melox.MeloXAppVisibility\n', '')
    .replace('import com.lladlam.melox.ui.settings.MeloXLyricsRenderingQuality', 'import com.lladlam.melox.ui.player.LocalMeloXAudioSampler\nimport com.lladlam.melox.ui.player.LocalMeloXForeground\nimport com.lladlam.melox.ui.settings.MeloXLyricsRenderingQuality')
    .replaceAll('val appInForeground = MeloXAppVisibility.isForeground', 'val appInForeground = LocalMeloXForeground.current')
    .replace('if (!MeloXAppVisibility.isForeground) continue', 'if (!appInForeground) continue')
    .replace('    var targetPalette by remember', '    val audioSampler = LocalMeloXAudioSampler.current\n    var targetPalette by remember')
    .replace('com.lladlam.melox.playback.MeloXAudioAnalysisLoad.isBusy', 'false /* UI-only host has no background audio analysis service */')
    .replace('MeloXAudioReactiveRuntime.sample(mediaId)', 'audioSampler(mediaId)');
  assert.equal(read(prefix + 'ui/player/MeloXFlowingLightBackdrop.kt'), original);
});
