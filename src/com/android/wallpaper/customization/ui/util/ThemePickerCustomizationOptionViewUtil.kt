/*
 * Copyright (C) 2024 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.wallpaper.customization.ui.util

import android.content.Context
import android.content.res.Configuration
import android.content.pm.PackageManager
import android.hardware.fingerprint.FingerprintManager
import android.os.Build
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewStub
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import com.android.customization.picker.mode.shared.util.DarkModeLifecycleUtil
import com.android.themepicker.R
import com.android.wallpaper.config.BaseFlags
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerHomeCustomizationOption.APP_ICONS
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerHomeCustomizationOption.COLORS
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerHomeCustomizationOption.COLOR_CONTRAST
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerHomeCustomizationOption.GRID
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerHomeCustomizationOption.FONT as HOME_FONT
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerHomeCustomizationOption.PACK_THEME
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerHomeCustomizationOption.SCREEN_SAVER
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerLockCustomizationOption.CLOCK
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerLockCustomizationOption.LOCK_SCREEN_NOTIFICATIONS
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerLockCustomizationOption.MORE_LOCK_SCREEN_SETTINGS
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerLockCustomizationOption.SHORTCUTS
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerLockCustomizationOption.UDFPS_ANIMATION
import com.android.wallpaper.customization.ui.util.ThemePickerCustomizationOptionUtil.ThemePickerLockCustomizationOption.UDFPS_ICON
import com.android.wallpaper.customization.ui.viewmodel.ThemePickerCustomizationOptionsData
import com.android.wallpaper.model.Screen
import com.android.wallpaper.model.Screen.HOME_SCREEN
import com.android.wallpaper.model.Screen.LOCK_SCREEN
import com.android.wallpaper.picker.customization.ui.util.CustomizationOptionUtil
import com.android.wallpaper.picker.customization.ui.util.CustomizationOptionViewUtil
import com.android.wallpaper.picker.customization.ui.util.DefaultCustomizationOptionViewUtil
import com.android.wallpaper.picker.customization.ui.viewmodel.CustomizationOptionsData
import com.android.customization.picker.udfps.UdfpsAnimationScreen
import com.android.customization.picker.udfps.UdfpsIconScreen
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

@ActivityScoped
class ThemePickerCustomizationOptionViewUtil
@Inject
constructor(
    private val defaultCustomizationOptionViewUtil: DefaultCustomizationOptionViewUtil,
    @ActivityContext private val context: Context,
) : CustomizationOptionViewUtil {

    // Instantiate DarkModeLifecycleUtil for it to observe lifecycle and update DarkModeRepository
    @Inject lateinit var darkModeLifecycleUtil: DarkModeLifecycleUtil

    private val buttonAccessibilityDelegate =
        object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(
                host: View,
                info: AccessibilityNodeInfo,
            ) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                AccessibilityNodeInfoCompat.wrap(info).setRoleDescription("button")
            }
        }

    private fun View.asOptionButton(): View {
        accessibilityDelegate = buttonAccessibilityDelegate
        contentDescription = findViewById<TextView>(R.id.option_entry_title)?.text
        return this
    }

    override fun getOptionEntries(
        customizationOptionsData: CustomizationOptionsData,
        screen: Screen,
        optionContainer: LinearLayout,
        layoutInflater: LayoutInflater,
    ): List<Pair<CustomizationOptionUtil.CustomizationOption, View>> {
        customizationOptionsData as ThemePickerCustomizationOptionsData
        val isKeyguardQuickAffordanceEnabled =
            BaseFlags.get(context).isKeyguardQuickAffordanceEnabled(optionContainer.context)
        val showPackEntry =
            Settings.Secure.getInt(
                context.contentResolver,
                Settings.Secure.PACK_THEME_FEATURE_ENABLED,
                /* def= */ 0,
            ) == 1
        val defaultOptionEntries =
            defaultCustomizationOptionViewUtil.getOptionEntries(
                customizationOptionsData = customizationOptionsData,
                screen = screen,
                optionContainer = optionContainer,
                layoutInflater = layoutInflater,
            )
        return when (screen) {
            LOCK_SCREEN ->
                buildList {
                    addAll(defaultOptionEntries)
                    if (BaseFlags.get(context).isPackThemeEnabled() && showPackEntry) {
                        add(
                            PACK_THEME to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_pack_theme,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    add(
                        CLOCK to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_clock,
                                optionContainer,
                                false,
                            ).asOptionButton()
                    )
                    if (isKeyguardQuickAffordanceEnabled) {
                        add(
                            SHORTCUTS to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_keyguard_quick_affordance,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    if (isUdfpsAnimationAvailable(optionContainer.context)) {
                        add(
                            UDFPS_ANIMATION to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_udfps_animation,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    if (isUdfpsIconAvailable(optionContainer.context)) {
                        add(
                            UDFPS_ICON to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_udfps_icon,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    add(
                        LOCK_SCREEN_NOTIFICATIONS to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_lock_screen_notifications,
                                optionContainer,
                                false,
                            ).asOptionButton()
                    )
                    add(
                        MORE_LOCK_SCREEN_SETTINGS to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_more_lock_settings,
                                optionContainer,
                                false,
                            ).asOptionButton()
                    )
                }
            HOME_SCREEN ->
                buildList {
                    addAll(defaultOptionEntries)
                    if (BaseFlags.get(context).shouldShowDesktopUi(optionContainer.context)) {
                        add(
                            SCREEN_SAVER to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_screen_saver,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    if (BaseFlags.get(context).isPackThemeEnabled() && showPackEntry) {
                        add(
                            PACK_THEME to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_pack_theme,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    if (customizationOptionsData.isColorCustomizationAvailable) {
                        add(
                            COLORS to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_colors,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    add(
                        COLOR_CONTRAST to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_color_contrast,
                                optionContainer,
                                false,
                            ).asOptionButton()
                    )
                    if (customizationOptionsData.isFontCustomizationAvailable) {
                        add(
                            HOME_FONT to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_font,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                    if (
                        customizationOptionsData.isIconStyleAvailable ||
                            customizationOptionsData.isShapeAvailable
                    )
                        add(
                            APP_ICONS to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_app_icons,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    if (customizationOptionsData.isGridCustomizationAvailable) {
                        add(
                            GRID to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_grid,
                                    optionContainer,
                                    false,
                                ).asOptionButton()
                        )
                    }
                }
        }
    }

    override fun initFloatingSheet(
        customizationOptionsData: CustomizationOptionsData,
        bottomSheetContainer: FrameLayout,
        layoutInflater: LayoutInflater,
    ): Map<CustomizationOptionUtil.CustomizationOption, View> {
        customizationOptionsData as ThemePickerCustomizationOptionsData
        val map =
            defaultCustomizationOptionViewUtil.initFloatingSheet(
                customizationOptionsData = customizationOptionsData,
                bottomSheetContainer = bottomSheetContainer,
                layoutInflater = layoutInflater,
            )
        val isComposeRefactorEnabled = BaseFlags.get(context).isComposeRefactorEnabled()
        val isColorPickerUpdateEnabled = BaseFlags.get(context).isColorPickerUpdateEnabled()
        val isColorPickerComposeEnabled = BaseFlags.get(context).isColorPickerComposeEnabled()
        val isDesktopUi: Boolean = BaseFlags.get(context).shouldShowDesktopUi(context)
        val isKeyguardQuickAffordanceEnabled =
            BaseFlags.get(context).isKeyguardQuickAffordanceEnabled(bottomSheetContainer.context)
        return buildMap {
            putAll(map)

            put(
                CLOCK,
                inflateFloatingSheet(CLOCK, bottomSheetContainer, layoutInflater).also {
                    bottomSheetContainer.addView(it)
                    val clockColorContentStub: ViewStub =
                        it.requireViewById(R.id.clock_color_content_stub)
                    clockColorContentStub.layoutResource =
                        if (isDesktopUi) {
                            R.layout.floating_sheet_clock_color_desktop_content
                        } else {
                            R.layout.floating_sheet_clock_color_content
                        }
                    clockColorContentStub.inflate()
                },
            )
            if (isKeyguardQuickAffordanceEnabled) {
                put(
                    SHORTCUTS,
                    if (isComposeRefactorEnabled) {
                            ComposeView(context)
                        } else {
                            inflateFloatingSheet(SHORTCUTS, bottomSheetContainer, layoutInflater)
                        }
                        .also { bottomSheetContainer.addView(it) },
                )
            }
            if (isUdfpsAnimationAvailable(bottomSheetContainer.context)) {
                put(
                    UDFPS_ANIMATION,
                    ComposeView(context).apply {
                        setContent {
                            UdfpsWithDynamicTheme { UdfpsAnimationScreen() }
                        }
                    }
                        .also { bottomSheetContainer.addView(it) },
                )
            }
            if (isUdfpsIconAvailable(bottomSheetContainer.context)) {
                put(
                    UDFPS_ICON,
                    ComposeView(context).apply {
                        setContent {
                            UdfpsWithDynamicTheme { UdfpsIconScreen() }
                        }
                    }
                        .also { bottomSheetContainer.addView(it) },
                )
            }

            put(
                COLORS,
                if (isColorPickerUpdateEnabled && isColorPickerComposeEnabled) {
                        ComposeView(context)
                    } else {
                        inflateFloatingSheet(COLORS, bottomSheetContainer, layoutInflater)
                    }
                    .also { bottomSheetContainer.addView(it) },
            )
            put(
                APP_ICONS,
                inflateFloatingSheet(APP_ICONS, bottomSheetContainer, layoutInflater).also {
                    bottomSheetContainer.addView(it)
                },
            )
            if (customizationOptionsData.isGridCustomizationAvailable) {
                put(
                    GRID,
                    inflateFloatingSheet(GRID, bottomSheetContainer, layoutInflater).also {
                        bottomSheetContainer.addView(it)
                    },
                )
            }
        }
    }

    override fun createClockPreviewAndAddToParent(
        parentView: ViewGroup,
        layoutInflater: LayoutInflater,
    ): View? {
        val clockHostView = layoutInflater.inflate(R.layout.clock_host_view, parentView, false)
        parentView.addView(clockHostView)
        return clockHostView
    }

    private fun inflateFloatingSheet(
        option: CustomizationOptionUtil.CustomizationOption,
        bottomSheetContainer: FrameLayout,
        layoutInflater: LayoutInflater,
    ): View =
        when (option) {
            CLOCK -> R.layout.floating_sheet_clock
            SHORTCUTS -> R.layout.floating_sheet_shortcut
            COLORS -> R.layout.floating_sheet_colors
            APP_ICONS -> R.layout.floating_sheet_app_icon
            GRID -> R.layout.floating_sheet_grid
            else ->
                throw IllegalStateException(
                    "Customization option $option does not have a bottom sheet view"
                )
        }.let { layoutInflater.inflate(it, bottomSheetContainer, false) }

    private fun isUdfpsAvailable(context: Context): Boolean {
        return try {
            val array =
                context.resources.getIntArray(com.android.internal.R.array.config_udfps_sensor_props)
            if (array.isNotEmpty()) {
                true
            } else {
                val hasFingerprint =
                    context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
                if (hasFingerprint) {
                    try {
                        val fingerprintManager =
                            context.getSystemService(Context.FINGERPRINT_SERVICE)
                                as FingerprintManager
                        fingerprintManager.getSensorPropertiesInternal()
                            .any { it.isAnyUdfpsType() }
                    } catch (e: Exception) {
                        false
                    }
                } else {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun isUdfpsAnimationAvailable(context: Context): Boolean {
        return try {
            context.resources.getBoolean(R.bool.config_show_udfps_animation_customization) &&
                isUdfpsAvailable(context)
        } catch (e: Exception) {
            false
        }
    }

    private fun isUdfpsIconAvailable(context: Context): Boolean {
        return try {
            context.resources.getBoolean(R.bool.config_show_udfps_icon_customization) &&
                isUdfpsAvailable(context)
        } catch (e: Exception) {
            false
        }
    }
}

@Composable
private fun UdfpsWithDynamicTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val uiMode =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    val isDark = uiMode == Configuration.UI_MODE_NIGHT_YES
    val colorScheme =
        remember(context, isDark) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isDark) dynamicDarkColorScheme(context)
                else dynamicLightColorScheme(context)
            } else {
                if (isDark) darkColorScheme() else lightColorScheme()
            }
        }
    MaterialTheme(colorScheme = colorScheme) {
        content()
    }
}
