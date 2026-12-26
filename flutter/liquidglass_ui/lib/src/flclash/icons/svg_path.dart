/*
 * Copyright (C) 2024-2026 chen08209 and FlClash contributors
 * Copyright (C) 2026 LiquidGlassUI contributors
 *
 * Adapted and modified from FlClash (commit 7fd417fb9a9a277c6a9339a8ac87f907df7c25f7), 2026.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * See LICENSE in the module root for full license text.
 */

import 'dart:math' as math;
import 'dart:ui' show Path;

/// Zero-dependency SVG path data parser supporting M/m, L/l, H/h, V/v,
/// C/c, S/s, Q/q, T/t, A/a, Z/z commands used by [GlyphPath].
Path parseSvgPathData(String data) {
  final path = Path();
  final scanner = _SvgScanner(data);
  var cx = 0.0;
  var cy = 0.0;
  var sx = 0.0;
  var sy = 0.0;
  var lastCtrlX = 0.0;
  var lastCtrlY = 0.0;
  var lastCmd = '';

  while (scanner.hasMore) {
    final cmd = scanner.nextCommand(lastCmd);
    if (cmd == null) break;
    final rel = cmd == cmd.toLowerCase();
    final upper = cmd.toUpperCase();

    switch (upper) {
      case 'M':
        final x = scanner.nextNumber() + (rel ? cx : 0.0);
        final y = scanner.nextNumber() + (rel ? cy : 0.0);
        path.moveTo(x, y);
        cx = sx = x;
        cy = sy = y;
        lastCtrlX = cx;
        lastCtrlY = cy;
        lastCmd = rel ? 'l' : 'L';
      case 'L':
        final x = scanner.nextNumber() + (rel ? cx : 0.0);
        final y = scanner.nextNumber() + (rel ? cy : 0.0);
        path.lineTo(x, y);
        cx = x;
        cy = y;
        lastCtrlX = cx;
        lastCtrlY = cy;
        lastCmd = cmd;
      case 'H':
        final x = scanner.nextNumber() + (rel ? cx : 0.0);
        path.lineTo(x, cy);
        cx = x;
        lastCtrlX = cx;
        lastCtrlY = cy;
        lastCmd = cmd;
      case 'V':
        final y = scanner.nextNumber() + (rel ? cy : 0.0);
        path.lineTo(cx, y);
        cy = y;
        lastCtrlX = cx;
        lastCtrlY = cy;
        lastCmd = cmd;
      case 'C':
        final ox = rel ? cx : 0.0;
        final oy = rel ? cy : 0.0;
        final x1 = scanner.nextNumber() + ox;
        final y1 = scanner.nextNumber() + oy;
        final x2 = scanner.nextNumber() + ox;
        final y2 = scanner.nextNumber() + oy;
        final x = scanner.nextNumber() + ox;
        final y = scanner.nextNumber() + oy;
        path.cubicTo(x1, y1, x2, y2, x, y);
        lastCtrlX = x2;
        lastCtrlY = y2;
        cx = x;
        cy = y;
        lastCmd = cmd;
      case 'S':
        final ox = rel ? cx : 0.0;
        final oy = rel ? cy : 0.0;
        final prevUpper = lastCmd.toUpperCase();
        final x1 = (prevUpper == 'C' || prevUpper == 'S')
            ? 2 * cx - lastCtrlX
            : cx;
        final y1 = (prevUpper == 'C' || prevUpper == 'S')
            ? 2 * cy - lastCtrlY
            : cy;
        final x2 = scanner.nextNumber() + ox;
        final y2 = scanner.nextNumber() + oy;
        final x = scanner.nextNumber() + ox;
        final y = scanner.nextNumber() + oy;
        path.cubicTo(x1, y1, x2, y2, x, y);
        lastCtrlX = x2;
        lastCtrlY = y2;
        cx = x;
        cy = y;
        lastCmd = cmd;
      case 'Q':
        final ox = rel ? cx : 0.0;
        final oy = rel ? cy : 0.0;
        final x1 = scanner.nextNumber() + ox;
        final y1 = scanner.nextNumber() + oy;
        final x = scanner.nextNumber() + ox;
        final y = scanner.nextNumber() + oy;
        path.quadraticBezierTo(x1, y1, x, y);
        lastCtrlX = x1;
        lastCtrlY = y1;
        cx = x;
        cy = y;
        lastCmd = cmd;
      case 'T':
        final ox = rel ? cx : 0.0;
        final oy = rel ? cy : 0.0;
        final prevUpper = lastCmd.toUpperCase();
        final x1 = (prevUpper == 'Q' || prevUpper == 'T')
            ? 2 * cx - lastCtrlX
            : cx;
        final y1 = (prevUpper == 'Q' || prevUpper == 'T')
            ? 2 * cy - lastCtrlY
            : cy;
        final x = scanner.nextNumber() + ox;
        final y = scanner.nextNumber() + oy;
        path.quadraticBezierTo(x1, y1, x, y);
        lastCtrlX = x1;
        lastCtrlY = y1;
        cx = x;
        cy = y;
        lastCmd = cmd;
      case 'A':
        final rx = scanner.nextNumber().abs();
        final ry = scanner.nextNumber().abs();
        final rotation = scanner.nextNumber();
        final largeArc = scanner.nextFlag();
        final sweep = scanner.nextFlag();
        final x = scanner.nextNumber() + (rel ? cx : 0.0);
        final y = scanner.nextNumber() + (rel ? cy : 0.0);
        _arcToCubic(path, cx, cy, rx, ry, rotation, largeArc, sweep, x, y);
        cx = x;
        cy = y;
        lastCtrlX = cx;
        lastCtrlY = cy;
        lastCmd = cmd;
      case 'Z':
        path.close();
        cx = sx;
        cy = sy;
        lastCtrlX = cx;
        lastCtrlY = cy;
        lastCmd = cmd;
    }
  }
  return path;
}

