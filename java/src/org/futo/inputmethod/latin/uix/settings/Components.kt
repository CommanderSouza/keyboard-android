package org.futo.inputmethod.latin.uix.settings

import local.escale.theme.rounded
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.getSettingBlocking
import org.futo.inputmethod.latin.uix.theme.Typography
import kotlin.math.pow

@Composable
fun ScreenTitle(title: String, showBack: Boolean = false, navController: NavHostController? = LocalNavController.current ?: rememberNavController()) {
    val rowModifier = if(showBack) {
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Navigate back") {
                navController!!.navigateUp()
            }
    } else {
        Modifier.fillMaxWidth()
    }
    Row(modifier = rowModifier) {
        Spacer(modifier = Modifier.width(16.dp))

        if(showBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.align(CenterVertically))
            Spacer(modifier = Modifier.width(18.dp))
        }
        if(showBack) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier
                .align(CenterVertically)
                .padding(0.dp, 16.dp))
        } else {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
fun ScreenTitleWithIcon(title: String, painter: Painter) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.width(16.dp))

        Icon(painter, contentDescription = null, modifier = Modifier.align(CenterVertically))
        Spacer(modifier = Modifier.width(18.dp))
        Text(title, style = Typography.Heading.Medium, modifier = Modifier
            .align(CenterVertically)
            .padding(0.dp, 16.dp))
    }
}

/** Whether the rows are inside a [SettingsGroup], which gives them their margins. */
private val LocalInGroup = compositionLocalOf { false }

/** Rows that belong together, drawn as one card as in Escale's settings. */
@Composable
fun SettingsGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalInGroup provides true) {
        Column(
            modifier.padding(horizontal = 12.dp).clip(MaterialTheme.shapes.medium),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content
        )
    }
}

/** The space between two groups without a title. */
@Composable
fun SettingsGap() = Spacer(Modifier.height(12.dp))

@Composable
private fun Modifier.settingCard(): Modifier = if(LocalInGroup.current) {
    clip(MaterialTheme.shapes.extraSmall)
} else {
    padding(horizontal = 12.dp, vertical = 1.dp).clip(MaterialTheme.shapes.small)
}.background(MaterialTheme.colorScheme.surfaceBright)

