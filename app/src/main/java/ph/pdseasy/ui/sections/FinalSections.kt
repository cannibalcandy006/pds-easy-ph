package ph.pdseasy.ui.sections

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ph.pdseasy.data.Photos
import ph.pdseasy.model.*
import ph.pdseasy.ui.EditorViewModel
import ph.pdseasy.ui.components.*

// Question wording is copied from the official workbook, including its spelling.
fun LazyListScope.questionsSection(q: Questions, set: (Questions) -> Unit) {
    item {
        Heading("34. Are you related by consanguinity or affinity to the appointing or recommending authority, or to the chief of bureau or office or to the person who has immediate supervision over you in the Office, Bureau or Department where you will be apppointed,")
    }
    question("34a", "a. within the third degree?", "If Yes, give details", q.q34a) { set(q.copy(q34a = it)) }
    question("34b", "b. within the fourth degree (for Local Government Unit - Career Employees)?", "If YES, give details", q.q34b) { set(q.copy(q34b = it)) }
    question("35a", "35. a. Have you ever been found guilty of any administrative offense?", "If YES, give details", q.q35a) { set(q.copy(q35a = it)) }
    question("35b", "b. Have you been criminally charged before any court?", "If YES, give details", q.q35b) { set(q.copy(q35b = it)) }
    if (q.q35b.yes == true) {
        item(key = "35b-date") { Field("Date Filed", q.q35bDateFiled, { set(q.copy(q35bDateFiled = it)) }, Kind.DATE) }
        item(key = "35b-status") { Field("Status of Case/s", q.q35bStatusOfCases, { set(q.copy(q35bStatusOfCases = it)) }, long = true) }
    }
    question("36", "36. Have you ever been convicted of any crime or violation of any law, decree, ordinance or regulation by any court or tribunal?", "If YES, give details", q.q36) { set(q.copy(q36 = it)) }
    question("37", "37. Have you ever been separated from the service in any of the following modes: resignation, retirement, dropped from the rolls, dismissal, termination, end of term, finished contract or phased out (abolition) in the public or private sector?", "If YES, give details", q.q37) { set(q.copy(q37 = it)) }
    question("38a", "38. a. Have you ever been a candidate in a national or local election held within the last year (except Barangay election)?", "If YES, give details", q.q38a) { set(q.copy(q38a = it)) }
    question("38b", "b. Have you resigned from the government service during the three (3)-month period before the last election to promote/actively campaign for a national or local candidate?", "If YES, give details", q.q38b) { set(q.copy(q38b = it)) }
    question("39", "39. Have you acquired the status of an immigrant or permanent resident of another country?", "If YES, give details (country)", q.q39) { set(q.copy(q39 = it)) }
    item { Heading("40. Pursuant to: (a) Indigenous People's Act (RA 8371); (b) Magna Carta for Disabled Persons (RA 7277, as amended); and (c) Expanded Solo Parents Welfare Act (RA 11861), please answer the following items:") }
    question("40a", "a. Are you a member of any indigenous group?", "If YES, please specify", q.q40a) { set(q.copy(q40a = it)) }
    question("40b", "b. Are you a person with disability?", "If YES, please specify ID No", q.q40b) { set(q.copy(q40b = it)) }
    question("40c", "c. Are you a solo parent?", "If YES, please specify ID No", q.q40c) { set(q.copy(q40c = it)) }
}

private fun LazyListScope.question(key: String, text: String, detailLabel: String, a: Answer, set: (Answer) -> Unit) {
    item(key = key) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text)
            Choice(null, listOf(true, false), a.yes, { if (it) "YES" else "NO" }) { set(a.copy(yes = it)) }
            // Details typed earlier are kept while the answer is changed.
            if (a.yes == true) Field(detailLabel, a.details, { set(a.copy(details = it)) }, long = true)
        }
    }
}