void _arcToCubic(
  Path path,
  double x1,
  double y1,
  double rxIn,
  double ryIn,
  double angleDeg,
  bool largeArc,
  bool sweep,
  double x2,
  double y2,
) {
  if ((x1 - x2).abs() < 1e-9 && (y1 - y2).abs() < 1e-9) return;
  if (rxIn < 1e-9 || ryIn < 1e-9) {
    path.lineTo(x2, y2);
    return;
  }

  final phi = angleDeg * math.pi / 180.0;
  final cosPhi = math.cos(phi);
  final sinPhi = math.sin(phi);

  final dx2 = (x1 - x2) / 2.0;
  final dy2 = (y1 - y2) / 2.0;
  final x1p = cosPhi * dx2 + sinPhi * dy2;
  final y1p = -sinPhi * dx2 + cosPhi * dy2;

  var rx = rxIn;
  var ry = ryIn;
  final lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry);
  if (lambda > 1.0) {
    final s = math.sqrt(lambda);
    rx *= s;
    ry *= s;
  }

  final rx2 = rx * rx;
  final ry2 = ry * ry;
  final x1p2 = x1p * x1p;
  final y1p2 = y1p * y1p;
  final denom = rx2 * y1p2 + ry2 * x1p2;
  final num = math.max(0.0, rx2 * ry2 - denom);
  final factor = (largeArc == sweep ? -1.0 : 1.0) * math.sqrt(num / denom);
  final cxp = factor * (rx * y1p / ry);
  final cyp = factor * (-ry * x1p / rx);

  final cx = cosPhi * cxp - sinPhi * cyp + (x1 + x2) / 2.0;
  final cy = sinPhi * cxp + cosPhi * cyp + (y1 + y2) / 2.0;

  double vecAngle(double ux, double uy, double vx, double vy) {
    final dot = ux * vx + uy * vy;
    final len = math.sqrt((ux * ux + uy * uy) * (vx * vx + vy * vy));
    final cosA = (dot / len).clamp(-1.0, 1.0);
    final sign = (ux * vy - uy * vx) < 0 ? -1.0 : 1.0;
    return sign * math.acos(cosA);
  }

  final theta1 = vecAngle(1, 0, (x1p - cxp) / rx, (y1p - cyp) / ry);
  var dTheta = vecAngle(
    (x1p - cxp) / rx,
    (y1p - cyp) / ry,
    (-x1p - cxp) / rx,
    (-y1p - cyp) / ry,
  );
  if (!sweep && dTheta > 0) {
    dTheta -= 2 * math.pi;
  } else if (sweep && dTheta < 0) {
    dTheta += 2 * math.pi;
  }

  final segments = math.max(1, (dTheta.abs() / (math.pi / 2)).ceil());
  final delta = dTheta / segments;
  final t = (4.0 / 3.0) * math.tan(delta / 4.0);

  var a = theta1;
  for (var i = 0; i < segments; i++) {
    final next = a + delta;
    final cosA = math.cos(a);
    final sinA = math.sin(a);
    final cosB = math.cos(next);
    final sinB = math.sin(next);

    final e1x = cosA - t * sinA;
    final e1y = sinA + t * cosA;
    final e2x = cosB + t * sinB;
    final e2y = sinB - t * cosB;

    final c1x = cx + cosPhi * rx * e1x - sinPhi * ry * e1y;
    final c1y = cy + sinPhi * rx * e1x + cosPhi * ry * e1y;
    final c2x = cx + cosPhi * rx * e2x - sinPhi * ry * e2y;
    final c2y = cy + sinPhi * rx * e2x + cosPhi * ry * e2y;
    final ex = cx + cosPhi * rx * cosB - sinPhi * ry * sinB;
    final ey = cy + sinPhi * rx * cosB + cosPhi * ry * sinB;

    path.cubicTo(c1x, c1y, c2x, c2y, ex, ey);
    a = next;
  }
}

