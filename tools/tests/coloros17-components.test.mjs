import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
const root = path.resolve(import.meta.dirname, '../..');
const read = file => fs.readFileSync(path.join(root, file), 'utf8');
const base = 'docs/baselines/coloros17-extracted/settings-17.0.0/';
const manifest = JSON.parse(read(base + 'component-index.json'));
const bridge = read('COUI/src/main/java/dev/liquidglass/coloros17/ColorOs17SettingsComponents.kt');
const page = read('COUI/src/main/java/dev/liquidglass/coloros17/ColorOs17ExamplePage.kt');

test('original extraction hashes and every catalog source remain intact', () => {
    for (const file of manifest.files) {
        const bytes = fs.readFileSync(path.join(root, base, file.path));
        assert.equal(crypto.createHash('sha256').update(bytes).digest('hex'), file.sha256, file.path);
    }
    assert.equal(manifest.catalog.length, 29);
    for (const entry of manifest.catalog) assert(manifest.files.some(file => file.path === entry.source));
});

test('native code source is ROM-gated, installed, system-marked and platform-signed', () => {
    assert.match(bridge, /ColorOs17RomPolicy\.isColorOs17/);
    assert.match(bridge, /Build\.VERSION\.SDK_INT >= 33/);
    assert.match(bridge, /FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP/);
    assert.match(bridge, /checkSignatures\("android", SETTINGS_PACKAGE\)/);
    assert.match(bridge, /createPackageContext\(SETTINGS_PACKAGE/);
    assert.match(bridge, /Class\.forName\(name, false, context\.classLoader\)/);
    assert.doesNotMatch(bridge, /DexClassLoader|setHiddenApiExemptions|Runtime\.getRuntime|drawBackdrop/);
});

test('foreign theme/resources and host Activity stay distinct', () => {
    assert.match(bridge, /"Theme\.COUI\.Dark" else "Theme\.COUI"/);
    assert.match(bridge, /getResources\(\): Resources = source\.resources/);
    assert.match(bridge, /ContextThemeWrapper\(host, theme\)/);
    assert.match(bridge, /dialog\.setOwnerActivity\(activity\)/);
    assert.match(bridge, /call\(preference, "setPersistent", false\)/);
    assert.match(bridge, /closers\.asReversed\(\)/);
    assert.match(bridge, /catch \(error: LinkageError\)/);
});

test('COUI module and android/ modules are decoupled', () => {
    const routes = read('android/sample/src/main/java/dev/liquidglass/sample/IphoneExamples.kt');
    assert.doesNotMatch(routes, /ColorOs17ComponentCatalog|ColorOs17ExamplePage/);
    assert.doesNotMatch(read('COUI/build.gradle.kts'), /project\(":(liquidglass|melox-tabbar|liquidglass-ios27|sample)"\)/);
    assert.match(read('COUI/src/main/AndroidManifest.xml'), /com\.android\.settings/);
    assert.doesNotMatch(read('android/liquidglass/src/main/AndroidManifest.xml'), /com\.android\.settings/);
    assert.match(page, /session\.createView/);
    assert.match(page, /session\.showPopup/);
    assert.match(page, /无法调用原组件/);
    assert.match(page, /session\?\.close\(\)/);
    assert.doesNotMatch(page, /\.layerBackdrop\(|drawBackdrop|ExampleRecordedDesignPage|FigmaSceneView|Slider\(|Switch\(|AlertDialog\(/);
});

test('COUI native example keeps system density', () => {
    assert.match(page, /Density\(host\.resources\.displayMetrics\.density, configuration\.fontScale\)/);
});

test('declarative CouiCatalog entries map to extracted Settings 17.0.0 classes and stay safe', () => {
    const catalog = read('COUI/src/main/java/dev/liquidglass/coui/CouiCatalog.kt');
    const items = [...catalog.matchAll(/item\(\s*"([^"]+)",\s*CouiComponentCategory\.\w+,\s*"[^"]+",\s*"[^"]+",\s*"([^"]+)"([^)]*)\)/g)];
    assert.ok(items.length >= 55, `Expected >= 55 registry items, got ${items.length}`);
    for (const [, key, shortClass, extra] of items) {
        if (extra.includes('extractedSource = false')) continue;
        const javaPath = path.join(root, base, 'sources/com/coui/appcompat', shortClass.replaceAll('.', '/') + '.java');
        assert.ok(fs.existsSync(javaPath), `Missing extracted Java for ${key}: ${javaPath}`);
    }
    const couiDir = path.join(root, 'COUI/src/main/java/dev/liquidglass/coui');
    for (const name of fs.readdirSync(couiDir).filter(f => f.endsWith('.kt'))) {
        const text = fs.readFileSync(path.join(couiDir, name), 'utf8');
        assert.doesNotMatch(text, /DexClassLoader|setHiddenApiExemptions|Runtime\.getRuntime|drawBackdrop|\.layerBackdrop\(/, name);
    }
    const rootBuild = read('build.gradle.kts');
    assert.match(rootBuild, /tasks\.register\("packageCouiLibrary"\)/);
    assert.match(rootBuild, /tasks\.register\("packageLibrary"\)/);
    const sampleBuild = read('COUI/sample/build.gradle.kts');
    assert.match(sampleBuild, /implementation\(project\(":coui"\)\)/);
    assert.doesNotMatch(sampleBuild, /project\(":(liquidglass|melox-tabbar|liquidglass-ios27|sample)"\)/);
});

test('COUI sample app follows modular shell/catalog structure and stays decoupled', () => {
    const sampleDir = path.join(root, 'COUI/sample/src/main/java/dev/liquidglass/coui/sample');
    const requiredFiles = [
        'CouiSampleActivity.kt',
        'SampleAppState.kt',
        'SamplePageChrome.kt',
        'SampleMainShell.kt',
        'SampleCatalog.kt',
        'SampleBasicDemos.kt',
        'SampleOverlayDemos.kt',
        'SampleStructureDemos.kt',
        'SampleSystemAndSettingsPages.kt',
    ];
    for (const fileName of requiredFiles) {
        const fullPath = path.join(sampleDir, fileName);
        assert.ok(fs.existsSync(fullPath), `Missing sample file: ${fileName}`);
        const text = fs.readFileSync(fullPath, 'utf8');
        assert.doesNotMatch(
            text,
            /DexClassLoader|setHiddenApiExemptions|Runtime\.getRuntime|drawBackdrop|\.layerBackdrop\(|dev\.liquidglass\.sample|com\.zeaze\.tianyinwallpaper/,
            fileName,
        );
    }
    const shell = read('COUI/sample/src/main/java/dev/liquidglass/coui/sample/SampleMainShell.kt');
    assert.match(shell, /Components\(1,\s*"组件"/);
    assert.match(shell, /Notes\(2,\s*"说明"/);
    assert.match(shell, /Settings\(3,\s*"设置"/);
});
