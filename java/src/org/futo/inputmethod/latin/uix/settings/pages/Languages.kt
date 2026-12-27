package org.futo.inputmethod.latin.uix.settings.pages

import android.view.inputmethod.InputMethodSubtype
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.futo.inputmethod.engine.SettingsByLanguage
import org.futo.inputmethod.latin.MultilingualBucketSetting
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.SubtypesSetting
import org.futo.inputmethod.latin.uix.FileKind
import org.futo.inputmethod.latin.uix.ResourceHelper
import org.futo.inputmethod.latin.uix.getSetting
import org.futo.inputmethod.latin.uix.icon
import org.futo.inputmethod.latin.uix.kindTitle
import org.futo.inputmethod.latin.uix.namePreferenceKeyFor
import org.futo.inputmethod.latin.uix.settings.BottomSpacer
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.ScrollableList
import org.futo.inputmethod.latin.uix.settings.SettingItem
import org.futo.inputmethod.latin.uix.settings.SettingToggleRaw
import org.futo.inputmethod.latin.uix.settings.SettingsGap
import org.futo.inputmethod.latin.uix.settings.SettingsGroup
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.pages.modelmanager.openModelImporter
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.utils.Dictionaries
import org.futo.inputmethod.latin.utils.SubtypeLocaleUtils
import org.futo.inputmethod.latin.xlm.ModelPaths
import org.futo.inputmethod.updates.openURI

private val InputMethodSubtype.layoutSetName
    get() = SubtypeLocaleUtils.getKeyboardLayoutSetName(this)

@Composable
fun ConfirmResourceActionDialog(
    onDismissRequest: () -> Unit,

    onExplore: () -> Unit,
    onDelete: () -> Unit,
    onImport: () -> Unit,

    resourceKind: FileKind,
    isCurrentlySet: Boolean,
    locale: Locale
) {
    val hasBuiltInFallback = if (resourceKind == FileKind.VoiceInput) {
        ResourceHelper.builtInVoiceModel(locale) != null
    } else if (resourceKind == FileKind.Dictionary) {
        Dictionaries.getDictionaryIfExists(LocalContext.current, locale, Dictionaries.DictionaryKind.Any) != null
    } else {
        true
    }

    AlertDialog(
        icon = {
            Icon(painterResource(id = resourceKind.icon()), contentDescription = null)
        },
        title = {
            Text(text = "${locale.displayLanguage} - ${resourceKind.kindTitle(LocalResources.current)}")
        },
        text = {
            if (isCurrentlySet) {
                Text(
                    text = when (resourceKind) {
                        FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected)
                        FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected)
                        FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected)
                        FileKind.Invalid -> ""
                    } + if (!hasBuiltInFallback) {
                        "\n\n" +
                                when (resourceKind) {
                                    FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected_no_default_warning)
                                    FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected_no_default_warning)
                                    FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected_no_default_warning)
                                    FileKind.Invalid -> ""
                                }
                    } else {
                        ""
                    }
                )
            } else {
                Text(
                    text = when (resourceKind) {
                        FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected_unset)
                        FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected_unset)
                        FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected_unset)
                        FileKind.Invalid -> ""
                    }
                )
            }
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(onClick = {
                onImport()
            }) {
                Text(
                    if (isCurrentlySet) {
                        stringResource(R.string.language_settings_resource_replace_button)
                    } else {
                        stringResource(R.string.language_settings_resource_import_file_button)
                    }
                )
            }
        },
        dismissButton = {
            if (isCurrentlySet) {
                TextButton(onClick = { onDelete() }) {
                    if (hasBuiltInFallback) {
                        Text(stringResource(R.string.language_settings_resource_revert_to_default_button))
                    } else {
                        Text(stringResource(R.string.language_settings_resource_remove_button))
                    }

                }
            } else {
                TextButton(onClick = { onExplore() }) {
                    Text(stringResource(R.string.language_settings_resource_explore_online_button))
                }
            }
        }
    )
}