@Composable
@Preview
fun Tip(text: String = "This is an example tip") {
    Text(
        text,
        modifier = Modifier.settingCard().fillMaxWidth().padding(16.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun SpacedColumn(gap: Dp, modifier: Modifier = Modifier, horizontalAlignment: Alignment.Horizontal = Alignment.Start, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap), horizontalAlignment = horizontalAlignment) {
        content()
    }
}


@Composable
fun SettingItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    disabled: Boolean = false,
    subcontent: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
    onSubmenuNavigate: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val textColor = when(LocalContentColor.current) {
        MaterialTheme.colorScheme.onPrimary,
        MaterialTheme.colorScheme.onSecondary,
        MaterialTheme.colorScheme.onTertiary -> LocalContentColor.current

        else -> MaterialTheme.colorScheme.onSurface
    }

    val subTextColor = when(textColor) {
        MaterialTheme.colorScheme.onPrimary,
        MaterialTheme.colorScheme.onSecondary,
        MaterialTheme.colorScheme.onTertiary -> textColor.copy(alpha = 0.6f)

        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    // On a coloured surface the row keeps that colour; anywhere else it is a card, as in Escale's settings.
    val card = if(textColor == MaterialTheme.colorScheme.onSurface) {
        Modifier.settingCard()
    } else Modifier

    Row(
        modifier = modifier
            .then(card)
            .fillMaxWidth()
            .defaultMinSize(0.dp, if(compact) { 48.dp } else { 56.dp })
            .let {
                if(onClick != null && onSubmenuNavigate == null) {
                    it.clickable(enabled = !disabled, onClick = {
                        if (!disabled) {
                            onClick()
                        }
                    })
                } else if(onSubmenuNavigate != null) {
                    it.clickable(enabled = !disabled, onClick = {
                        if (!disabled) {
                            onSubmenuNavigate()
                        }
                    })
                } else {
                    it
                }
            }
            .height(intrinsicSize = IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1.0f).fillMaxHeight().padding(0.dp, 8.dp)) {
            Spacer(Modifier.width(16.dp))

            if (icon != null) {
                Box(Modifier.widthIn(min = 24.dp).align(Alignment.CenterVertically), contentAlignment = Alignment.Center) {
                    icon()
                }
                Spacer(Modifier.width(16.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .alpha(
                        if (disabled) {
                            0.5f
                        } else {
                            1.0f
                        }
                    )
            ) {
                Column {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor,
                        modifier = Modifier.heightIn(min = 24.dp)
                    )

                    if (subtitle != null) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = subTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (subcontent != null) {
                        subcontent()
                    }
                }
            }
            if(onSubmenuNavigate != null) { Spacer(Modifier.width(8.dp)) }
        }

        if(onSubmenuNavigate != null) {
            VerticalDivider(
                Modifier.height(32.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        } else {
            Spacer(Modifier.width(8.dp))
        }

        Row(Modifier.let {
            if(onSubmenuNavigate != null && onClick != null) {
                it.clickable(enabled = !disabled, onClick = {
                    if(!disabled) {
                        onClick()
                    }
                })
            } else {
                it
            }
        }.fillMaxHeight()) {
            if(onSubmenuNavigate != null) { Spacer(Modifier.width(8.dp)) }
            Box(modifier = Modifier.align(Alignment.CenterVertically), contentAlignment = Alignment.Center) {
                content()
            }

            Spacer(Modifier.width(16.dp))
        }
    }
}

@Composable
fun SettingToggleRaw(
    title: String,
    enabled: Boolean,
    setValue: (Boolean) -> Unit,
    subtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
    compact: Boolean = false,
) {
    SettingItem(
        title = title,
        subtitle = subtitle,
        onClick = {
            if (!disabled) {
                setValue(!enabled)
            }
        },
        icon = icon,
        modifier = Modifier.let {
            if(onSubmenuNavigate == null) {
                it.clearAndSetSemantics {
                    this.text = AnnotatedString("$title. ${subtitle ?: ""}")
                    this.role = Role.Switch
                    this.toggleableState = ToggleableState(enabled)
                }
            } else {
                it
            }
        },
        onSubmenuNavigate = onSubmenuNavigate,
        compact = compact
    ) {
        Switch(checked = enabled, onCheckedChange = {
            if (!disabled) {
                setValue(!enabled)
            }
        }, enabled = !disabled)
    }
}

@Composable
fun SettingToggleDataStoreItem(
    title: String,
    dataStoreItem: DataStoreItem<Boolean>,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
) {
    val (enabled, setValue) = dataStoreItem

    val subtitleValue = if (!enabled && disabledSubtitle != null) {
        disabledSubtitle
    } else {
        subtitle
    }

    SettingToggleRaw(title, enabled, { setValue(it) }, subtitleValue, disabled, icon, onSubmenuNavigate)
}

@Composable
fun SettingToggleDataStore(
    title: String,
    setting: SettingsKey<Boolean>,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
) {
    key(setting) {
        SettingToggleDataStoreItem(
            title,
            useDataStore(setting.key, setting.default),
            subtitle,
            disabledSubtitle,
            disabled,
            icon,
            onSubmenuNavigate
        )
    }
}

@Composable
fun SettingToggleSharedPrefs(
    title: String,
    key: String,
    default: Boolean,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
) {
    key(key) {
        SettingToggleDataStoreItem(
            title, useSharedPrefsBool(key, default), subtitle, disabledSubtitle, disabled, icon, onSubmenuNavigate
        )
    }
}

@Composable
fun<T> SettingRadio(
    title: String,
    options: List<T>,
    optionNames: List<String>,
    setting: DataStoreItem<T>,
    modifier: Modifier = Modifier,
    hints: List<@Composable () -> Unit>? = null,
    subcontent: List<@Composable () -> Unit>? = null,
) {
    ScreenTitle(title, showBack = false)
    SettingsGroup {
        options.zip(optionNames).forEachIndexed { i, it ->
            SettingItem(title = it.second, onClick = { setting.setValue(it.first) }, icon = {
                RadioButton(selected = setting.value == it.first, onClick = null)
            }, modifier = modifier.clearAndSetSemantics {
                this.text = AnnotatedString(it.second)
                this.role = Role.RadioButton
                this.selected = setting.value == it.first
            }, subcontent = subcontent?.getOrNull(i)) {
                hints?.getOrNull(i)?.invoke()
            }
        }
    }
}

@Composable
fun<T: Number> SettingSliderForDataStoreItem(
    title: String,
    item: DataStoreItem<T>,
    default: T,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> T,
    indicator: (T) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    steps: Int = 0,
) {
    val context = LocalContext.current

    val (value, setValue) = item
    var virtualValue by remember { mutableFloatStateOf(value.toFloat().let {
        if(it == Float.POSITIVE_INFINITY || it == Float.NEGATIVE_INFINITY) {
            it
        } else {
            it.pow(1.0f / power)
        }
    }) }
    var isTextFieldVisible by remember { mutableStateOf(false) }
    var hasTextFieldFocusedYet by remember { mutableStateOf(false) }
    var textFieldValue by remember(value) {
        val s = value.toString()
        mutableStateOf(TextFieldValue(
            s,
            selection = TextRange(0, s.length)
        ))
    }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isTextFieldVisible) {
        if(isTextFieldVisible) focusRequester.requestFocus()
    }

    Column(Modifier.settingCard().padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp)) {
        Row(verticalAlignment = CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1.0f)
            )
            Spacer(Modifier.width(16.dp))
            if (isTextFieldVisible) {
                val apply = {
                    if(isTextFieldVisible) {
                        val number = textFieldValue.text.trim().toFloatOrNull()
                        val newValue = if (number != null) {
                            transform(number.coerceIn(hardRange))
                        } else {
                            default
                        }

                        setValue(newValue)
                        virtualValue = newValue.toFloat().pow(1.0f / power)

                        isTextFieldVisible = false
                        textFieldValue = TextFieldValue()
                    }
                }

                BasicTextField(
                    value = textFieldValue,
                    onValueChange = { textFieldValue = it },
                    modifier = Modifier
                        .width(96.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged {
                            if (it.isFocused) hasTextFieldFocusedYet = true
                            else if (!it.isFocused && hasTextFieldFocusedYet) apply()
                        },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            apply()
                        }
                    ),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                )
            } else {
                Text(
                    text = indicator(value),
                    modifier = Modifier.clickable {
                        hasTextFieldFocusedYet = false
                        isTextFieldVisible = true
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Slider(
            value = virtualValue,
            onValueChange = {
                virtualValue = it
                setValue(transform(it.pow(power))) },
            valueRange = range.start.pow(1.0f / power) .. range.endInclusive.pow(1.0f / power),
            enabled = !isTextFieldVisible,
            steps = steps
        )
    }
}



@Composable
fun<T: Number> SettingSlider(
    title: String,
    setting: SettingsKey<T>,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> T,
    indicator: (T) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    steps: Int = 0
) {
    SettingSliderForDataStoreItem(
        title = title,
        item = useDataStore(setting, blocking = true),
        default = setting.default,
        range = range,
        transform = transform,
        indicator = indicator,
        hardRange = hardRange,
        power = power,
        steps = steps
    )
}

@Composable
fun SettingSliderSharedPrefsInt(
    title: String,
    key: String,
    default: Int,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> Int,
    indicator: (Int) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    steps: Int = 0
) {
    SettingSliderForDataStoreItem(
        title = title,
        item = useSharedPrefsInt(key, default),
        default = default,
        range = range,
        transform = transform,
        indicator = indicator,
        hardRange = hardRange,
        power = power,
        steps = steps
    )
}

@Composable
fun ScrollableList(modifier: Modifier = Modifier, spacing: Dp = 0.dp, horizontalAlignment: Alignment.Horizontal = Alignment.Start, content: @Composable () -> Unit) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = horizontalAlignment
    ) {
        content()
    }
}

