package com.example.seniorenbeheerder.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.AppDestinations
import com.example.seniorenbeheerder.TabBar
import com.example.seniorenbeheerder.data.FallDetection
import com.example.seniorenbeheerder.data.Pages
import com.example.seniorenbeheerder.data.Senior
import com.example.seniorenbeheerder.data.SeniorAlarm
import com.example.seniorenbeheerder.data.SeniorContact
import com.example.seniorenbeheerder.data.SeniorLists
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The real screens on a simulated narrow phone (360 dp, Android 14; very high, so a whole screen is in one picture) with normal, large and very large text:
 * no word may be broken in the middle and no text cut off. One class per language, so they run in parallel.
 * What the screens look like is saved to `app/build/ui-shots`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class ScreensFitTest(private val lang: String) {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val state = SeniorState(
        phoneNumber = "+1 555-010-0199", batteryLevel = 100, volumeLevel = 10, pin = "1234", pinOutdated = true,
        privacyReport = "📍 OK", systemInfo = "🔋 100%", agendaToday = listOf("09:00: OK"), remoteStatus = "✅ OK",
        mediaVolumeLevel = 10, brightnessLevel = 10, textSizeLevel = 4, fallDetection = FallDetection.NOT_WORKING, fallSeconds = 120, batterySms = true, homeLocked = false, displayAllowed = false
    )

    @Test fun dashboard() = check("dashboard") { DashboardContent(state, {}, {}, {}) }
    @Test fun care() = check("care") { ZorgAgendaContent(state = state, onSendCommand = {}, onHandleIncomingSms = {}) }
    @Test fun settings() = check("settings") { SettingsContent(state = state, onSendCommand = {}) }
    @Test fun safety() = check("safety") { SafetyContent(state = state, onSendCommand = {}, onHandleIncomingSms = {}) }
    @Test fun settingsNotReportedYet() = check("settings_new") { SettingsContent(state = SeniorState(), onSendCommand = {}) }
    @Test fun safetyNotReportedYet() = check("safety_new") { SafetyContent(state = SeniorState(), onSendCommand = {}, onHandleIncomingSms = {}) }
    @Test fun locationAge() = check("location") {
        Column { listOf(0L, 5L, 180L, 1500L).forEach { LocationAge(System.currentTimeMillis() - it * 60_000) } }
    }
    @Test fun nothingReportedYet() = check("new") { DashboardContent(SeniorState(phoneNumber = "+1 555-010-0199"), {}, {}, {}) }
    @Test fun encryption() = check("encryption") {
        Column { com.example.seniorenbeheerder.secure.Link.Status.entries.forEach { EncryptionCard(state.copy(link = com.example.seniorenbeheerder.secure.Link(it, "0867 5679 9058 3886 7098")), {}, {}) } }
    }
    private val seniors = listOf(
        Senior(0, "Екатерина Александровна", "+1 555-010-0199", battery = 100, lastReplyAt = System.currentTimeMillis() - 7_500_000, pinOutdated = true),
        Senior(1, "", "+31612345678"), Senior(2, "Papa", "+31612345679", battery = 9, lastReplyAt = System.currentTimeMillis())
    )
    private val person = SeniorContact(12, "Екатерина Воскресенская", "+31612345678", sos = true, hasPhoto = true)
    @Test fun seniors() = check("seniors") { Column { ShownSenior(seniors[0], 3) {}; SeniorList(seniors, 0, onShow = {}, onEdit = {}, onAdd = {}, onAskAll = {}) } }
    @Test fun lists() = check("lists") {
        ListsContent(state.copy(problem = "❌ OK", isSyncing = false, lists = SeniorLists(
            Pages(2, 14, mapOf(1 to listOf(person, SeniorContact(3, "Papa", "0612345678")))), listOf(SeniorAlarm(7, "08:30", "Medikamente")), Pages(1, 1, mapOf(1 to listOf("+31612345678"))))), {})
    }
    @Test fun listsNotAskedYet() = check("lists_new") { ListsContent(SeniorState(phoneNumber = "+1 555-010-0199"), {}) }
    @Test fun contact() = check("contact") { ContactActions(person, 1, 12, hasPin = true, safeWay = false, onTelegram = false, {}, {}, {}, {}) }
    @Test fun tabs() = check("tabs") { TabBar(AppDestinations.DASHBOARD) {} }

    private fun check(name: String, content: @Composable () -> Unit) {
        val fontScale = mutableFloatStateOf(1f)
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale.floatValue)) {
                SeniorenBeheerderTheme { content() }
            }
        }
        val problems = listOf(1f, 1.5f, 2f).flatMap { scale ->
            fontScale.floatValue = scale
            rule.waitForIdle()
            shot("${name}_${lang}_$scale")
            rule.brokenTexts().map { "text x$scale: $it" }
        }
        assertEquals("$name in $lang", "", problems.joinToString("\n"))
    }

    private fun shot(name: String) {
        val view = rule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(Canvas(bitmap)) }
        val dir = File(System.getProperty("uiShots") ?: return).apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}



