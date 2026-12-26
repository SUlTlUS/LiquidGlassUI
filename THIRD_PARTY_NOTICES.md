# Third-Party Notices

This document records upstream open-source projects, licenses, copyright notices,
and modification summaries for **LiquidGlass UI**.

For the repository-level license, see [LICENSE](LICENSE) (**GNU GPL-3.0**). For
a concise plain-text attribution notice, see [NOTICE](NOTICE).

---

## Summary Table

| Upstream Project | License | Commit / Version | Affected Modules / Paths |
| --- | --- | --- | --- |
| [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) | Apache-2.0 | `65ab177e90e5c1d8c62e70cf7755841982da65f6` / `7c37be469afe478071f5107b8613158ca3b8b43d`; Maven `2.0.1` / `1.2.1` | `android/liquidglass` |
| [chen08209/FlClash](https://github.com/chen08209/FlClash) | GPL-3.0 | `7fd417fb9a9a277c6a9339a8ac87f907df7c25f7` | `android/liquidglass-ios27`, `flutter/liquidglass_ui` |
| [lladlam/MeloX-Android](https://github.com/lladlam/MeloX-Android) | GPL-3.0 | `723aa764462386440b76aed5df362dadf63a096f` | `android/melox-tabbar` |
| [miuix-kotlin-multiplatform/miuix](https://github.com/miuix-kotlin-multiplatform/miuix) | Apache-2.0 | `miuix-nav-android:0.9.4-rc01` | `android/sample` only |
| [Flutter Engine](https://github.com/flutter/flutter) | BSD-3-Clause | `round_superellipse_param.cc` | `android/liquidglass-ios27/src/main/java/dev/liquidglass/FlutterRSuperellipse.kt` |

---

## 1. Kyant0/AndroidLiquidGlass

- **Repository**: https://github.com/Kyant0/AndroidLiquidGlass
- **Copyright**: Copyright 2025 Kyant
- **License**: Apache License 2.0
  ([android/liquidglass/LICENSE](android/liquidglass/LICENSE),
  [META-INF copy](android/liquidglass/src/main/resources/META-INF/liquidglass-core/LICENSE))
- **Usage**:
  - Copied and modified sources under `android/liquidglass/src/main/java/dev/liquidglass/{backdrop,catalog,ui}/`
  - Transitive API dependencies: `io.github.kyant0:backdrop:2.0.1`, `io.github.kyant0:shapes:1.2.1`
- **Modification Summary (2026)**:
  - Refactored package names from `com.zeaze.tianyinwallpaper.*` to `dev.liquidglass.*`.
  - Fixed `ui/commom` typo to `dev.liquidglass.ui.common`.
  - Added optional `surfaceLayerBlock` / `surfaceShape` hooks, button lighting/motion locals, and Sketch/iOS 26–27 integration.
  - Full audit record: [docs/audits/liquid-glass-merged-files.json](docs/audits/liquid-glass-merged-files.json).

---

## 2. chen08209/FlClash

- **Repository**: https://github.com/chen08209/FlClash
- **Upstream Commit**: `7fd417fb9a9a277c6a9339a8ac87f907df7c25f7`
- **Copyright**: Copyright (C) 2024-2026 chen08209 and FlClash contributors
- **License**: GNU General Public License v3.0 (GPL-3.0)
  ([android/liquidglass-ios27/LICENSE](android/liquidglass-ios27/LICENSE),
  [flutter/liquidglass_ui/LICENSE](flutter/liquidglass_ui/LICENSE))
- **Usage**:
  - `android/liquidglass-ios27/src/main/java/dev/liquidglass/` (Compose + AGSL port of optical glass, goo fusion, menus, popups, dialogs, glyphs, and elastic motion)
  - `flutter/liquidglass_ui/lib/src/flclash/` and `flutter/liquidglass_ui/shaders/liquid_glass.frag`
  - Fixed glyph generator input: `tools/ios27/reference/app_glyphs.dart`
- **Modification Summary (2026)**:
  - Ported Dart/GLSL rendering, motion, popup, menu, and icon systems to native Jetpack Compose and AGSL in `:liquidglass-ios27`.
  - Stripped FlClash application dependencies and wrapped the Flutter engine into standalone package `flutter/liquidglass_ui`.
  - Added `GlassTheme`, `GlassBackdropState`, `GlassMenuButton`, `GlassDockShape`, and unified iOS 26/27 button mechanisms.
  - Full provenance record: [docs/ios27/provenance.md](docs/ios27/provenance.md) and [docs/ios27/merge-manifest.json](docs/ios27/merge-manifest.json).

---

## 3. lladlam/MeloX-Android

- **Repository**: https://github.com/lladlam/MeloX-Android
- **Upstream Commit**: `723aa764462386440b76aed5df362dadf63a096f`
- **License**: GNU General Public License v3.0 (GPL-3.0)
  ([android/melox-tabbar/LICENSE](android/melox-tabbar/LICENSE))
- **Usage**:
  - `android/melox-tabbar` (`dev.liquidglass:liquidglass-navigation`)
  - Includes upstream helper notice: [LICENSE-AndroidLiquidGlass](android/melox-tabbar/LICENSE-AndroidLiquidGlass)
  - Metadata: [provenance.json](android/melox-tabbar/src/main/resources/META-INF/melox-tabbar/provenance.json)
- **Modification Summary (2026)**:
  - Extracted bottom navigation chrome, mini player, and damped drag animation helpers.
  - Replaced legacy pending commit set with ordered FIFO queue and host reconciliation logic.

---

## 4. miuix-kotlin-multiplatform/miuix

- **Repository**: https://github.com/miuix-kotlin-multiplatform/miuix
- **Artifact**: `top.yukonga.miuix.kmp:miuix-nav-android:0.9.4-rc01`
- **License**: Apache License 2.0
- **Usage**:
  - Used strictly in the example app `android/sample` (`IphoneExamples.kt`, `Ios27ExampleComponents.kt`, `NativeExamplePage.kt`).
  - Not depended on or packaged by any published library module (`:liquidglass`, `:melox-tabbar`, `:liquidglass-ios27`, `:coui`, `flutter/liquidglass_ui`).

---

## 5. Flutter Engine (BSD-3-Clause)

- **Repository**: https://github.com/flutter/flutter
- **Reference File**: `round_superellipse_param.cc`
- **Usage**:
  - Octant fitting tables and rational quadratic + circular Bézier construction adapted in
    `android/liquidglass-ios27/src/main/java/dev/liquidglass/FlutterRSuperellipse.kt`.

```text
Copyright 2013 The Flutter Authors. All rights reserved.

Redistribution and use in source and binary forms, with or without modification,
are permitted provided that the following conditions are met:

    * Redistributions of source code must retain the above copyright
      notice, this list of conditions and the following disclaimer.
    * Redistributions in binary form must reproduce the above
      copyright notice, this list of conditions and the following
      disclaimer in the documentation and/or other materials provided
      with the distribution.
    * Neither the name of Google Inc. nor the names of its
      contributors may be used to endorse or promote products derived
      from this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
(INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```
