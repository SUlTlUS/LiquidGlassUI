import 'package:flutter/material.dart';

import '../flclash/icons/icons.dart';

/// Vector glyph type corresponding to `dev.liquidglass.GlassGlyph`.
typedef GlassGlyph = Glyph;

/// Complete 124-icon catalogue corresponding to `dev.liquidglass.GlassGlyphs`.
abstract final class GlassGlyphs {
  static const dashboard = AppGlyphs.dashboard;
  static const proxies = AppGlyphs.proxies;
  static const profiles = AppGlyphs.profiles;
  static const requests = AppGlyphs.requests;
  static const connections = AppGlyphs.connections;
  static const dns = AppGlyphs.dns;
  static const resources = AppGlyphs.resources;
  static const logs = AppGlyphs.logs;
  static const tools = AppGlyphs.tools;
  static const target = AppGlyphs.target;
  static const arrowBack = AppGlyphs.arrowBack;
  static const chevronBack = AppGlyphs.chevronBack;
  static const chevronForward = AppGlyphs.chevronForward;
  static const chevronDown = AppGlyphs.chevronDown;
  static const chevronUp = AppGlyphs.chevronUp;
  static const picker = AppGlyphs.picker;
  static const caretDown = AppGlyphs.caretDown;
  static const arrowUp = AppGlyphs.arrowUp;
  static const arrowDown = AppGlyphs.arrowDown;
  static const openExternal = AppGlyphs.openExternal;
  static const undo = AppGlyphs.undo;
  static const redo = AppGlyphs.redo;
  static const sync = AppGlyphs.sync;
  static const refresh = AppGlyphs.refresh;
  static const reset = AppGlyphs.reset;
  static const export = AppGlyphs.export;
  static const upload = AppGlyphs.upload;
  static const add = AppGlyphs.add;
  static const remove = AppGlyphs.remove;
  static const addCircle = AppGlyphs.addCircle;
  static const removeCircle = AppGlyphs.removeCircle;
  static const close = AppGlyphs.close;
  static const clearField = AppGlyphs.clearField;
  static const check = AppGlyphs.check;
  static const checkDouble = AppGlyphs.checkDouble;
  static const checkCircle = AppGlyphs.checkCircle;
  static const block = AppGlyphs.block;
  static const info = AppGlyphs.info;
  static const warning = AppGlyphs.warning;
  static const error = AppGlyphs.error;
  static const more = AppGlyphs.more;
  static const moreCircle = AppGlyphs.moreCircle;
  static const dragHandle = AppGlyphs.dragHandle;
  static const sort = AppGlyphs.sort;
  static const filter = AppGlyphs.filter;
  static const textShort = AppGlyphs.textShort;
  static const wrap = AppGlyphs.wrap;
  static const listAdd = AppGlyphs.listAdd;
  static const edit = AppGlyphs.edit;
  static const compose = AppGlyphs.compose;
  static const delete = AppGlyphs.delete;
  static const clearAll = AppGlyphs.clearAll;
  static const copy = AppGlyphs.copy;
  static const cut = AppGlyphs.cut;
  static const paste = AppGlyphs.paste;
  static const selectAll = AppGlyphs.selectAll;
  static const deselect = AppGlyphs.deselect;
  static const search = AppGlyphs.search;
  static const matchCase = AppGlyphs.matchCase;
  static const regex = AppGlyphs.regex;
  static const importFile = AppGlyphs.importFile;
  static const cloudDownload = AppGlyphs.cloudDownload;
  static const cloudSync = AppGlyphs.cloudSync;
  static const link = AppGlyphs.link;
  static const send = AppGlyphs.send;
  static const rules = AppGlyphs.rules;
  static const rulePresets = AppGlyphs.rulePresets;
  static const code = AppGlyphs.code;
  static const settings = AppGlyphs.settings;
  static const sliders = AppGlyphs.sliders;
  static const wrench = AppGlyphs.wrench;
  static const toggle = AppGlyphs.toggle;
  static const toggleOn = AppGlyphs.toggleOn;
  static const pin = AppGlyphs.pin;
  static const eye = AppGlyphs.eye;
  static const eyeOff = AppGlyphs.eyeOff;
  static const lock = AppGlyphs.lock;
  static const lockOpen = AppGlyphs.lockOpen;
  static const key = AppGlyphs.key;
  static const password = AppGlyphs.password;
  static const account = AppGlyphs.account;
  static const sparkle = AppGlyphs.sparkle;
  static const bolt = AppGlyphs.bolt;
  static const locate = AppGlyphs.locate;
  static const star = AppGlyphs.star;
  static const puzzle = AppGlyphs.puzzle;
  static const customize = AppGlyphs.customize;
  static const layers = AppGlyphs.layers;
  static const sun = AppGlyphs.sun;
  static const pureBlack = AppGlyphs.pureBlack;
  static const palette = AppGlyphs.palette;
  static const paintbrush = AppGlyphs.paintbrush;
  static const eyedropper = AppGlyphs.eyedropper;
  static const motion = AppGlyphs.motion;
  static const blur = AppGlyphs.blur;
  static const liquidGlass = AppGlyphs.liquidGlass;
  static const font = AppGlyphs.font;
  static const textSize = AppGlyphs.textSize;
  static const language = AppGlyphs.language;
  static const keyboard = AppGlyphs.keyboard;
  static const photos = AppGlyphs.photos;
  static const camera = AppGlyphs.camera;
  static const qrCode = AppGlyphs.qrCode;
  static const torch = AppGlyphs.torch;
  static const torchOff = AppGlyphs.torchOff;
  static const torchAuto = AppGlyphs.torchAuto;
  static const vpn = AppGlyphs.vpn;
  static const status = AppGlyphs.status;
  static const verified = AppGlyphs.verified;
  static const swap = AppGlyphs.swap;
  static const shuffle = AppGlyphs.shuffle;
  static const split = AppGlyphs.split;
  static const speed = AppGlyphs.speed;
  static const dataUsage = AppGlyphs.dataUsage;
  static const memory = AppGlyphs.memory;
  static const cpu = AppGlyphs.cpu;
  static const devices = AppGlyphs.devices;
  static const broom = AppGlyphs.broom;
  static const wifi = AppGlyphs.wifi;
  static const wifiOff = AppGlyphs.wifiOff;
  static const gavel = AppGlyphs.gavel;
  static const appsList = AppGlyphs.appsList;
  static const iconTile = AppGlyphs.iconTile;
  static const clock = AppGlyphs.clock;

