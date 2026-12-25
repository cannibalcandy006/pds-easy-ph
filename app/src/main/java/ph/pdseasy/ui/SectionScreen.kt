package ph.pdseasy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import ph.pdseasy.ui.sections.*

@Composable
fun SectionScreen(editor: EditorViewModel, section: Section, onBack: () -> Unit, onOpen: (Section) -> Unit) {
    PdsScaffold(section.title, editor.saveState, onBack) { modifier ->
        val profile = editor.profile ?: return@PdsScaffold
        // A new scroll position and open entry for every section.
        key(section) {
            val open = rememberSaveable { mutableStateOf<String?>(null) }
            LazyColumn(
                modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (section) {
                    Section.PERSONAL -> personalSection(profile.personalInformation) { v ->
                        editor.edit { it.copy(personalInformation = v) }
                    }
                    Section.FAMILY -> familySection(profile.familyBackground, open) { v ->
                        editor.edit { it.copy(familyBackground = v) }
                    }
                    Section.EDUCATION -> educationSection(profile.educationalBackground, open) { v ->
                        editor.edit { it.copy(educationalBackground = v) }
                    }
                    Section.ELIGIBILITY -> eligibilitySection(profile.civilServiceEligibility, open) { v ->
                        editor.edit { it.copy(civilServiceEligibility = v) }
                    }
                    Section.WORK -> workSection(profile.workExperience, open) { v ->
                        editor.edit { it.copy(workExperience = v) }
                    }
                    Section.LEARNING -> learningSection(profile.learningAndDevelopment, open) { v ->
                        editor.edit { it.copy(learningAndDevelopment = v) }
                    }
                    Section.VOLUNTARY -> voluntarySection(profile.voluntaryWork, open) { v ->
                        editor.edit { it.copy(voluntaryWork = v) }
                    }
                    Section.OTHER -> otherSection(
                        profile.specialSkillsAndHobbies,
                        profile.nonAcademicDistinctionsRecognition,
                        profile.membershipInAssociationOrganization,
                        open,
                    ) { a, b, c ->
                        editor.edit {
                            it.copy(
                                specialSkillsAndHobbies = a,
                                nonAcademicDistinctionsRecognition = b,
                                membershipInAssociationOrganization = c,
                            )
                        }
                    }
                    Section.QUESTIONS -> questionsSection(profile.questions) { v ->
                        editor.edit { it.copy(questions = v) }
                    }
                    Section.REFERENCES -> referencesSection(profile.references, open) { v ->
                        editor.edit { it.copy(references = v) }
                    }
                    Section.DECLARATION -> declarationSection(editor, profile)
                    Section.REVIEW -> reviewSection(editor, profile, onOpen)
                }
                Section.entries.getOrNull(section.ordinal + 1)?.let { next ->
                    item(key = "next") { Button(onClick = { onOpen(next) }) { Text("Next: ${next.title}") } }
                }
            }
        }
    }
}
