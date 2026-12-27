package org.futo.inputmethod.engine

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.futo.inputmethod.engine.general.ChineseIMESettings
import org.futo.inputmethod.engine.general.JapaneseIMESettings
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.SubtypesSetting
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue

@Composable
private fun isVisible(language: String): Boolean {
    val subtypeSet = useDataStoreValue(SubtypesSetting)
    return remember(subtypeSet) {
        subtypeSet.any {
            Subtypes.getLocale(Subtypes.convertToSubtype(it).locale).language == language
        }
    }
}

val SettingsByLanguage = mapOf(
    "zh" to ChineseIMESettings.menu.copy(visibilityCheck = { isVisible("zh") }),
    "ja" to JapaneseIMESettings.menu.copy(visibilityCheck = { isVisible("ja") })
)
