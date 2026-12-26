package ph.pdseasy.ui.sections

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ph.pdseasy.model.*
import ph.pdseasy.ui.components.*

/** Official workbook wording, item 16. */
private const val COUNTRY_LABEL = "Pls. indicate country:"

/** The country list of the official workbook. */
fun countries(context: Context): List<String> =
    context.assets.open("countries.txt").bufferedReader().readLines().filter { it.isNotBlank() }

fun LazyListScope.personalSection(p: PersonalInformation, set: (PersonalInformation) -> Unit) {
    item { Field("1. SURNAME", p.name.surname, { set(p.copy(name = p.name.copy(surname = it))) }) }
    item { Field("2. FIRST NAME", p.name.firstName, { set(p.copy(name = p.name.copy(firstName = it))) }) }
    item { Field("NAME EXTENSION (JR., SR)", p.name.nameExtension, { set(p.copy(name = p.name.copy(nameExtension = it))) }) }
    item { Field("MIDDLE NAME", p.name.middleName, { set(p.copy(name = p.name.copy(middleName = it))) }) }
    item { Field("3. DATE OF BIRTH", p.dateOfBirth, { set(p.copy(dateOfBirth = it)) }, Kind.DATE) }
    item { Field("4. PLACE OF BIRTH", p.placeOfBirth, { set(p.copy(placeOfBirth = it)) }) }
    item { Choice("5. SEX AT BIRTH", SexAtBirth.entries, p.sexAtBirth, { it.label }) { set(p.copy(sexAtBirth = it)) } }
    item { Choice("6. CIVIL STATUS", CivilStatus.entries, p.civilStatus, { it.label }) { set(p.copy(civilStatus = it)) } }
    if (p.civilStatus == CivilStatus.OTHERS) {
        item { Field("Other/s: (specify)", p.civilStatusOthers, { set(p.copy(civilStatusOthers = it)) }) }
    }
    item { Field("7. HEIGHT (m)", p.heightM, { set(p.copy(heightM = it)) }, Kind.NUMBER) }
    item { Field("8. WEIGHT (kg)", p.weightKg, { set(p.copy(weightKg = it)) }, Kind.NUMBER) }
    item { Field("9. BLOOD TYPE", p.bloodType, { set(p.copy(bloodType = it)) }) }
    item { Field("10. UMID ID NO.", p.umidIdNo, { set(p.copy(umidIdNo = it)) }, Kind.ID_NUMBER) }
    item { Field("11. PAG-IBIG ID NO.", p.pagIbigIdNo, { set(p.copy(pagIbigIdNo = it)) }, Kind.ID_NUMBER) }
    item { Field("12. PHILHEALTH NO.", p.philHealthNo, { set(p.copy(philHealthNo = it)) }, Kind.ID_NUMBER) }
    item { Field("13. PhilSys Card Number (PCN)", p.philSysCardNumber, { set(p.copy(philSysCardNumber = it)) }, Kind.ID_NUMBER) }
    item { Field("14. TIN NO.", p.tinNo, { set(p.copy(tinNo = it)) }, Kind.ID_NUMBER) }
    item { Field("15. AGENCY EMPLOYEE NO.", p.agencyEmployeeNo, { set(p.copy(agencyEmployeeNo = it)) }) }
    item { CitizenshipFields(p.citizenship) { set(p.copy(citizenship = it)) } }
    item { Heading("17. RESIDENTIAL ADDRESS") }
    address("res", p.residentialAddress) { set(p.copy(residentialAddress = it)) }
    item { Heading("18. PERMANENT ADDRESS") }
    item {
        var confirming by remember { mutableStateOf(false) }
        val copy = { set(p.copy(permanentAddress = p.residentialAddress)) }
        TextButton(onClick = { if (p.permanentAddress == Address()) copy() else confirming = true }) {
            Text("Copy residential address")
        }
        if (confirming) {
            Confirm("Replace permanent address?", "What you typed there will be replaced.", "Replace", { confirming = false }, copy)
        }
    }
    address("perm", p.permanentAddress) { set(p.copy(permanentAddress = it)) }
    item { Field("19. TELEPHONE NO.", p.telephoneNo, { set(p.copy(telephoneNo = it)) }, Kind.PHONE) }
    item { Field("20. MOBILE NO.", p.mobileNo, { set(p.copy(mobileNo = it)) }, Kind.PHONE) }
    item { Field("21. E-MAIL ADDRESS (if any)", p.emailAddress, { set(p.copy(emailAddress = it)) }, Kind.EMAIL) }
}