@Composable
fun ConfirmDeleteLanguageDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
    locale: Locale
) {
    AlertDialog(
        icon = {
            Icon(painterResource(id = R.drawable.trash), contentDescription = null)
        },
        title = {
            Text(
                text = stringResource(
                    R.string.language_settings_remove_language_title,
                    locale.displayLanguage
                )
            )
        },
        text = {
            Text(
                text = stringResource(
                    R.string.language_settings_remove_language_body,
                    locale.displayLanguage
                )
            )
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(onClick = onDelete) {
                Text(stringResource(R.string.language_settings_remove_language_remove_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.language_settings_remove_language_cancel_button))
            }
        }
    )
}


/** The list of languages; search also finds what each language's page holds. */
val LanguageSettingsLite = UserSettingsMenu(
    title = R.string.language_settings_title,
    navPath = "languages", registerNavPath = false,
    settings = listOf(
        userSettingNavigationItem(
            title = R.string.language_settings_add_language_button,
            style = NavigationItemStyle.Misc,
            navigateTo = "addLanguage",
            icon = R.drawable.plus_circle
        ),
        userSettingNavigationItem(
            title = R.string.language_settings_manage_languages_title,
            subtitle = R.string.language_settings_manage_languages_subtitle,
            navigateTo = "languages",
            style = NavigationItemStyle.Misc
        )
    )
)

/** The language in its own words, with a capital as the other rows have. */
private fun languageName(subtype: InputMethodSubtype): String =
    Subtypes.getName(subtype).replaceFirstChar { it.titlecase(Subtypes.getLocale(subtype)) }

@Composable
private fun useLanguages(): Map<String, List<InputMethodSubtype>> {
    val subtypes = useDataStoreValue(SubtypesSetting)
    return remember(subtypes) { Subtypes.layoutsMappedByLanguage(subtypes).toSortedMap() }
}

@Preview(showBackground = true)
@Composable
fun LanguagesScreen(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val languages = useLanguages()

    ScrollableList {
        ScreenTitle(stringResource(R.string.language_settings_title), showBack = true, navController)

        SettingsGroup {
            languages.forEach { (localeString, subtypes) ->
                NavigationItem(
                    title = languageName(subtypes.first()),
                    subtitle = subtypes.joinToString { Subtypes.getLayoutName(context, it.layoutSetName) },
                    style = NavigationItemStyle.Misc,
                    navigate = { navController.navigate(Route.Language(localeString)) }
                )
            }
        }
        SettingsGap()
        SettingsGroup { LanguageSettingsLite.settings.first().component() }
        BottomSpacer()
    }
}

/** The name of what [locale] uses for [kind], or null when it has nothing. */
@Composable
private fun resourceName(kind: FileKind, locale: Locale): String? {
    val context = LocalContext.current
    return when(kind) {
        FileKind.VoiceInput ->
            ResourceHelper.tryFindingVoiceInputModelForLocale(context, locale)?.name?.let { stringResource(it) }

        FileKind.Dictionary -> {
            val imported = runBlocking { ResourceHelper.findKeyForLocaleAndKind(context, locale, kind) }
            when {
                imported != null -> runBlocking {
                    context.getSetting(kind.namePreferenceKeyFor(imported), "Dictionary")
                } + " " + stringResource(R.string.language_settings_resource_imported_indicator)

                Dictionaries.getDictionaryIfExists(context, locale, Dictionaries.DictionaryKind.Any) != null ->
                    stringResource(R.string.language_settings_resource_builtin_dictionary_name)

                else -> null
            }
        }

        FileKind.Transformer ->
            runBlocking { ModelPaths.getModelOptions(context) }[locale.language]?.loadDetails()?.let {
                if(it.isUnsupported()) {
                    it.name + " " + stringResource(R.string.language_settings_resource_unsupported_indicator)
                } else {
                    it.name
                }
            }

        FileKind.Invalid -> null
    }
}

