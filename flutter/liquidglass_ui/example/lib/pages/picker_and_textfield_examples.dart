import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';
import 'package:liquidglass_ui/primitives.dart';

// ---------------------------------------------------------------------------
// 1. Text Fields — 1:1 with `Ios27TextFieldsExample.kt`
// ---------------------------------------------------------------------------

enum _Ios27TextFieldPreview {
  placeholder('Placeholder', ''),
  focused('Focused', ''),
  typing('Typing', 'Value'),
  valueEntered('Value Entered', 'Value');

  const _Ios27TextFieldPreview(this.label, this.initialValue);
  final String label;
  final String initialValue;
}

/// Four editable states from `Examples/Text Fields`, kept in the source's
/// 208dp (4 × 52dp) inset group, matching `Ios27TextFieldsExample.kt` 1-to-1.
class Ios27TextFieldsExample extends StatelessWidget {
  const Ios27TextFieldsExample({
    super.key,
    required this.onStatusChanged,
  });

  final ValueChanged<String> onStatusChanged;

  @override
  Widget build(BuildContext context) {
    return Ios27ListSection(
      child: Ios27ListRows<_Ios27TextFieldPreview>(
        items: _Ios27TextFieldPreview.values,
        itemBuilder: (_, preview, _) => _Ios27EditableTextFieldRow(
          preview: preview,
          onStatusChanged: onStatusChanged,
        ),
      ),
    );
  }
}

class _Ios27EditableTextFieldRow extends StatefulWidget {
  const _Ios27EditableTextFieldRow({
    required this.preview,
    required this.onStatusChanged,
  });

  final _Ios27TextFieldPreview preview;
  final ValueChanged<String> onStatusChanged;

  @override
  State<_Ios27EditableTextFieldRow> createState() =>
      _Ios27EditableTextFieldRowState();
}

