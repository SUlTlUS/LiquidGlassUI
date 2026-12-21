package dev.liquidglass.coui

enum class CouiComponentCategory(val title: String) {
    ButtonsAndText("按钮与文本"),
    TogglesAndSelection("开关与选择"),
    SlidersAndStepper("滑块与步进器"),
    InputsAndSearch("输入与搜索"),
    NavigationAndBars("导航与工具栏"),
    Pickers("日期时间选择器"),
    ProgressAndFeedback("进度与反馈"),
    DialogsSheetsAndMenus("弹窗、面板与菜单"),
    Preferences("设置列表项"),
}

data class CouiNativeComponentInfo(
    val key: String,
    val category: CouiComponentCategory,
    val composableName: String,
    val suqi8Counterpart: String,
    val nativeClassName: String,
    val extractedSource: Boolean = true,
) {
    val sourcePath: String get() = nativeClassName.replace('.', '/') + ".java"
}

/** Complete registry of declarative `dev.liquidglass.coui` wrappers mapped to Settings 17.0.0 classes. */
object CouiNativeComponentRegistry {
    private fun item(
        key: String,
        category: CouiComponentCategory,
        composableName: String,
        suqi8Counterpart: String,
        nativeShortClass: String,
        extractedSource: Boolean = true,
    ) = CouiNativeComponentInfo(
        key = key,
        category = category,
        composableName = composableName,
        suqi8Counterpart = suqi8Counterpart,
        nativeClassName = "com.coui.appcompat.$nativeShortClass",
        extractedSource = extractedSource,
    )

