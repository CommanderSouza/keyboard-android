package org.futo.inputmethod.latin.uix.settings.pages

import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.actions.AllActionsMap
import org.futo.inputmethod.latin.uix.actions.BarEndAction
import org.futo.inputmethod.latin.uix.actions.BarStartAction
import org.futo.inputmethod.latin.uix.actions.DefaultActionKey
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.settings.DataStoreItem
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.ScrollableList
import org.futo.inputmethod.latin.uix.settings.SettingItem
import org.futo.inputmethod.latin.uix.settings.UserSetting
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useSharedPrefsString
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.urlEncode

/** The places on the keyboard that hold one action each, chosen here. */
enum class ActionSlot(@StringRes val title: Int, val setting: @Composable () -> DataStoreItem<String>) {
    BarStart(R.string.action_slot_bar_start, { useDataStore(BarStartAction) }),
    BarEnd(R.string.action_slot_bar_end, { useDataStore(BarEndAction) }),
    SpaceKey(R.string.action_slot_space_key, { useSharedPrefsString(Settings.PREF_ACTION_KEY_ID, DefaultActionKey) });

    val navPath = "actionSlot/$name"
}

val ActionsScreen = UserSettingsMenu(
    title = R.string.action_settings_title,
    navPath = "actions", registerNavPath = true,
    settings = ActionSlot.entries.map { slot ->
        UserSetting(name = slot.title) {
            val navController = LocalNavController.current
            val action = AllActionsMap[slot.setting().value]

            NavigationItem(
                title = stringResource(slot.title),
                subtitle = stringResource(action?.name ?: R.string.action_slot_none),
                style = NavigationItemStyle.HomeTertiary,
                navigate = { navController!!.navigate(slot.navPath) },
                icon = painterResource(action?.icon ?: R.drawable.close)
            )
        }
    } + userSettingDecorationOnly {
        ScreenTitle(stringResource(R.string.action_settings_action_settings))
    } + AllActionsMap.mapNotNull { v ->
        v.value.settingsMenu?.let {
            userSettingNavigationItem(
                title = v.value.name,
                style = NavigationItemStyle.HomeTertiary,
                navigateTo = "actions/" + v.key.urlEncode(),
                icon = v.value.icon
            )
        }
    }
)

/** Chooses the action of one slot, or none. */
@Composable
fun ActionSlotScreen(slot: ActionSlot) {
    val setting = slot.setting()
    val choices = listOf("" to null) + AllActionsMap.filterValues { it.shownInEditor }.toList()

    ScrollableList {
        ScreenTitle(stringResource(slot.title), showBack = true)

        choices.forEach { (id, action) ->
            val name = stringResource(action?.name ?: R.string.action_slot_none)
            val choose = { setting.setValue(id); Unit }

            SettingItem(
                title = name,
                onClick = choose,
                icon = {
                    Icon(
                        painterResource(action?.icon ?: R.drawable.close),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier.clearAndSetSemantics {
                    text = AnnotatedString(name)
                    role = Role.RadioButton
                    selected = setting.value == id
                    onClick { choose(); true }
                }
            ) {
                RadioButton(selected = setting.value == id, onClick = null)
            }
        }
    }
}
