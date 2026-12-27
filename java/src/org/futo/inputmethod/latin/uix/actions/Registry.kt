package org.futo.inputmethod.latin.uix.actions

import android.content.Context
import androidx.collection.mutableIntSetOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.futo.inputmethod.keyboard.internal.KeyboardCodesSet
import org.futo.inputmethod.latin.common.Constants
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.Action
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.USE_SYSTEM_VOICE_INPUT
import org.futo.inputmethod.latin.uix.actions.clipboard.ClipboardHistoryAction
import org.futo.inputmethod.latin.uix.actions.fonttyper.FontTyperAction
import org.futo.inputmethod.latin.uix.getSetting

// Note: indices must stay stable
val AllActionsMap = mapOf(
    "emoji" to EmojiAction,
    "settings" to SettingsAction,
    "paste" to PasteAction,
    "text_edit" to TextEditAction,
    "undo" to UndoAction,
    "redo" to RedoAction,
    "voice_input" to VoiceInputAction,
    "system_voice_input" to SystemVoiceInputAction,
    "switch_language" to SwitchLanguageAction,
    "clipboard_history" to ClipboardHistoryAction,
    "mem_dbg" to MemoryDebugAction,
    "cut" to CutAction,
    "copy" to CopyAction,
    "select_all" to SelectAllAction,
    "more" to MoreActionsAction,
    "bugs" to BugViewerAction,
    "keyboard_modes" to KeyboardModeAction,
    "up" to ArrowUpAction,
    "down" to ArrowDownAction,
    "left" to ArrowLeftAction,
    "right" to ArrowRightAction,
    "font_typer" to FontTyperAction,
)

val ActionToId = AllActionsMap.entries.associate { it.value to it.key }

val AllActions = AllActionsMap.values.toList().verifyNamesAreUnique()
val AllActionKeys = AllActionsMap.keys.toList()

val ActionIdToInt = AllActionsMap.entries.associate { it.key to AllActions.indexOf(it.value) }

val Action.keyCode
    get() = AllActions.indexOf(this) + Constants.CODE_ACTION_0

val Action.keyCodeAlt
    get() = AllActions.indexOf(this) + Constants.CODE_ALT_ACTION_0

// Name integers of actions must be unique
private fun List<Action>.verifyNamesAreUnique(): List<Action> {
    val names = mutableIntSetOf()
    forEach {
        assert(!names.contains(it.name)) { "The action $it contains a duplicate name!" }
    }
    return this
}

object ActionRegistry {
    fun getActionOverride(context: Context, action: Action): Action {
        return if(action == VoiceInputAction || action == SystemVoiceInputAction) {
            val useSystemVoiceInput = context.getSetting(USE_SYSTEM_VOICE_INPUT)
            if(useSystemVoiceInput) {
                SystemVoiceInputAction
            } else {
                VoiceInputAction
            }
        } else {
            action
        }
    }

    fun parseAction(actionString: String): Int {
        val action = if(actionString.startsWith(KeyboardCodesSet.ACTION_CODE_PREFIX)) {
            actionString.substring(KeyboardCodesSet.ACTION_CODE_PREFIX.length)
        } else {
            actionString
        }

        return action.toIntOrNull() ?: ActionIdToInt[action] ?: throw IllegalArgumentException("Unknown action $actionString")
    }

    fun actionIdToName(context: Context, id: Int): String {
        return context.getString(AllActions[id].name)
    }

    fun actionStringIdToIdx(id: String): Int {
        return AllActionsMap.keys.indexOf(id)
    }

    fun actionToStringId(action: Action): String {
        return AllActionsMap.entries.find { it.value == action }?.key ?: ""
    }
}


/** The action left of the space bar, unless another is chosen. [Settings.PREF_ACTION_KEY_ID] holds the choice. */
val DefaultActionKey = ActionRegistry.actionToStringId(EmojiAction)

/** The action at each end of the suggestion bar; empty for none. */
val BarStartAction = SettingsKey(stringPreferencesKey("action_slot_bar_start"), ActionRegistry.actionToStringId(ClipboardHistoryAction))
val BarEndAction = SettingsKey(stringPreferencesKey("action_slot_bar_end"), ActionRegistry.actionToStringId(VoiceInputAction))