fun LazyListScope.referencesSection(list: List<Reference>, open: MutableState<String?>, set: (List<Reference>) -> Unit) {
    item { Heading("41. REFERENCES (Person not related by consanguinity or affinity to applicant /appointee)") }
    entries(
        "ref", list, open, Capacity.REFERENCES, "Add reference", { Reference() },
        summary = { it.name ?: "Reference" }, onChange = set,
    ) { r, change ->
        Field("NAME (FIRST NAME, MI, SURNAME)", r.name, { change(r.copy(name = it)) })
        Field("OFFICE / RESIDENTIAL ADDRESS", r.officeResidentialAddress, { change(r.copy(officeResidentialAddress = it)) }, long = true)
        Field("CONTACT NO. AND/OR EMAIL", r.contactNoAndOrEmail, { change(r.copy(contactNoAndOrEmail = it)) }, Kind.CONTACT)
    }
}

/** Item 42 of the official workbook (C4). Only its layout spacing is collapsed to single spaces. */
const val DECLARATION_TEXT =
    "I declare under oath that I have personally accomplished this Personal Data Sheet which is a true, correct, " +
        "and complete statement pursuant to the provisions of pertinent laws, rules, and regulations of the Republic " +
        "of the Philippines. I authorize the agency head/authorized representative to verify/validate the contents " +
        "stated herein. I agree that any misrepresentation made in this document and its attachments shall cause the " +
        "filing of administrative/criminal case/s against me."

const val SIGNING_REMINDER =
    "The official Guide requires your e-signature or digital certificate and the date of accomplishment at the " +
        "bottom of every page. Check each page before you submit it."

fun LazyListScope.declarationSection(editor: EditorViewModel, profile: Profile) {
    val id = profile.governmentIssuedId
    fun set(v: GovernmentIssuedId) = editor.edit { it.copy(governmentIssuedId = v) }
    item { Heading("42. Declaration") }
    item(key = "declaration") { Text(DECLARATION_TEXT) }
    item(key = "signing") { Text(SIGNING_REMINDER, style = MaterialTheme.typography.bodyMedium) }
    item { Heading("Government Issued ID") }
    item { Field("Government Issued ID", id.type, { set(id.copy(type = it)) }) }
    item { Field("ID/License/Passport No.", id.idLicensePassportNo, { set(id.copy(idLicensePassportNo = it)) }) }
    item { Field("Date of Issuance", id.dateOfIssuance, { set(id.copy(dateOfIssuance = it)) }, Kind.DATE) }
    item { Field("Place of Issuance", id.placeOfIssuance, { set(id.copy(placeOfIssuance = it)) }) }
    item { DateAccomplished(profile.dateAccomplished) { v -> editor.edit { it.copy(dateAccomplished = v) } } }
    item { PhotoPicker(editor, profile) }
    item {
        Text("Sign, add your thumbmark and take the oath yourself on the finished form. The person administering the oath fills in their own part. The app leaves all of these blank.")
    }
}

@Composable
fun DateAccomplished(value: String?, set: (String?) -> Unit) {
    Column {
        Field("Date Accomplished", value, set, Kind.DATE)
        Text("Entered once and used on every page with entries. You can change it before export.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PhotoPicker(editor: EditorViewModel, profile: Profile) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var failed by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val name = withContext(Dispatchers.IO) { runCatching { Photos.import(context, profile.id, uri) }.getOrNull() }
            failed = name == null
            if (name != null) editor.replacePhoto(context, name)
        }
    }
    var preview by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(profile.photoPath) {
        preview = profile.photoPath?.let { withContext(Dispatchers.IO) { Photos.preview(context, it) } }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Heading("PHOTO")
        Text("Passport-sized (4.5 cm x 3.5 cm), taken within the last 6 months.", style = MaterialTheme.typography.bodySmall)
        preview?.let { Image(it.asImageBitmap(), "Profile photo", Modifier.size(140.dp, 180.dp)) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Text(if (profile.photoPath == null) "Choose photo" else "Change photo")
            }
            if (profile.photoPath != null) TextButton(onClick = { removing = true }) { Text("Remove") }
        }
        if (removing) {
            Confirm("Remove photo?", "The copy kept by the app will be deleted.", "Remove photo", { removing = false }) {
                editor.replacePhoto(context, null)
            }
        }
        if (failed) Text("The photo could not be read.", color = MaterialTheme.colorScheme.error)
    }
}