@Composable
fun SettingListLazy(content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
    ) {
        content()
    }
}


enum class NavigationItemStyle {
    HomePrimary,
    HomeSecondary,
    HomeTertiary,
    MiscNoArrow,
    Misc,
    ExternalLink,
    Mail
}

@Composable
fun NavigationItem(title: String, style: NavigationItemStyle, navigate: () -> Unit, icon: Painter? = null, subtitle: String? = null, compact: Boolean = false) {
    SettingItem(
        title = title,
        subtitle = subtitle,
        onClick = navigate,
        compact = compact,
        icon = icon?.let {
            { Icon(it, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) }
        }
    ) {
        when(style) {
            NavigationItemStyle.Mail -> Icon(Icons.Default.Send, contentDescription = null)
            NavigationItemStyle.ExternalLink -> Icon(painterResource(R.drawable.external_link), contentDescription = null)
            else -> {}
        }
    }
}

@Composable
fun SettingTextField(title: String, placeholder: String, field: SettingsKey<String>) {
    val context = LocalContext.current

    val personalDict = useDataStore(field)
    val textFieldValue = remember { mutableStateOf(context.getSettingBlocking(
        field.key, field.default)) }

    LaunchedEffect(textFieldValue.value) {
        personalDict.setValue(textFieldValue.value)
    }

    ScreenTitle(title)

    TextField(
        value = textFieldValue.value,
        onValueChange = {
            textFieldValue.value = it
        },
        placeholder = { Text(placeholder) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp, 4.dp),
    )
}

