/*
 * SPDX-FileCopyrightText: Neoteric OS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.customization.picker.font.ui

import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.customization.model.font.FontOption
import com.android.customization.picker.font.ui.viewmodel.FontPickerViewModel
import com.android.themepicker.R
import com.android.wallpaper.R as WallpaperR
import dagger.hilt.android.AndroidEntryPoint
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/** Previews headline and body faces on sample system UI, then applies the choice. */
@AndroidEntryPoint(ComponentActivity::class)
class FontPickerActivity : Hilt_FontPickerActivity() {

    @Inject lateinit var viewModelFactory: FontPickerViewModel.Factory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this, viewModelFactory)[FontPickerViewModel::class.java]
        setContent {
            val context = LocalContext.current
            val isDark = isSystemInDarkTheme()
            val colorScheme =
                remember(isDark) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (isDark) dynamicDarkColorScheme(context)
                        else dynamicLightColorScheme(context)
                    } else {
                        if (isDark) darkColorScheme() else lightColorScheme()
                    }
                }
            MaterialTheme(colorScheme = colorScheme) {
                FontPickerScreen(viewModel = viewModel, onDone = ::finish)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FontPickerScreen(viewModel: FontPickerViewModel, onDone: () -> Unit) {
    val options by viewModel.fontOptions.collectAsStateWithLifecycle()
    val selected by viewModel.selectedOption.collectAsStateWithLifecycle()
    val applyVisible by viewModel.isApplyVisible.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.preview_name_font)) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            painter = painterResource(WallpaperR.drawable.ic_nav_back_24dp),
                            contentDescription =
                                stringResource(WallpaperR.string.bottom_action_bar_back),
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            if (viewModel.applySelected()) onDone()
                        },
                        enabled = applyVisible,
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Text(stringResource(R.string.apply_theme_btn))
                    }
                },
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                selected?.let { option ->
                    Crossfade(targetState = option.packageName) {
                        val shown =
                            options.firstOrNull { font -> font.packageName == it } ?: option
                        FontSpecimen(shown)
                    }
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().selectableGroup(),
            ) {
                items(options, key = { it.packageName ?: "" }) { option ->
                    FontTile(
                        option = option,
                        selected = option.packageName == selected?.packageName,
                        onClick = { viewModel.selectFont(option) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FontSpecimen(option: FontOption) {
    val context = LocalContext.current
    val headline =
        remember(option.headlineFont) {
            option.headlineFont?.let { FontFamily(Typeface(it)) } ?: FontFamily.Default
        }
    val body =
        remember(option.bodyFont) {
            option.bodyFont?.let { FontFamily(Typeface(it)) } ?: FontFamily.Default
        }
    val now = remember { Date() }
    val time =
        remember(now) {
            DateFormat.format(if (DateFormat.is24HourFormat(context)) "H:mm" else "h:mm", now)
                .toString()
        }
    val date =
        remember(now) {
            DateFormat.format(
                    DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEMMMMd"),
                    now,
                )
                .toString()
        }
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .wrapContentWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = time,
            style = type.displayLarge.copy(fontFamily = headline),
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Text(
            text = date,
            style = type.titleMedium.copy(fontFamily = body),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(32.dp))
        Text(
            text = stringResource(R.string.font_preview_headline),
            style = type.headlineMedium.copy(fontFamily = headline),
            color = colors.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.font_preview_body),
            style = type.bodyLarge.copy(fontFamily = body),
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.font_preview_notification_title).take(1),
                            style = type.titleMedium.copy(fontFamily = headline),
                            color = colors.onPrimaryContainer,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.font_preview_notification_app),
                        style = type.labelMedium.copy(fontFamily = body),
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.font_preview_notification_title),
                        style = type.titleMedium.copy(fontFamily = headline),
                        color = colors.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.font_preview_notification_text),
                        style = type.bodyMedium.copy(fontFamily = body),
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun FontTile(option: FontOption, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container by
        animateColorAsState(
            if (selected) colors.primaryContainer else colors.surfaceContainerHigh
        )
    val fontFamily =
        remember(option.headlineFont) {
            option.headlineFont?.let { FontFamily(Typeface(it)) } ?: FontFamily.Default
        }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier.width(80.dp)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Surface(
            shape = if (selected) RoundedCornerShape(24.dp) else RoundedCornerShape(16.dp),
            color = container,
            border = if (selected) BorderStroke(2.dp, colors.primary) else null,
            modifier = Modifier.size(80.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.font_component_option_thumbnail),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = fontFamily),
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = option.title,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