    val entries: List<CouiNativeComponentInfo> = listOf(
        // Buttons & Text
        item("coui-button", CouiComponentCategory.ButtonsAndText, "CouiButton", "Button / TextButton", "button.COUIButton"),
        item("coui-loading-button", CouiComponentCategory.ButtonsAndText, "CouiLoadingButton", "LoadingButton", "button.COUILoadingButton"),
        item("coui-fab", CouiComponentCategory.ButtonsAndText, "CouiFloatingActionButton", "FloatingActionButton", "floatingactionbutton.COUIFloatingButton", extractedSource = false),
        item("coui-text", CouiComponentCategory.ButtonsAndText, "CouiText", "Text", "textview.COUITextView"),
        item("coui-marquee-text", CouiComponentCategory.ButtonsAndText, "CouiMarqueeText", "MarqueeText", "tips.COUIMarqueeTextView"),

        // Toggles & Selection
        item("coui-switch", CouiComponentCategory.TogglesAndSelection, "CouiSwitch", "Switch", "couiswitch.COUISwitch"),
        item("coui-checkbox", CouiComponentCategory.TogglesAndSelection, "CouiCheckbox", "Checkbox", "checkbox.COUICheckBox"),
        item("coui-chip", CouiComponentCategory.TogglesAndSelection, "CouiChip", "Chip", "chip.COUIChip"),
        item("coui-chip-group", CouiComponentCategory.TogglesAndSelection, "CouiChipGroup", "ChipGroup", "chip.COUIChipGroup"),
        item("coui-segment-button", CouiComponentCategory.TogglesAndSelection, "CouiSegmentButton", "SegmentButton", "segmentbutton.COUISegmentButtonLayout"),

        // Sliders & Stepper
        item("coui-slider", CouiComponentCategory.SlidersAndStepper, "CouiSlider", "Slider", "seekbar.COUISeekBar"),
        item("coui-section-slider", CouiComponentCategory.SlidersAndStepper, "CouiSectionSlider", "Slider (sections)", "seekbar.COUISectionSeekBar"),
        item("coui-intent-slider", CouiComponentCategory.SlidersAndStepper, "CouiIntentSlider", "IntentSlider", "seekbar.COUIIntentSeekBar"),
        item("coui-vertical-slider", CouiComponentCategory.SlidersAndStepper, "CouiVerticalSlider", "VerticalSlider", "seekbar.COUIVerticalSeekBar"),
        item("coui-stepper", CouiComponentCategory.SlidersAndStepper, "CouiStepper", "Stepper", "stepper.COUIStepperView"),

        // Inputs & Search
        item("coui-text-field", CouiComponentCategory.InputsAndSearch, "CouiTextField", "TextField", "edittext.COUIEditText"),
        item("coui-input-view", CouiComponentCategory.InputsAndSearch, "CouiInputView", "InputView", "edittext.COUIInputView"),
        item("coui-card-single-input", CouiComponentCategory.InputsAndSearch, "CouiInputView(cardStyle=true)", "InputView (card)", "edittext.COUICardSingleInputView"),
        item("coui-card-multi-input", CouiComponentCategory.InputsAndSearch, "CouiInputView(multiLine=true)", "InputView (multiline)", "edittext.COUICardMultiInputView"),
        item("coui-code-input", CouiComponentCategory.InputsAndSearch, "CouiCodeInput", "CodeTextField", "edittext.COUICodeInputView"),
        item("coui-search-bar", CouiComponentCategory.InputsAndSearch, "CouiSearchBar", "SearchBar", "searchview.COUISearchBar"),

        // Navigation & Bars
        item("coui-toolbar", CouiComponentCategory.NavigationAndBars, "CouiToolbar", "TopAppBar", "toolbar.COUIToolbar"),
        item("coui-floating-nav", CouiComponentCategory.NavigationAndBars, "CouiFloatingNavigationBar", "FloatingNavigationBar", "bottomfloatingnavigationbar.COUIBottomFloatingNavigationBar"),
        item("coui-floating-accessory-nav", CouiComponentCategory.NavigationAndBars, "CouiFloatingAccessoryNavigationBar", "FloatingAccessoryNavigationBar", "bottomfloatingaccessorynavigationbar.COUIBottomFloatingAccessoryNavigationBar"),
        item("coui-nav-bar", CouiComponentCategory.NavigationAndBars, "CouiNavigationBar", "NavigationBar", "bottomnavigation.COUINavigationView"),
        item("coui-floating-toolbar", CouiComponentCategory.NavigationAndBars, "CouiFloatingToolbar", "FloatingToolbar", "bottomfloatingtoolbar.COUIBottomFloatingToolbar"),
        item("coui-floating-edit-toolbar", CouiComponentCategory.NavigationAndBars, "CouiFloatingEditToolbar", "FloatingEditToolbar", "bottomfloatingedittoolbar.COUIBottomFloatingEditToolbar"),
        item("coui-tab-row", CouiComponentCategory.NavigationAndBars, "CouiTabRow", "TabRow", "tablayout.COUITabLayout"),

        // Pickers
        item("coui-number-picker", CouiComponentCategory.Pickers, "CouiNumberPicker", "NumberPicker", "picker.COUINumberPicker"),
        item("coui-date-picker", CouiComponentCategory.Pickers, "CouiDatePicker", "DatePicker", "picker.COUIDatePicker"),
        item("coui-lunar-date-picker", CouiComponentCategory.Pickers, "CouiLunarDatePicker", "LunarDatePicker", "picker.COUILunarDatePicker"),
        item("coui-time-picker", CouiComponentCategory.Pickers, "CouiTimePicker", "TimePicker", "picker.COUITimePicker"),
        item("coui-time-limit-picker", CouiComponentCategory.Pickers, "CouiTimeLimitPicker", "TimePicker (limit)", "picker.COUITimeLimitPicker"),

        // Progress & Feedback
        item("coui-horizontal-progress", CouiComponentCategory.ProgressAndFeedback, "CouiHorizontalProgressBar", "LinearProgressIndicator", "progressbar.COUIHorizontalProgressBar"),
        item("coui-circular-progress", CouiComponentCategory.ProgressAndFeedback, "CouiCircularProgressBar", "CircularProgressIndicator", "progressbar.COUICircularProgressBar"),
        item("coui-loading-view", CouiComponentCategory.ProgressAndFeedback, "CouiLoadingView", "InfiniteProgressIndicator", "progressbar.COUILoadingView"),
        item("coui-comp-progress", CouiComponentCategory.ProgressAndFeedback, "CouiCompProgressIndicator", "CompProgressIndicator", "progressbar.COUICompProgressIndicator"),
        item("coui-install-load-progress", CouiComponentCategory.ProgressAndFeedback, "CouiInstallLoadProgress", "InstallLoadProgress", "progressbar.COUIInstallLoadProgress"),
        item("coui-hint-red-dot", CouiComponentCategory.ProgressAndFeedback, "CouiHintRedDot", "Badge", "reddot.COUIHintRedDot"),
        item("coui-card-view", CouiComponentCategory.ProgressAndFeedback, "CouiCardView", "Card", "cardview.COUICardView"),
        item("coui-snackbar", CouiComponentCategory.ProgressAndFeedback, "CouiNativeFeedback.showSnackbar", "Snackbar", "snackbar.COUISnackBar"),
        item("coui-notification-snackbar", CouiComponentCategory.ProgressAndFeedback, "CouiNativeFeedback.showNotificationSnackbar", "NotificationSnackbar", "snackbar.COUINotificationSnackBar"),
        item("coui-tooltips", CouiComponentCategory.ProgressAndFeedback, "CouiNativeFeedback.showTooltip", "Tooltip", "tooltips.COUIToolTips"),

        // Dialogs, Sheets & Menus
        item("coui-alert-dialog", CouiComponentCategory.DialogsSheetsAndMenus, "CouiAlertDialog", "OverlayDialog / WindowDialog", "dialog.COUIAlertDialogBuilder"),
        item("coui-security-dialog", CouiComponentCategory.DialogsSheetsAndMenus, "CouiSecurityDialog", "OverlaySecurityDialog", "dialog.COUISecurityAlertDialogBuilder"),
        item("coui-guide-dialog", CouiComponentCategory.DialogsSheetsAndMenus, "CouiGuideDialog", "GuideDialog (Blur)", "dialog.COUIGuideDialogBuilder"),
        item("coui-rotating-dialog", CouiComponentCategory.DialogsSheetsAndMenus, "CouiRotatingDialog", "LoadingDialog (Blur)", "dialog.COUIRotatingDialogBuilder"),
        item("coui-bottom-sheet", CouiComponentCategory.DialogsSheetsAndMenus, "CouiBottomSheet", "OverlayBottomSheet / WindowBottomSheet", "panel.COUIBottomSheetDialog"),
        item("coui-list-bottom-sheet", CouiComponentCategory.DialogsSheetsAndMenus, "CouiListBottomSheet", "OverlayBottomSheet + List", "panel.COUIListBottomSheetDialog"),
        item("coui-popup-menu", CouiComponentCategory.DialogsSheetsAndMenus, "CouiPopupMenu", "OverlayDropdownMenu / WindowDropdownMenu", "poplist.COUIPopupMenu"),
        item("coui-popup-list-window", CouiComponentCategory.DialogsSheetsAndMenus, "CouiPopupListWindow", "OverlayListPopup / WindowListPopup", "poplist.COUIPopupListWindow"),
        item("coui-context-menu", CouiComponentCategory.DialogsSheetsAndMenus, "CouiContextMenu", "ContextMenu (Blur)", "poplist.COUIContextMenu"),
        item("coui-click-select-menu", CouiComponentCategory.DialogsSheetsAndMenus, "CouiClickSelectMenu", "ClickSelectMenu (Blur)", "poplist.COUIClickSelectMenu"),
        item("coui-isolated-popup-list", CouiComponentCategory.DialogsSheetsAndMenus, "CouiIsolatedPopupListWindow", "IsolatedListPopup (Blur)", "poplist.COUIIsolatedPopupListWindow"),
        item("coui-rotating-popup-list", CouiComponentCategory.DialogsSheetsAndMenus, "CouiRotatingPopupListWindow", "RotatingListPopup (Blur)", "poplist.COUIRotatingPopupListWindow"),

        // Preferences
        item("coui-pref-category", CouiComponentCategory.Preferences, "CouiPreferenceCategory", "PreferenceCategory", "preference.COUIPreferenceCategory"),
        item("coui-pref", CouiComponentCategory.Preferences, "CouiPreference", "BasicComponent", "preference.COUIPreference"),
        item("coui-pref-jump", CouiComponentCategory.Preferences, "CouiJumpPreference", "ArrowPreference", "preference.COUIJumpPreference"),
        item("coui-pref-switch", CouiComponentCategory.Preferences, "CouiSwitchPreference", "SwitchPreference", "preference.COUISwitchPreference"),
        item("coui-pref-switch-loading", CouiComponentCategory.Preferences, "CouiSwitchLoadingPreference", "SwitchLoadingPreference", "preference.COUISwitchLoadingPreference"),
        item("coui-pref-switch-divider", CouiComponentCategory.Preferences, "CouiSwitchWithDividerPreference", "SwitchWithDividerPreference", "preference.COUISwitchWithDividerPreference"),
        item("coui-pref-checkbox", CouiComponentCategory.Preferences, "CouiCheckboxPreference", "CheckboxPreference", "preference.COUICheckBoxPreference"),
        item("coui-pref-mark", CouiComponentCategory.Preferences, "CouiMarkPreference", "MarkPreference", "preference.COUIMarkPreference"),
        item("coui-pref-stepper", CouiComponentCategory.Preferences, "CouiStepperPreference", "StepperPreference", "preference.COUIStepperPreference"),
        item("coui-pref-button", CouiComponentCategory.Preferences, "CouiButtonPreference", "ButtonPreference", "preference.COUIButtonPreference"),
        item("coui-pref-input", CouiComponentCategory.Preferences, "CouiInputPreference", "InputPreference", "preference.COUIInputPreference"),
        item("coui-pref-list", CouiComponentCategory.Preferences, "CouiListPreference", "ListPreference", "preference.COUIListPreference"),
        item("coui-pref-multi-list", CouiComponentCategory.Preferences, "CouiMultiSelectListPreference", "MultiSelectListPreference", "preference.COUIMultiSelectListPreference"),
        item("coui-pref-menu", CouiComponentCategory.Preferences, "CouiMenuPreference", "MenuPreference (Blur)", "preference.COUIMenuPreference"),
    )

    fun byCategory(category: CouiComponentCategory): List<CouiNativeComponentInfo> =
        entries.filter { it.category == category }

    fun find(key: String): CouiNativeComponentInfo? = entries.firstOrNull { it.key == key }
}
