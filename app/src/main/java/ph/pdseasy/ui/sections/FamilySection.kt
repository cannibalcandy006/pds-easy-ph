package ph.pdseasy.ui.sections

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.MutableState
import ph.pdseasy.model.*
import ph.pdseasy.ui.components.*

fun LazyListScope.familySection(f: FamilyBackground, open: MutableState<String?>, set: (FamilyBackground) -> Unit) {
    val s = f.spouse
    fun spouse(v: Spouse) = set(f.copy(spouse = v))
    item { Heading("22. SPOUSE") }
    item { Field("SPOUSE'S SURNAME", s.name.surname, { spouse(s.copy(name = s.name.copy(surname = it))) }) }
    item { Field("FIRST NAME", s.name.firstName, { spouse(s.copy(name = s.name.copy(firstName = it))) }) }
    item { Field("NAME EXTENSION (JR., SR)", s.name.nameExtension, { spouse(s.copy(name = s.name.copy(nameExtension = it))) }) }
    item { Field("MIDDLE NAME", s.name.middleName, { spouse(s.copy(name = s.name.copy(middleName = it))) }) }
    item { Field("OCCUPATION", s.occupation, { spouse(s.copy(occupation = it)) }) }
    item { Field("EMPLOYER/BUSINESS NAME", s.employerBusinessName, { spouse(s.copy(employerBusinessName = it)) }, long = true) }
    item { Field("BUSINESS ADDRESS", s.businessAddress, { spouse(s.copy(businessAddress = it)) }, long = true) }
    item { Field("TELEPHONE NO.", s.telephoneNo, { spouse(s.copy(telephoneNo = it)) }, Kind.PHONE) }

    item { Heading("23. NAME of CHILDREN (Write full name and list all)") }
    entries(
        "child", f.children, open, Capacity.CHILDREN, "Add child", { Child() },
        summary = { it.fullName ?: "Child" },
        onChange = { set(f.copy(children = it)) },
    ) { child, change ->
        Field("NAME of CHILD (full name)", child.fullName, { change(child.copy(fullName = it)) })
        Field("DATE OF BIRTH", child.dateOfBirth, { change(child.copy(dateOfBirth = it)) }, Kind.DATE)
    }

    val fa = f.father
    item { Heading("24. FATHER") }
    item { Field("FATHER'S SURNAME", fa.surname, { set(f.copy(father = fa.copy(surname = it))) }) }
    item { Field("FIRST NAME", fa.firstName, { set(f.copy(father = fa.copy(firstName = it))) }) }
    item { Field("NAME EXTENSION (JR., SR)", fa.nameExtension, { set(f.copy(father = fa.copy(nameExtension = it))) }) }
    item { Field("MIDDLE NAME", fa.middleName, { set(f.copy(father = fa.copy(middleName = it))) }) }

    val m = f.mothersMaidenName
    item { Heading("25. MOTHER'S MAIDEN NAME") }
    item { Field("SURNAME", m.surname, { set(f.copy(mothersMaidenName = m.copy(surname = it))) }) }
    item { Field("FIRST NAME", m.firstName, { set(f.copy(mothersMaidenName = m.copy(firstName = it))) }) }
    item { Field("MIDDLE NAME", m.middleName, { set(f.copy(mothersMaidenName = m.copy(middleName = it))) }) }
}