@Composable
fun CollapsibleSection(title: String, modifier: Modifier = Modifier, section: @Composable ColumnScope.() -> Unit) {
    val resources = LocalResources.current
    var expanded by remember { mutableStateOf(false) }

    Column {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable {
                expanded = !expanded
            }.padding(16.dp).semantics {
                stateDescription = resources.getString(
                    if(expanded)
                        R.string.setting_section_expanded
                    else
                        R.string.setting_section_collapsed
                )
                role = Role.DropdownList
            }
        ) {
            RotatingChevronIcon(expanded, tint = LocalContentColor.current)

            Spacer(Modifier.width(16.dp))

            Text(
                text = title,
                style = Typography.Body.Regular,
                color = LocalContentColor.current,
                modifier = Modifier.weight(1.0f)
            )
        }

        AnimatedVisibility(expanded, enter = expandVertically(), exit = shrinkVertically()) {
            Column {
                section()
            }
        }
    }
}


private val DropDownShape get() = rounded(12.dp)
@Composable
fun<T> DropDownPicker(
    options: List<T>,
    selection: T?,
    onSet: (T) -> Unit,
    getDisplayName: (T) -> String,
    scrollableOptions: Boolean = false,
    modifier: Modifier = Modifier
) {
    val resources = LocalResources.current
    var expanded by remember { mutableStateOf(false) }

    SpacedColumn(4.dp, modifier = modifier.semantics {
        role = Role.DropdownList
    }) {
        Row(
            Modifier.fillMaxWidth().background(
                MaterialTheme.colorScheme.surfaceContainerHighest, DropDownShape
            ).border(
                if(expanded) { 2.dp } else { 1.dp },
                MaterialTheme.colorScheme.outline,
                DropDownShape
            ).heightIn(min = 44.dp).clip(DropDownShape).clickable {
                expanded = !expanded
            }.padding(16.dp).semantics {
                stateDescription = resources.getString(
                    if(expanded)
                        R.string.setting_section_expanded
                    else
                        R.string.setting_section_collapsed
                )
                role = Role.DropdownList
            }
        ) {
            if(selection != null) {
                Text(
                    text = getDisplayName(selection),
                    style = Typography.Body.Regular,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.0f)
                )
            } else {
                Spacer(Modifier.weight(1.0f))
            }

            RotatingChevronIcon(expanded, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        AnimatedVisibility(expanded, enter = fadeIn(), exit = fadeOut()) {
            val scrollState = rememberScrollState()
            Column(Modifier.let {
                if(scrollableOptions) {
                    it.verticalScroll(scrollState)
                } else {
                    it
                }
            }) {
                Spacer(Modifier.height(9.dp))
                Column(
                    Modifier.fillMaxWidth().background(
                        MaterialTheme.colorScheme.surfaceContainerHighest, DropDownShape
                    ).border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        DropDownShape
                    ).clip(DropDownShape)
                ) {
                    options.forEach {
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 44.dp).background(
                                if(selection == it) {
                                    LocalKeyboardScheme.current.onSurfaceTransparent
                                } else {
                                    Color.Transparent
                                }
                            ).clickable {
                                onSet(it)
                                expanded = false
                            }.padding(16.dp).semantics {
                                selected = selection == it
                                role = Role.DropdownList
                            }
                        ) {
                            Text(
                                getDisplayName(it),
                                style = Typography.Body.Regular,
                                color = if(selection == it) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.align(Alignment.CenterStart)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun<T> DropDownPickerSettingItem(
    label: String,
    options: List<T>,
    selection: T?,
    onSet: (T) -> Unit,
    getDisplayName: (T) -> String,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
) {
    var open by remember { mutableStateOf(false) }

    SettingItem(
        title = label,
        subtitle = selection?.let(getDisplayName),
        onClick = { open = true },
        icon = icon,
        modifier = modifier
    ) { }

    if(open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(label) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    options.forEach {
                        Row(
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).selectable(
                                selected = it == selection,
                                role = Role.RadioButton,
                                onClick = {
                                    onSet(it)
                                    open = false
                                }
                            ).heightIn(min = 48.dp),
                            verticalAlignment = CenterVertically
                        ) {
                            RadioButton(selected = it == selection, onClick = null)
                            Spacer(Modifier.width(16.dp))
                            Text(getDisplayName(it), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }) {
                    Text(stringResource(R.string.language_settings_remove_language_cancel_button))
                }
            }
        )
    }
}

@Composable
fun RotatingChevronIcon(isExpanded: Boolean, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) -180f else 0f
    )

    Icon(
        painter = painterResource(R.drawable.chevron_down),
        contentDescription = null,
        modifier = modifier.rotate(rotation),
        tint = tint
    )
}
