package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import eu.kanade.presentation.more.settings.Preference
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Serializable
data object SettingsNemoScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = MR.strings.pref_category_nemo

    @Composable
    override fun getPreferences(): List<Preference> {
        val context = LocalContext.current
        val trackPreferences = remember { context.appGraph.trackPreferences }

        return listOf(
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.pref_category_tracking),
                preferenceItems = listOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = trackPreferences.twoWaySync,
                        title = stringResource(MR.strings.pref_two_way_track_sync),
                        subtitle = stringResource(MR.strings.pref_two_way_track_sync_summary),
                    ),
                ),
            ),
        )
    }
}
