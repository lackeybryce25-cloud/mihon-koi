package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.nemo.PondDecorationDensity
import eu.kanade.domain.nemo.PondDecorationTint
import eu.kanade.domain.nemo.PondEggNames
import eu.kanade.domain.nemo.PondSize
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.theme.AQUARIUM_MAX_FISH
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.PondDecorationsRoute
import mihon.core.navigation.PondNodsRoute
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

/** Everything about the pond, on a page of its own so it doesn't crowd the Nemo settings. */
@Serializable
data object SettingsPondScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = MR.strings.pref_category_pond

    @Composable
    override fun getPreferences(): List<Preference> {
        val context = LocalContext.current
        val navigator = LocalNavigator.current
        val nemoPreferences = remember { context.appGraph.nemoPreferences }
        val livingPond by nemoPreferences.livingPond.collectAsState()
        val density by nemoPreferences.pondDecorationDensity.collectAsState()

        return listOf(
            Preference.PreferenceItem.SwitchPreference(
                preference = nemoPreferences.livingPond,
                title = stringResource(MR.strings.pref_nemo_living_pond),
                subtitle = stringResource(MR.strings.pref_nemo_living_pond_summary),
            ),
            Preference.PreferenceItem.SliderPreference(
                preference = nemoPreferences.aquariumFish,
                valueRange = 1..AQUARIUM_MAX_FISH,
                title = stringResource(MR.strings.pref_nemo_aquarium_fish),
                subtitle = stringResource(MR.strings.pref_nemo_aquarium_fish_summary),
                visible = livingPond,
            ),
            Preference.PreferenceItem.EditTextPreference(
                preference = nemoPreferences.pondEggs,
                title = stringResource(MR.strings.pref_nemo_pond_eggs),
                subtitle = stringResource(MR.strings.pref_nemo_pond_eggs_summary, PondEggNames.joinToString()),
                visible = livingPond,
            ),
            Preference.PreferenceItem.ListPreference(
                preference = nemoPreferences.pondSize,
                entries = PondSize.entries.associateWith { stringResource(it.titleRes()) },
                title = stringResource(MR.strings.pref_nemo_pond_size),
                visible = livingPond,
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = nemoPreferences.pondVisitors,
                title = stringResource(MR.strings.pref_nemo_pond_visitors),
                subtitle = stringResource(MR.strings.pref_nemo_pond_visitors_summary),
                visible = livingPond,
            ),
            Preference.PreferenceItem.ListPreference(
                preference = nemoPreferences.pondDecorationDensity,
                entries = PondDecorationDensity.entries.associateWith { stringResource(it.titleRes()) },
                title = stringResource(MR.strings.pref_nemo_pond_decorations),
                visible = livingPond,
            ),
            Preference.PreferenceItem.ListPreference(
                preference = nemoPreferences.pondDecorationTint,
                entries = PondDecorationTint.entries.associateWith { stringResource(it.titleRes()) },
                title = stringResource(MR.strings.pref_nemo_pond_decoration_tint),
                visible = livingPond && density != PondDecorationDensity.OFF,
            ),
            Preference.PreferenceItem.TextPreference(
                title = stringResource(MR.strings.pref_nemo_pond_decorations_choose),
                subtitle = stringResource(MR.strings.pref_nemo_pond_decorations_choose_summary),
                visible = livingPond && density != PondDecorationDensity.OFF,
                onClick = { navigator.push(PondDecorationsRoute) },
            ),
            Preference.PreferenceItem.TextPreference(
                title = stringResource(MR.strings.pref_nemo_pond_nods),
                subtitle = stringResource(MR.strings.pref_nemo_pond_nods_summary),
                visible = livingPond,
                onClick = { navigator.push(PondNodsRoute) },
            ),
        )
    }

    private fun PondSize.titleRes(): StringResource = when (this) {
        PondSize.COMPACT -> MR.strings.pond_size_compact
        PondSize.HALF -> MR.strings.pond_size_half
        PondSize.FULL -> MR.strings.pond_size_full
    }

    private fun PondDecorationTint.titleRes(): StringResource = when (this) {
        PondDecorationTint.NATURAL -> MR.strings.pond_tint_natural
        PondDecorationTint.THEMED -> MR.strings.pond_tint_themed
        PondDecorationTint.SOFT -> MR.strings.pond_tint_soft
    }

    private fun PondDecorationDensity.titleRes(): StringResource = when (this) {
        PondDecorationDensity.OFF -> MR.strings.pond_density_off
        PondDecorationDensity.LIGHT -> MR.strings.pond_density_light
        PondDecorationDensity.NORMAL -> MR.strings.pond_density_normal
        PondDecorationDensity.LUSH -> MR.strings.pond_density_lush
    }
}