class _Ios27EditableTextFieldRowState
    extends State<_Ios27EditableTextFieldRow> {
  late final TextEditingController _controller = TextEditingController(
    text: widget.preview.initialValue,
  );
  final FocusNode _focusNode = FocusNode();
  bool _touched = false;
  bool _focused = false;
  bool _clearPressed = false;

  @override
  void initState() {
    super.initState();
    _focusNode.addListener(_onFocusChange);
  }

  void _onFocusChange() {
    if (!mounted) return;
    setState(() {
      _focused = _focusNode.hasFocus;
      if (_focused) _touched = true;
    });
  }

  @override
  void dispose() {
    _focusNode
      ..removeListener(_onFocusChange)
      ..dispose();
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final value = _controller.text;
    final showPreviewCaret =
        !_touched &&
        (widget.preview == _Ios27TextFieldPreview.focused ||
            widget.preview == _Ios27TextFieldPreview.typing);
    final showPlaceholder = value.isEmpty && !_focused && !showPreviewCaret;
    final showClear = value.isNotEmpty && (_focused || showPreviewCaret);
    final textStyle = Ios27Tokens.body.copyWith(color: colors.label);

    return Semantics(
      label: '${widget.preview.label} 输入框',
      child: SizedBox(
        height: 52,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              Expanded(
                child: Stack(
                  alignment: Alignment.centerLeft,
                  children: [
                    Opacity(
                      opacity: showPreviewCaret ? 0.0 : 1.0,
                      child: TextField(
                        controller: _controller,
                        focusNode: _focusNode,
                        maxLines: 1,
                        style: textStyle,
                        cursorColor: colors.accent,
                        cursorWidth: 2,
                        cursorHeight: 22,
                        decoration: const InputDecoration(
                          isDense: true,
                          border: InputBorder.none,
                          contentPadding: EdgeInsets.zero,
                        ),
                        onChanged: (next) {
                          setState(() => _touched = true);
                          widget.onStatusChanged(
                            '${widget.preview.label}：$next',
                          );
                        },
                      ),
                    ),
                    if (showPlaceholder)
                      IgnorePointer(
                        child: Text(
                          'Placeholder',
                          style: textStyle.copyWith(
                            color: colors.secondaryLabel.withValues(
                              alpha: 0.30,
                            ),
                          ),
                        ),
                      ),
                    if (showPreviewCaret)
                      IgnorePointer(
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          crossAxisAlignment: CrossAxisAlignment.center,
                          children: [
                            if (value.isNotEmpty) Text(value, style: textStyle),
                            Padding(
                              padding: EdgeInsets.only(
                                left: value.isEmpty ? 0 : 1,
                              ),
                              child: Container(
                                width: 2,
                                height: 22,
                                color: colors.accent,
                              ),
                            ),
                          ],
                        ),
                      ),
                  ],
                ),
              ),
              if (showClear)
                Semantics(
                  container: true,
                  button: true,
                  label: '清除 ${widget.preview.label} 输入框',
                  child: GestureDetector(
                    behavior: HitTestBehavior.opaque,
                    onTapDown: (_) => setState(() => _clearPressed = true),
                    onTapUp: (_) {
                      setState(() {
                        _clearPressed = false;
                        _touched = true;
                        _controller.clear();
                      });
                      _focusNode.requestFocus();
                      widget.onStatusChanged(
                        '已清除 ${widget.preview.label}',
                      );
                    },
                    onTapCancel: () => setState(() => _clearPressed = false),
                    child: SizedBox(
                      width: 44,
                      height: 52,
                      child: Align(
                        alignment: Alignment.centerRight,
                        child: Container(
                          width: 28,
                          height: 28,
                          decoration: BoxDecoration(
                            shape: BoxShape.circle,
                            color: _clearPressed
                                ? colors.pressed
                                : Colors.transparent,
                          ),
                          alignment: Alignment.center,
                          child: CustomPaint(
                            size: const Size(20, 20),
                            painter: _ClearGlyphPainter(
                              circleColor: colors.secondaryLabel.withValues(
                                alpha: 0.30,
                              ),
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

class _ClearGlyphPainter extends CustomPainter {
  const _ClearGlyphPainter({required this.circleColor});

  final Color circleColor;

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    canvas.drawCircle(center, size.width / 2, Paint()..color = circleColor);
    final crossPaint = Paint()
      ..color = Colors.white
      ..strokeWidth = 2
      ..strokeCap = StrokeCap.round;
    const r = 4.0;
    canvas.drawLine(
      Offset(center.dx - r, center.dy - r),
      Offset(center.dx + r, center.dy + r),
      crossPaint,
    );
    canvas.drawLine(
      Offset(center.dx + r, center.dy - r),
      Offset(center.dx - r, center.dy + r),
      crossPaint,
    );
  }

  @override
  bool shouldRepaint(covariant _ClearGlyphPainter oldDelegate) =>
      oldDelegate.circleColor != circleColor;
}

// ---------------------------------------------------------------------------
// 2. Date & Time Picker — 1:1 with `Ios27PickerExample.kt` + `WheelPicker.kt`
// ---------------------------------------------------------------------------

const _pickerMonths = <String>[
  'January',
  'February',
  'March',
  'April',
  'May',
  'June',
  'July',
  'August',
  'September',
  'October',
  'November',
  'December',
];

const _pickerShortMonths = <String>[
  'Jan',
  'Feb',
  'Mar',
  'Apr',
  'May',
  'Jun',
  'Jul',
  'Aug',
  'Sep',
  'Oct',
  'Nov',
  'Dec',
];

const _pickerWeekdays = <String>[
  'SUN',
  'MON',
  'TUE',
  'WED',
  'THU',
  'FRI',
  'SAT',
];

String _pickerMonthTitle(int year, int month) =>
    '${_pickerMonths[(month - 1).clamp(0, 11)]} $year';

String _pickerDateLabel(int year, int month, int day) =>
    '${_pickerShortMonths[(month - 1).clamp(0, 11)]} $day, $year';

String _pickerTimeLabel(int hour, int minute) =>
    '${hour.toString().padLeft(2, '0')}:${minute.toString().padLeft(2, '0')}';

int _daysInMonth(int year, int month) => DateTime(year, month + 1, 0).day;

List<int> _pickerMonthGrid(int year, int month) {
  // DateTime.weekday: Monday=1 .. Sunday=7 -> Sunday-first column index 0..6
  final firstWeekday = DateTime(year, month, 1).weekday % 7;
  final days = _daysInMonth(year, month);
  return [
    ...List<int>.filled(firstWeekday, 0),
    for (var d = 1; d <= days; d++) d,
  ];
}

/// 1-to-1 Flutter port of `Ios27PickerExample.kt` (`Type=Inline` &
/// `Type=Compact`) with refractive inline glass calendar, compact 3-row
/// accessory card, and anchored glass wheel popups for Year/Month and Time.
class Ios27PickerExample extends StatelessWidget {
  const Ios27PickerExample({
    super.key,
    required this.compact,
    required this.date,
    required this.time,
    required this.onDateChanged,
    required this.onTimeChanged,
  });

  final bool compact;
  final DateTime date;
  final TimeOfDay time;
  final ValueChanged<DateTime> onDateChanged;
  final ValueChanged<TimeOfDay> onTimeChanged;

  void _shiftMonth(int delta) {
    final total = date.year * 12 + (date.month - 1) + delta;
    final nextYear = total ~/ 12;
    final nextMonth = (total % 12) + 1;
    final clampedDay = date.day.clamp(1, _daysInMonth(nextYear, nextMonth));
    onDateChanged(DateTime(nextYear, nextMonth, clampedDay));
  }

  @override
  Widget build(BuildContext context) {
    final timeStr = _pickerTimeLabel(time.hour, time.minute);
    final dateStr = _pickerDateLabel(date.year, date.month, date.day);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        _PickerCalendarCard(
          compact: compact,
          year: date.year,
          month: date.month,
          selectedDay: date.day,
          timeLabel: timeStr,
          hour: time.hour,
          minute: time.minute,
          onSelectDay: (day) => onDateChanged(DateTime(date.year, date.month, day)),
          onPreviousMonth: () => _shiftMonth(-1),
          onNextMonth: () => _shiftMonth(1),
          onYearMonthChanged: (year, month) {
            final clampedDay = date.day.clamp(1, _daysInMonth(year, month));
            onDateChanged(DateTime(year, month, clampedDay));
          },
          onTimeChanged: (h, m) => onTimeChanged(TimeOfDay(hour: h, minute: m)),
        ),
        if (compact) ...[
          const SizedBox(height: Ios27Tokens.groupGap),
          _CompactAccessoryRows(
            dateLabel: dateStr,
            timeLabel: timeStr,
            year: date.year,
            month: date.month,
            hour: time.hour,
            minute: time.minute,
            onYearMonthChanged: (year, month) {
              final clampedDay = date.day.clamp(1, _daysInMonth(year, month));
              onDateChanged(DateTime(year, month, clampedDay));
            },
            onTimeChanged: (h, m) =>
                onTimeChanged(TimeOfDay(hour: h, minute: m)),
          ),
        ],
      ],
    );
  }
}

class _PickerCalendarCard extends StatelessWidget {
  const _PickerCalendarCard({
    required this.compact,
    required this.year,
    required this.month,
    required this.selectedDay,
    required this.timeLabel,
    required this.hour,
    required this.minute,
    required this.onSelectDay,
    required this.onPreviousMonth,
    required this.onNextMonth,
    required this.onYearMonthChanged,
    required this.onTimeChanged,
  });

  final bool compact;
  final int year;
  final int month;
  final int selectedDay;
  final String timeLabel;
  final int hour;
  final int minute;
  final ValueChanged<int> onSelectDay;
  final VoidCallback onPreviousMonth;
  final VoidCallback onNextMonth;
  final void Function(int year, int month) onYearMonthChanged;
  final void Function(int hour, int minute) onTimeChanged;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    final dark = colors.dark;
    final horizontal = compact ? 16.0 : 12.0;
    final frameRadius = compact ? Ios27Tokens.groupRadius : 13.0;
    final today = DateTime.now();
    final cells = _pickerMonthGrid(year, month);
    final weeks = <List<int>>[];
    for (var i = 0; i < cells.length; i += 7) {
      weeks.add(cells.sublist(i, (i + 7).clamp(0, cells.length)));
    }

    final content = Padding(
      padding: EdgeInsets.symmetric(horizontal: horizontal),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          // Header: Month Year disclosure + Previous/Next month chevrons (48dp)
          SizedBox(
            height: 48,
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                Expanded(
                  child: Padding(
                    padding: const EdgeInsets.only(bottom: 8),
                    child: _MonthYearPopupTrigger(
                      year: year,
                      month: month,
                      onConfirm: onYearMonthChanged,
                      targetBuilder: (context, open) => _Ios27PressButton(
                        borderRadius: BorderRadius.circular(10),
                        onTap: open,
                        child: Padding(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 2,
                            vertical: 2,
                          ),
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Flexible(
                                child: Text(
                                  _pickerMonthTitle(year, month),
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: Ios27Tokens.title2.copyWith(
                                    fontWeight: FontWeight.w600,
                                    color: colors.label,
                                  ),
                                ),
                              ),
                              const SizedBox(width: 4),
                              Icon(
                                Icons.chevron_right_rounded,
                                size: 20,
                                color: colors.accent,
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
                Semantics(
                  button: true,
                  label: '上个月',
                  child: _Ios27PressButton(
                    borderRadius: BorderRadius.circular(20),
                    onTap: onPreviousMonth,
                    child: SizedBox(
                      width: 42,
                      height: 40,
                      child: Center(
                        child: Icon(
                          Icons.chevron_left_rounded,
                          size: 24,
                          color: colors.label,
                        ),
                      ),
                    ),
                  ),
                ),
                Semantics(
                  button: true,
                  label: '下个月',
                  child: _Ios27PressButton(
                    borderRadius: BorderRadius.circular(20),
                    onTap: onNextMonth,
                    child: SizedBox(
                      width: 42,
                      height: 40,
                      child: Center(
                        child: Icon(
                          Icons.chevron_right_rounded,
                          size: 24,
                          color: colors.label,
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),

          // Weekdays row (32dp)
          SizedBox(
            height: 32,
            child: Row(
              children: [
                for (final weekday in _pickerWeekdays)
                  Expanded(
                    child: Text(
                      weekday,
                      textAlign: TextAlign.center,
                      style: Ios27Tokens.footnote.copyWith(
                        fontWeight: FontWeight.w600,
                        color: colors.secondaryLabel,
                      ),
                    ),
                  ),
              ],
            ),
          ),

          // Days grid (244dp)
          SizedBox(
            height: 244,
            child: Column(
              children: [
                for (final week in weeks)
                  Expanded(
                    child: Row(
                      children: [
                        for (final day in week)
                          Expanded(
                            child: Center(
                              child: day == 0
                                  ? const SizedBox.shrink()
                                  : _CalendarDayCell(
                                      day: day,
                                      selected: day == selectedDay,
                                      isToday:
                                          year == today.year &&
                                          month == today.month &&
                                          day == today.day,
                                      colors: colors,
                                      label: '$year 年 $month 月 $day 日',
                                      onTap: () => onSelectDay(day),
                                    ),
                            ),
                          ),
                        for (var pad = 0; pad < 7 - week.length; pad++)
                          const Expanded(child: SizedBox.shrink()),
                      ],
                    ),
                  ),
              ],
            ),
          ),

          // Separator + Bottom Time row (52dp)
          Container(
            height: Ios27Tokens.separatorHeight,
            color: colors.separator,
          ),
          SizedBox(
            height: 52,
            child: Row(
              children: [
                Expanded(
                  child: Text(
                    'Time',
                    style: Ios27Tokens.title3.copyWith(color: colors.label),
                  ),
                ),
                _TimePopupTrigger(
                  hour: hour,
                  minute: minute,
                  onConfirm: onTimeChanged,
                  targetBuilder: (context, open) => _PickerPillButton(
                    text: timeLabel,
                    width: 86,
                    onTap: open,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );

    if (compact) {
      return Material(
        color: colors.group,
        borderRadius: BorderRadius.circular(frameRadius),
        clipBehavior: Clip.antiAlias,
        child: content,
      );
    }

    // Inline variant: floating refractive LiquidGlass surface matching
    // `PickerCalendar(compact = false)` in `Ios27PickerExample.kt` L276-297.
    final glassStyle = LiquidGlassStyle(
      tint: dark
          ? const Color(0xFF121212).withValues(alpha: 0.42)
          : const Color(0xFFFAFAFA).withValues(alpha: 0.62),
      blur: dark ? 8.0 : 16.0,
      saturation: 1.5,
      brightness: dark ? 1.0 : 1.1,
      rim: 0.35,
    );
    return LiquidGlass(
      style: glassStyle,
      borderRadius: BorderRadius.circular(frameRadius),
      shadows: [
        BoxShadow(
          color: Colors.black.withValues(alpha: dark ? 0.32 : 0.16),
          blurRadius: 36,
          offset: const Offset(0, 8),
        ),
      ],
      child: Material(
        color: Colors.transparent,
        borderRadius: BorderRadius.circular(frameRadius),
        clipBehavior: Clip.antiAlias,
        child: content,
      ),
    );
  }
}

class _CalendarDayCell extends StatelessWidget {
  const _CalendarDayCell({
    required this.day,
    required this.selected,
    required this.isToday,
    required this.colors,
    required this.label,
    required this.onTap,
  });

  final int day;
  final bool selected;
  final bool isToday;
  final Ios27PageColors colors;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final todayFill = colors.dark
        ? colors.accent.withValues(alpha: 0.24)
        : const Color(0x337EB8E8);
    final fill = selected
        ? colors.label
        : (isToday ? todayFill : Colors.transparent);
    final textColor = selected
        ? colors.group
        : (isToday ? colors.accent : colors.label);

    return Semantics(
      label: label,
      selected: selected,
      button: true,
      child: _Ios27PressButton(
        borderRadius: BorderRadius.circular(19),
        onTap: () {
          HapticFeedback.selectionClick();
          onTap();
        },
        child: Container(
          width: 38,
          height: 38,
          decoration: BoxDecoration(color: fill, shape: BoxShape.circle),
          alignment: Alignment.center,
          child: Text(
            '$day',
            textAlign: TextAlign.center,
            style: Ios27Tokens.title2.copyWith(color: textColor),
          ),
        ),
      ),
    );
  }
}

class _CompactAccessoryRows extends StatelessWidget {
  const _CompactAccessoryRows({
    required this.dateLabel,
    required this.timeLabel,
    required this.year,
    required this.month,
    required this.hour,
    required this.minute,
    required this.onYearMonthChanged,
    required this.onTimeChanged,
  });

  final String dateLabel;
  final String timeLabel;
  final int year;
  final int month;
  final int hour;
  final int minute;
  final void Function(int year, int month) onYearMonthChanged;
  final void Function(int hour, int minute) onTimeChanged;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return Ios27ListSection(
      child: Ios27ListRows<int>(
        items: const [0, 1, 2],
        itemBuilder: (_, index, _) => SizedBox(
          height: 52,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Row(
              children: [
                Expanded(
                  child: Text(
                    'Title',
                    style: Ios27Tokens.title3.copyWith(color: colors.label),
                  ),
                ),
                if (index == 0 || index == 2)
                  _MonthYearPopupTrigger(
                    year: year,
                    month: month,
                    onConfirm: onYearMonthChanged,
                    targetBuilder: (context, open) => _PickerPillButton(
                      text: dateLabel,
                      width: 116,
                      onTap: open,
                    ),
                  ),
                if (index == 0) const SizedBox(width: 6),
                if (index == 0 || index == 1)
                  _TimePopupTrigger(
                    hour: hour,
                    minute: minute,
                    onConfirm: onTimeChanged,
                    targetBuilder: (context, open) => _PickerPillButton(
                      text: timeLabel,
                      width: 86,
                      onTap: open,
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

class _PickerPillButton extends StatelessWidget {
  const _PickerPillButton({
    required this.text,
    required this.width,
    required this.onTap,
  });

  final String text;
  final double width;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return Semantics(
      button: true,
      label: text,
      child: SizedBox(
        width: width,
        height: 34,
        child: Material(
          color: colors.pressed,
          shape: const StadiumBorder(),
          clipBehavior: Clip.antiAlias,
          child: InkWell(
            customBorder: const StadiumBorder(),
            splashColor: Colors.transparent,
            highlightColor: colors.label.withValues(alpha: 0.08),
            onTap: onTap,
            child: Center(
              child: Text(
                text,
                style: Ios27Tokens.body.copyWith(color: colors.label),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _Ios27PressButton extends StatelessWidget {
  const _Ios27PressButton({
    required this.borderRadius,
    required this.onTap,
    required this.child,
  });

  final BorderRadius borderRadius;
  final VoidCallback onTap;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return Material(
      color: Colors.transparent,
      borderRadius: borderRadius,
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        borderRadius: borderRadius,
        splashColor: Colors.transparent,
        highlightColor: colors.pressed,
        onTap: onTap,
        child: child,
      ),
    );
  }
}

class _MonthYearPopupTrigger extends StatelessWidget {
  const _MonthYearPopupTrigger({
    required this.year,
    required this.month,
    required this.onConfirm,
    required this.targetBuilder,
  });

  final int year;
  final int month;
  final void Function(int year, int month) onConfirm;
  final Widget Function(BuildContext context, VoidCallback open) targetBuilder;

  @override
  Widget build(BuildContext context) {
    return GlassPopupBox<(int, int)>(
      onResult: (result) {
        if (result != null) onConfirm(result.$1, result.$2);
      },
      targetBuilder: targetBuilder,
      popupBuilder: (context, dismiss) => _MonthYearWheelPopupCard(
        initialYear: year,
        initialMonth: month,
        onCancel: () => dismiss(null),
        onConfirm: (y, m) => dismiss((y, m)),
      ),
    );
  }
}

class _TimePopupTrigger extends StatelessWidget {
  const _TimePopupTrigger({
    required this.hour,
    required this.minute,
    required this.onConfirm,
    required this.targetBuilder,
  });

  final int hour;
  final int minute;
  final void Function(int hour, int minute) onConfirm;
  final Widget Function(BuildContext context, VoidCallback open) targetBuilder;

  @override
  Widget build(BuildContext context) {
    return GlassPopupBox<(int, int)>(
      onResult: (result) {
        if (result != null) onConfirm(result.$1, result.$2);
      },
      targetBuilder: targetBuilder,
      popupBuilder: (context, dismiss) => _TimeWheelPopupCard(
        initialHour: hour,
        initialMinute: minute,
        onCancel: () => dismiss(null),
        onConfirm: (h, m) => dismiss((h, m)),
      ),
    );
  }
}

class _MonthYearWheelPopupCard extends StatefulWidget {
  const _MonthYearWheelPopupCard({
    required this.initialYear,
    required this.initialMonth,
    required this.onCancel,
    required this.onConfirm,
  });

  final int initialYear;
  final int initialMonth;
  final VoidCallback onCancel;
  final void Function(int year, int month) onConfirm;

  @override
  State<_MonthYearWheelPopupCard> createState() =>
      _MonthYearWheelPopupCardState();
}

class _MonthYearWheelPopupCardState extends State<_MonthYearWheelPopupCard> {
  late int _year = widget.initialYear.clamp(1900, 2100);
  late int _month = widget.initialMonth.clamp(1, 12);

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return SizedBox(
      width: 280,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              '选择年月',
              style: Ios27Tokens.headline.copyWith(color: colors.label),
            ),
            const SizedBox(height: 8),
            SizedBox(
              height: 160,
              child: Row(
                children: [
                  Expanded(
                    child: _Ios27WheelColumn(
                      count: 201,
                      initialIndex: _year - 1900,
                      label: '年',
                      formatValue: (i) => '${1900 + i}',
                      onSelected: (i) => setState(() => _year = 1900 + i),
                    ),
                  ),
                  Expanded(
                    child: _Ios27WheelColumn(
                      count: 12,
                      initialIndex: _month - 1,
                      label: '月',
                      formatValue: (i) => '${i + 1}',
                      onSelected: (i) => setState(() => _month = i + 1),
                    ),
                  ),
                ],
              ),
            ),
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                TextButton(
                  onPressed: widget.onCancel,
                  child: Text('取消', style: TextStyle(color: colors.accent)),
                ),
                TextButton(
                  onPressed: () => widget.onConfirm(_year, _month),
                  child: Text('确定', style: TextStyle(color: colors.accent)),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _TimeWheelPopupCard extends StatefulWidget {
  const _TimeWheelPopupCard({
    required this.initialHour,
    required this.initialMinute,
    required this.onCancel,
    required this.onConfirm,
  });

  final int initialHour;
  final int initialMinute;
  final VoidCallback onCancel;
  final void Function(int hour, int minute) onConfirm;

  @override
  State<_TimeWheelPopupCard> createState() => _TimeWheelPopupCardState();
}

class _TimeWheelPopupCardState extends State<_TimeWheelPopupCard> {
  late int _hour = widget.initialHour.clamp(0, 23);
  late int _minute = widget.initialMinute.clamp(0, 59);

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return SizedBox(
      width: 280,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              '选择时间',
              style: Ios27Tokens.headline.copyWith(color: colors.label),
            ),
            const SizedBox(height: 8),
            SizedBox(
              height: 160,
              child: Row(
                children: [
                  Expanded(
                    child: _Ios27WheelColumn(
                      count: 24,
                      initialIndex: _hour,
                      label: '时',
                      formatValue: (i) => i.toString().padLeft(2, '0'),
                      onSelected: (i) => setState(() => _hour = i),
                    ),
                  ),
                  Expanded(
                    child: _Ios27WheelColumn(
                      count: 60,
                      initialIndex: _minute,
                      label: '分',
                      formatValue: (i) => i.toString().padLeft(2, '0'),
                      onSelected: (i) => setState(() => _minute = i),
                    ),
                  ),
                ],
              ),
            ),
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                TextButton(
                  onPressed: widget.onCancel,
                  child: Text('取消', style: TextStyle(color: colors.accent)),
                ),
                TextButton(
                  onPressed: () => widget.onConfirm(_hour, _minute),
                  child: Text('确定', style: TextStyle(color: colors.accent)),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

/// Vertical snapping wheel matching native `WheelPicker.kt`.
class _Ios27WheelColumn extends StatefulWidget {
  const _Ios27WheelColumn({
    required this.count,
    required this.initialIndex,
    required this.label,
    required this.formatValue,
    required this.onSelected,
  });

  final int count;
  final int initialIndex;
  final String label;
  final String Function(int index) formatValue;
  final ValueChanged<int> onSelected;

  @override
  State<_Ios27WheelColumn> createState() => _Ios27WheelColumnState();
}

class _Ios27WheelColumnState extends State<_Ios27WheelColumn> {
  late final FixedExtentScrollController _controller =
      FixedExtentScrollController(
        initialItem: widget.initialIndex.clamp(0, widget.count - 1),
      );
  late int _selected = widget.initialIndex.clamp(0, widget.count - 1);

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = Ios27PageTheme.of(context);
    return Row(
      children: [
        Expanded(
          child: ListWheelScrollView.useDelegate(
            controller: _controller,
            itemExtent: 40,
            perspective: 0.0025,
            diameterRatio: 1.6,
            physics: const FixedExtentScrollPhysics(),
            onSelectedItemChanged: (index) {
              setState(() => _selected = index);
              HapticFeedback.selectionClick();
              widget.onSelected(index);
            },
            childDelegate: ListWheelChildBuilderDelegate(
              childCount: widget.count,
              builder: (context, index) {
                final isSelected = index == _selected;
                return Center(
                  child: Text(
                    widget.formatValue(index),
                    style: TextStyle(
                      color: isSelected
                          ? colors.label
                          : colors.label.withValues(alpha: 0.30),
                      fontSize: isSelected ? 22 : 18,
                      fontWeight: isSelected
                          ? FontWeight.w700
                          : FontWeight.w400,
                    ),
                  ),
                );
              },
            ),
          ),
        ),
        if (widget.label.isNotEmpty)
          Padding(
            padding: const EdgeInsets.only(left: 2, right: 8),
            child: Text(
              widget.label,
              style: TextStyle(color: colors.label, fontSize: 14),
            ),
          ),
      ],
    );
  }
}