/** One language: its layouts, what it uses to write and listen, and its removal. */
@Composable
fun LanguageScreen(navController: NavHostController, localeString: String) {
    val context = LocalContext.current
    val languages = useLanguages()
    val subtypes = languages[localeString] ?: return
    val locale = remember(localeString) { Subtypes.getLocale(localeString) }
    val multilingual = useDataStore(MultilingualBucketSetting)

    var changing by remember { mutableStateOf<FileKind?>(null) }
    var removing by remember { mutableStateOf(false) }

    // An import happens in another screen, so look again on the way back.
    var resumed by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        resumed++
        onPauseOrDispose { }
    }

    changing?.let { kind ->
        ConfirmResourceActionDialog(
            onDismissRequest = { changing = null },
            onExplore = {
                context.openURI(kind.getAddonUrlForLocale(locale), true)
                changing = null
            },
            onDelete = {
                ResourceHelper.deleteResourceForLanguage(context, kind, locale)
                changing = null
                resumed++
            },
            onImport = {
                openModelImporter(context)
                changing = null
            },
            resourceKind = kind,
            locale = locale,
            isCurrentlySet = runBlocking {
                ResourceHelper.findFileForKind(context, locale, kind)?.exists() == true
            }
        )
    }

    if(removing) {
        ConfirmDeleteLanguageDialog(
            locale = locale,
            onDelete = {
                removing = false
                navController.navigateUp()
                subtypes.forEach { Subtypes.removeLanguage(context, it) }
                if(localeString in multilingual.value) multilingual.setValue(multilingual.value - localeString)
            },
            onDismissRequest = { removing = false }
        )
    }

    ScrollableList {
        ScreenTitle(languageName(subtypes.first()), showBack = true, navController)

        ScreenTitle(stringResource(R.string.language_settings_layouts_of_this_language))
        SettingsGroup {
            subtypes.forEach { subtype ->
                val layout = subtype.layoutSetName
                SettingItem(title = Subtypes.getLayoutName(context, layout)) {
                    if(subtypes.size > 1) {
                        IconButton(onClick = {
                            // A layout of his own opens in its editor instead
                            val custom = layout.removePrefix("custom").takeIf { it != layout }?.toIntOrNull()
                            if(custom != null) {
                                navController.navigate(Route.DevLayoutEdit(custom))
                            } else {
                                Subtypes.removeLanguage(context, subtype)
                            }
                        }) {
                            Icon(
                                painterResource(R.drawable.trash),
                                contentDescription = stringResource(R.string.language_settings_resource_remove_button),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            NavigationItem(
                title = stringResource(R.string.language_settings_add_layout_for_this_language),
                style = NavigationItemStyle.MiscNoArrow,
                navigate = { navController.navigate(Route.AddLayout(locale.toLanguageTag())) }
            )
        }

        ScreenTitle(stringResource(R.string.language_settings_models))
        SettingsGroup {
            key(resumed) {
                listOf(FileKind.Dictionary, FileKind.VoiceInput, FileKind.Transformer).forEach { kind ->
                    val name = resourceName(kind, locale)
                    NavigationItem(
                        title = kind.kindTitle(LocalResources.current),
                        subtitle = name ?: stringResource(R.string.language_settings_resource_none),
                        style = NavigationItemStyle.Misc,
                        navigate = {
                            if(kind == FileKind.Transformer && name != null) {
                                navController.navigate("models")
                            } else {
                                changing = kind
                            }
                        }
                    )
                }
            }
        }

        SettingsGap()
        SettingsGroup {
            SettingsByLanguage[locale.language]?.let { menu ->
                NavigationItem(
                    title = stringResource(menu.title),
                    style = NavigationItemStyle.Misc,
                    navigate = { navController.navigate(menu.navPath) }
                )
            }
            if(languages.size > 1) {
                SettingToggleRaw(
                    title = stringResource(R.string.language_settings_enable_multilingual_typing_for_this_language),
                    enabled = localeString in multilingual.value,
                    setValue = {
                        multilingual.setValue(
                            if(it) multilingual.value + localeString else multilingual.value - localeString
                        )
                    }
                )
            }
            NavigationItem(
                title = stringResource(R.string.language_settings_remove_this_language),
                style = NavigationItemStyle.MiscNoArrow,
                navigate = { removing = true }
            )
        }
        BottomSpacer()
    }
}