/** The texts on screen with a line that ends in the middle of a word, or that are cut off. */
private fun ComposeTestRule.brokenTexts(): List<String> =
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes().mapNotNull { node ->
            val results = mutableListOf<TextLayoutResult>()
            runOnUiThread { node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results) }
            val layout = results.firstOrNull() ?: return@mapNotNull null
            val text = layout.layoutInput.text.text
            // The widest word against the width there is. Needs a text style with a font size, as in the app's theme.
            val word = layout.multiParagraph.intrinsics.minIntrinsicWidth
            val broken = word > layout.layoutInput.constraints.maxWidth
            val cut = layout.multiParagraph.didExceedMaxLines || (0 until layout.lineCount).any { layout.isLineEllipsized(it) }
            if (broken || cut) "\"$text\"" + (if (broken) " broken" else "") + (if (cut) " cut off" else "") else null
        }

// A plain Application: no Telegram, WorkManager or view model is needed to draw the screens.
@Config(sdk = [34], qualifiers = "nl-w360dp-h2600dp-xhdpi", application = Application::class) class DutchFitTest : ScreensFitTest("nl")
@Config(sdk = [34], qualifiers = "en-w360dp-h2600dp-xhdpi", application = Application::class) class EnglishFitTest : ScreensFitTest("en")
@Config(sdk = [34], qualifiers = "fr-w360dp-h2600dp-xhdpi", application = Application::class) class FrenchFitTest : ScreensFitTest("fr")
@Config(sdk = [34], qualifiers = "de-w360dp-h2600dp-xhdpi", application = Application::class) class GermanFitTest : ScreensFitTest("de")
@Config(sdk = [34], qualifiers = "it-w360dp-h2600dp-xhdpi", application = Application::class) class ItalianFitTest : ScreensFitTest("it")
@Config(sdk = [34], qualifiers = "es-w360dp-h2600dp-xhdpi", application = Application::class) class SpanishFitTest : ScreensFitTest("es")
@Config(sdk = [34], qualifiers = "tr-w360dp-h2600dp-xhdpi", application = Application::class) class TurkishFitTest : ScreensFitTest("tr")
@Config(sdk = [34], qualifiers = "ar-ldrtl-w360dp-h2600dp-xhdpi", application = Application::class) class ArabicFitTest : ScreensFitTest("ar")
@Config(sdk = [34], qualifiers = "ru-w360dp-h2600dp-xhdpi", application = Application::class) class RussianFitTest : ScreensFitTest("ru")

/** The check itself: a word that is too wide for its place is reported. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h2600dp-xhdpi", application = Application::class)
class BrokenTextCheckTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun plainTextBreaksAndFittedTextDoesNot() {
        rule.setContent {
            SeniorenBeheerderTheme {
                Column {
                    Text("Dashboard", Modifier.width(40.dp), style = MaterialTheme.typography.bodyLarge)
                    FittedText("Overview", Modifier.width(40.dp), style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                }
            }
        }
        assertEquals(listOf("\"Dashboard\" broken"), rule.brokenTexts())
    }
}
