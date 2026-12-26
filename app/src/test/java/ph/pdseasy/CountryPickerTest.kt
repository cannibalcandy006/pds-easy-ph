package ph.pdseasy

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.assertIsSelected
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.model.Citizenship
import ph.pdseasy.model.searchCountries
import ph.pdseasy.ui.sections.CitizenshipFields
import ph.pdseasy.ui.sections.countries

private const val LABEL = "Pls. indicate country:"

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CountryPickerTest {
    @get:Rule val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val all = countries(context)

    private var value by mutableStateOf(Citizenship())

    private fun show(initial: Citizenship = Citizenship()) {
        value = initial
        compose.setContent { CitizenshipFields(value) { value = it } }
    }

    private fun search(text: String) = compose.onNode(hasSetTextAction()).performTextReplacement(text)
    private fun entry(name: String) = compose.onNode(isSelectable() and hasText(name))

    @Test fun officialListIsUnchangedAndAliasesAreNotEntries() {
        assertEquals(204, all.size)
        assertEquals(204, all.toSet().size)
        listOf("Myanmar", "Eswatini", "North Macedonia", "Czechia").forEach { assertFalse(it, it in all) }
    }

    @Test fun searchIgnoresCaseAndSpacesAndUnderstandsOtherNames() {
        assertEquals(all, searchCountries(all, ""))
        assertEquals(listOf("Japan"), searchCountries(all, "  jApAn "))
        assertEquals(listOf("Burma"), searchCountries(all, "myanmar"))
        assertEquals(listOf("Burma"), searchCountries(all, "Burma"))
        assertEquals(listOf("Swaziland"), searchCountries(all, "Eswatini"))
        assertEquals(listOf("Swaziland"), searchCountries(all, "swazi"))
        assertEquals(listOf("Macedonia"), searchCountries(all, "North Macedonia"))
        assertEquals(listOf("Cote d'Ivoire"), searchCountries(all, "ivory"))
        assertEquals(emptyList<String>(), searchCountries(all, "zzzz"))
    }

    @Test fun nothingIsSelectedByDefault() {
        show()
        compose.onNodeWithText("Dual Citizenship").performClick()
        compose.runOnIdle { assertNull(value.country) }
        compose.onNodeWithText(LABEL).assertExists()
        compose.onNodeWithText("Select country").performClick()
        compose.onNodeWithText("✓").assertDoesNotExist()
        search("phil")
        entry("Philippines").assertExists()
        compose.runOnIdle { assertNull(value.country) }
    }

    @Test fun anAliasSelectsTheOfficialNameAndTheLabelStays() {
        show(Citizenship(dualCitizenship = true))
        compose.onNodeWithText("Select country").performClick()
        search("Myanmar")
        entry("Burma").performClick()
        compose.runOnIdle { assertEquals("Burma", value.country) }
        compose.onNodeWithText(LABEL).assertExists()
        compose.onNodeWithText("Burma").assertExists()
    }

    @Test fun theSelectedCountryIsHighlighted() {
        show(Citizenship(dualCitizenship = true, country = "Japan"))
        compose.onNodeWithText("Japan").performClick()
        entry("Japan").assertIsSelected()
        compose.onNodeWithText("✓").assertExists()
    }

    @Test fun noMatchesIsShownOnlyWhenNothingMatches() {
        show(Citizenship(dualCitizenship = true))
        compose.onNodeWithText("Select country").performClick()
        compose.onNodeWithText("No matches").assertDoesNotExist()
        compose.onNode(hasSetTextAction()).performTextInput("zzzz")
        compose.onNodeWithText("No matches").assertExists()
        search("jap")
        compose.onNodeWithText("No matches").assertDoesNotExist()
        compose.onAllNodesWithText("Japan").assertCountEquals(1)
    }

    @Test fun uncheckingDualCitizenshipClearsTheCountry() {
        show(Citizenship(filipino = true, dualCitizenship = true, country = "Japan"))
        compose.onNodeWithText("Dual Citizenship").performClick()
        compose.runOnIdle { assertEquals(Citizenship(filipino = true), value) }
        compose.onNodeWithText(LABEL).assertDoesNotExist()
    }

    @Test fun selectionAndClearingAreSaved() = runBlocking {
        val app = context as PdsApp
        val id = app.repository.create("Country")
        assertEquals(Citizenship(), app.repository.load(id)!!.personalInformation.citizenship)

        suspend fun save(c: Citizenship) {
            val p = app.repository.load(id)!!
            app.repository.save(p.copy(personalInformation = p.personalInformation.copy(citizenship = c)))
        }
        show(Citizenship(dualCitizenship = true))
        compose.onNodeWithText("Select country").performClick()
        search("Eswatini")
        entry("Swaziland").performClick()
        compose.waitForIdle()
        save(value)
        assertEquals("Swaziland", app.repository.load(id)!!.personalInformation.citizenship.country)

        compose.onNodeWithText("Dual Citizenship").performClick()
        compose.waitForIdle()
        save(value)
        assertNull(app.repository.load(id)!!.personalInformation.citizenship.country)
    }

    @Test fun burmaAndMyanmarBothShowAndSaveTheOfficialName() = runBlocking {
        val app = context as PdsApp
        val id = app.repository.create("Burma")
        show(Citizenship(dualCitizenship = true))
        for (term in listOf("Myanmar", "Burma")) {
            compose.runOnIdle { value = value.copy(country = null) }
            compose.onNodeWithText("Select country").performClick()
            search(term)
            compose.onNode(isSelectable() and hasText("Myanmar")).assertDoesNotExist()
            entry("Burma").performClick()
            compose.onNodeWithText("Burma").assertExists()

            val p = app.repository.load(id)!!
            app.repository.save(p.copy(personalInformation = p.personalInformation.copy(citizenship = value)))
            assertEquals(term, "Burma", app.repository.load(id)!!.personalInformation.citizenship.country)
        }
    }
}