class _SvgScanner {
  _SvgScanner(this.source);

  final String source;
  int _pos = 0;

  bool get hasMore {
    _skipSeparators();
    return _pos < source.length;
  }

  void _skipSeparators() {
    while (_pos < source.length) {
      final c = source.codeUnitAt(_pos);
      if (c == 0x20 || c == 0x09 || c == 0x0A || c == 0x0D || c == 0x2C) {
        _pos++;
      } else {
        break;
      }
    }
  }

  bool _isCommandChar(int c) =>
      (c >= 0x41 && c <= 0x5A) || (c >= 0x61 && c <= 0x7A);

  String? nextCommand(String previous) {
    _skipSeparators();
    if (_pos >= source.length) return null;
    final c = source.codeUnitAt(_pos);
    if (_isCommandChar(c)) {
      _pos++;
      return String.fromCharCode(c);
    }
    return previous.isEmpty ? null : previous;
  }

  bool nextFlag() {
    _skipSeparators();
    if (_pos >= source.length) return false;
    final c = source.codeUnitAt(_pos);
    if (c == 0x30 || c == 0x31) {
      _pos++;
      return c == 0x31;
    }
    return nextNumber() != 0;
  }

  double nextNumber() {
    _skipSeparators();
    final start = _pos;
    if (_pos < source.length &&
        (source.codeUnitAt(_pos) == 0x2B || source.codeUnitAt(_pos) == 0x2D)) {
      _pos++;
    }
    var seenDot = false;
    while (_pos < source.length) {
      final c = source.codeUnitAt(_pos);
      if (c >= 0x30 && c <= 0x39) {
        _pos++;
      } else if (c == 0x2E && !seenDot) {
        seenDot = true;
        _pos++;
      } else {
        break;
      }
    }
    if (_pos < source.length &&
        (source.codeUnitAt(_pos) == 0x65 || source.codeUnitAt(_pos) == 0x45)) {
      _pos++;
      if (_pos < source.length &&
          (source.codeUnitAt(_pos) == 0x2B || source.codeUnitAt(_pos) == 0x2D)) {
        _pos++;
      }
      while (_pos < source.length) {
        final c = source.codeUnitAt(_pos);
        if (c >= 0x30 && c <= 0x39) {
          _pos++;
        } else {
          break;
        }
      }
    }
    if (_pos == start) return 0.0;
    return double.parse(source.substring(start, _pos));
  }
}