  /// All 124 glyphs keyed by name, matching `GlassGlyphs.all` in Compose.
  static const Map<String, GlassGlyph> all = {
    'dashboard': dashboard,
    'proxies': proxies,
    'profiles': profiles,
    'requests': requests,
    'connections': connections,
    'dns': dns,
    'resources': resources,
    'logs': logs,
    'tools': tools,
    'target': target,
    'arrowBack': arrowBack,
    'chevronBack': chevronBack,
    'chevronForward': chevronForward,
    'chevronDown': chevronDown,
    'chevronUp': chevronUp,
    'picker': picker,
    'caretDown': caretDown,
    'arrowUp': arrowUp,
    'arrowDown': arrowDown,
    'openExternal': openExternal,
    'undo': undo,
    'redo': redo,
    'sync': sync,
    'refresh': refresh,
    'reset': reset,
    'export': export,
    'upload': upload,
    'add': add,
    'remove': remove,
    'addCircle': addCircle,
    'removeCircle': removeCircle,
    'close': close,
    'clearField': clearField,
    'check': check,
    'checkDouble': checkDouble,
    'checkCircle': checkCircle,
    'block': block,
    'info': info,
    'warning': warning,
    'error': error,
    'more': more,
    'moreCircle': moreCircle,
    'dragHandle': dragHandle,
    'sort': sort,
    'filter': filter,
    'textShort': textShort,
    'wrap': wrap,
    'listAdd': listAdd,
    'edit': edit,
    'compose': compose,
    'delete': delete,
    'clearAll': clearAll,
    'copy': copy,
    'cut': cut,
    'paste': paste,
    'selectAll': selectAll,
    'deselect': deselect,
    'search': search,
    'matchCase': matchCase,
    'regex': regex,
    'importFile': importFile,
    'cloudDownload': cloudDownload,
    'cloudSync': cloudSync,
    'link': link,
    'send': send,
    'rules': rules,
    'rulePresets': rulePresets,
    'code': code,
    'settings': settings,
    'sliders': sliders,
    'wrench': wrench,
    'toggle': toggle,
    'toggleOn': toggleOn,
    'pin': pin,
    'eye': eye,
    'eyeOff': eyeOff,
    'lock': lock,
    'lockOpen': lockOpen,
    'key': key,
    'password': password,
    'account': account,
    'sparkle': sparkle,
    'bolt': bolt,
    'locate': locate,
    'star': star,
    'puzzle': puzzle,
    'customize': customize,
    'layers': layers,
    'sun': sun,
    'pureBlack': pureBlack,
    'palette': palette,
    'paintbrush': paintbrush,
    'eyedropper': eyedropper,
    'motion': motion,
    'blur': blur,
    'liquidGlass': liquidGlass,
    'font': font,
    'textSize': textSize,
    'language': language,
    'keyboard': keyboard,
    'photos': photos,
    'camera': camera,
    'qrCode': qrCode,
    'torch': torch,
    'torchOff': torchOff,
    'torchAuto': torchAuto,
    'vpn': vpn,
    'status': status,
    'verified': verified,
    'swap': swap,
    'shuffle': shuffle,
    'split': split,
    'speed': speed,
    'dataUsage': dataUsage,
    'memory': memory,
    'cpu': cpu,
    'devices': devices,
    'broom': broom,
    'wifi': wifi,
    'wifiOff': wifiOff,
    'gavel': gavel,
    'appsList': appsList,
    'iconTile': iconTile,
    'clock': clock,
  };
}

/// Static icon widget corresponding to `dev.liquidglass.GlassGlyphIcon`.
class GlassGlyphIcon extends StatelessWidget {
  const GlassGlyphIcon(
    this.glyph, {
    super.key,
    this.color,
    this.size,
    this.fill,
  });

  final GlassGlyph glyph;
  final Color? color;
  final double? size;
  final double? fill;

  @override
  Widget build(BuildContext context) {
    return GlyphIcon(glyph, color: color, size: size, fill: fill);
  }
}

/// Animated fill/pop icon corresponding to `dev.liquidglass.AnimatedGlassGlyph`.
class AnimatedGlassGlyph extends StatelessWidget {
  const AnimatedGlassGlyph({
    super.key,
    required this.glyph,
    required this.filled,
    this.color,
    this.size,
  });

  final GlassGlyph glyph;
  final bool filled;
  final Color? color;
  final double? size;

  @override
  Widget build(BuildContext context) {
    Widget icon = AnimatedGlyph(glyph: glyph, filled: filled);
    if (color != null || size != null) {
      icon = IconTheme.merge(
        data: IconThemeData(color: color, size: size),
        child: icon,
      );
    }
    return icon;
  }
}
