package com.simha.app.shots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.NightMode
import com.simha.app.R
import com.simha.app.ui.Body
import com.simha.app.ui.HuePicker
import com.simha.app.ui.NextUpCard
import com.simha.app.ui.AppointmentForm
import com.simha.app.ui.MedicineRows
import com.simha.app.ui.NotesSection
import com.simha.app.ui.PermissionCard
import com.simha.app.ui.TodayCard
import com.simha.app.ui.TodayRow
import com.simha.app.ui.PrimaryButton
import com.simha.app.ui.ProvideLayout
import com.simha.app.ui.SecondaryButton
import com.simha.app.ui.SectionTitle
import com.simha.app.ui.SwitchRow
import com.simha.app.ui.WelcomeScreen
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

data class Variant(val dark: Boolean, val font: Float, val lang: String) {
    val tag get() = "${if (dark) "dark" else "light"}_f${(font * 10).toInt()}_$lang"
    override fun toString() = tag
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@RunWith(Parameterized::class)
class ScreenshotTest(private val v: Variant) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun variants(): List<Variant> = buildList {
            for (d in listOf(false, true)) for (f in listOf(1.0f, 1.3f)) for (l in listOf("en", "te")) add(Variant(d, f, l))
        }
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(
            nightMode = if (v.dark) NightMode.NIGHT else NightMode.NOTNIGHT,
            fontScale = v.font,
            locale = v.lang,
        ),
        theme = "android:Theme.Material.Light.NoActionBar",
    )

    @Test
    fun welcome() = paparazzi.snapshot(v.tag) {
        SimhaTheme(dark = v.dark, lang = v.lang) {
            ProvideLayout(WindowWidthSizeClass.Compact, v.lang) {
                WelcomeScreen(name = "", onName = {}, onCommit = { _, _ -> })
            }
        }
    }

    @Test
    fun homeCards() = paparazzi.snapshot(v.tag) {
        SimhaTheme(dark = v.dark, lang = v.lang) {
            ProvideLayout(WindowWidthSizeClass.Compact, v.lang) {
                Column(
                    Modifier.fillMaxSize().background(LocalSimha.current.page).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NextUpCard("Metformin 500 mg", "8:00 PM", "Call the doctor about the report", "6:00 PM", {}, {}, {})
                    PermissionCard {}
                }
            }
        }
    }

    @Test
    fun healthToday() = paparazzi.snapshot(v.tag) {
        SimhaTheme(dark = v.dark, lang = v.lang) {
            ProvideLayout(WindowWidthSizeClass.Compact, v.lang) {
                Column(
                    Modifier.fillMaxSize().background(LocalSimha.current.page).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TodayCard(
                        1, 2, stringResource(R.string.h_water_ok), stringResource(R.string.h_mood, 4),
                        listOf(TodayRow("8:00 AM", "Metformin 500 mg", "Taken", null), TodayRow("8:00 PM", "Amlodipine 5 mg", null) {}),
                        listOf("9:10 AM" to "Checked in, all fine"),
                        {}, {},
                    )
                    TodayCard(0, 0, null, null, emptyList(), emptyList(), {}, {})
                }
            }
        }
    }

    @Test
    fun remindersAndNotes() = paparazzi.snapshot(v.tag) {
        SimhaTheme(dark = v.dark, lang = v.lang) {
            ProvideLayout(WindowWidthSizeClass.Compact, v.lang) {
                Column(
                    Modifier.fillMaxSize().background(LocalSimha.current.page).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MedicineRows(
                        listOf(
                            com.simha.app.data.Medicine("m1", "Metformin", "500 mg", listOf("08:00", "20:00")),
                            com.simha.app.data.Medicine("m2", "Amlodipine", "5 mg", listOf("09:00"), active = false),
                        ),
                        v.lang, {}, { _, _ -> },
                    )
                    NotesSection(
                        listOf(com.simha.app.care.NoteEntity("n1", "Spare key is under the flower pot", 0L)),
                        {}, { _, _ -> }, {},
                    )
                }
            }
        }
    }

    @Test
    fun appointmentForm() = paparazzi.snapshot(v.tag) {
        SimhaTheme(dark = v.dark, lang = v.lang) {
            ProvideLayout(WindowWidthSizeClass.Compact, v.lang) {
                Column(Modifier.fillMaxSize().background(LocalSimha.current.page).padding(16.dp)) {
                    AppointmentForm(v.lang, { _, _, _, _, _ -> }, {})
                }
            }
        }
    }

    @Test
    fun settingsAbout() = paparazzi.snapshot(v.tag) {
        SimhaTheme(dark = v.dark, lang = v.lang) {
            ProvideLayout(WindowWidthSizeClass.Compact, v.lang) {
                Column(
                    Modifier.fillMaxSize().background(LocalSimha.current.page).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Body(stringResource(R.string.wr_version, "0.1.1", 1))
                    SectionTitle(stringResource(R.string.r3_updates))
                    SecondaryButton(stringResource(R.string.r3_check_updates), {})
                    SectionTitle(stringResource(R.string.v2_theme))
                    HuePicker("dusk") {}
                    SwitchRow(stringResource(R.string.night), v.dark, {})
                    SwitchRow(stringResource(R.string.r3_hey), true, {}, stringResource(R.string.r3_hey_hint))
                    PrimaryButton(stringResource(R.string.set_start), {})
                }
            }
        }
    }
}