private fun LazyListScope.address(key: String, a: Address, set: (Address) -> Unit) {
    item(key = "$key-1") { Field("House/Block/Lot No.", a.houseBlockLotNo, { set(a.copy(houseBlockLotNo = it)) }) }
    item(key = "$key-2") { Field("Street", a.street, { set(a.copy(street = it)) }) }
    item(key = "$key-3") { Field("Subdivision/Village", a.subdivisionVillage, { set(a.copy(subdivisionVillage = it)) }) }
    item(key = "$key-4") { Field("Barangay", a.barangay, { set(a.copy(barangay = it)) }) }
    item(key = "$key-5") { Field("City/Municipality", a.cityMunicipality, { set(a.copy(cityMunicipality = it)) }) }
    item(key = "$key-6") { Field("Province", a.province, { set(a.copy(province = it)) }) }
    item(key = "$key-7") { Field("ZIP CODE", a.zipCode, { set(a.copy(zipCode = it)) }, Kind.PHONE) }
}

@Composable
internal fun CitizenshipFields(c: Citizenship, set: (Citizenship) -> Unit) {
    var picking by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("16. CITIZENSHIP", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Unticked stays null (unanswered).
            FilterChip(c.filipino == true, { set(c.copy(filipino = if (c.filipino == true) null else true)) }, { Text("Filipino") })
            FilterChip(
                c.dualCitizenship == true,
                {
                    set(
                        if (c.dualCitizenship == true) c.copy(dualCitizenship = null, mode = null, country = null)
                        else c.copy(dualCitizenship = true)
                    )
                },
                { Text("Dual Citizenship") },
            )
        }
        if (c.dualCitizenship == true) {
            Text("If holder of dual citizenship, please indicate the details.", style = MaterialTheme.typography.bodySmall)
            Choice(null, CitizenshipMode.entries, c.mode, { it.label }) { set(c.copy(mode = it)) }
            Text(COUNTRY_LABEL, style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = { picking = true }) { Text(c.country ?: "Select country") }
        }
    }
    if (picking) CountryDialog(c.country, onDismiss = { picking = false }) { set(c.copy(country = it)); picking = false }
}

@Composable
private fun CountryDialog(selected: String?, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val context = LocalContext.current
    val all = remember { countries(context) }
    var query by remember { mutableStateOf("") }
    val matches = searchCountries(all, query)
    // Opens at the current choice; a search starts from the top.
    val list = rememberLazyListState(maxOf(0, all.indexOf(selected)))
    LaunchedEffect(query) { if (query.isNotEmpty()) list.scrollToItem(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(COUNTRY_LABEL) },
        text = {
            Column {
                OutlinedTextField(query, { query = it }, label = { Text("Search") }, singleLine = true)
                if (matches.isEmpty()) Text("No matches", Modifier.padding(vertical = 12.dp))
                LazyColumn(Modifier.heightIn(max = 320.dp), state = list) {
                    items(matches) { country ->
                        val chosen = country == selected
                        val colors = MaterialTheme.colorScheme
                        val color = if (chosen) colors.onPrimaryContainer else colors.onSurface
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (chosen) colors.primaryContainer else Color.Transparent)
                                .selectable(selected = chosen) { onPick(country) }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                        ) {
                            Text(country, Modifier.weight(1f), color = color, fontWeight = if (chosen) FontWeight.Bold else null)
                            if (chosen) Text("✓", color = color)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
