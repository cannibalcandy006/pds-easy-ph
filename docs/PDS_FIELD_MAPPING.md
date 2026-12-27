# PDS Field Mapping (Milestone 1)

Sources: official workbook `2cafc6d5…68ea` and Guide (see `CSC_PDS_OFFICIAL_REFERENCE.md`), and `model/Profile.kt` at commit `84d0426`.
Generated with a script that checks each property name exists and each text cell is blank and is the top-left of its merged range. **Not opened in Microsoft Excel.**

## Rules that apply to every field
- **Maximum length:** none is specified by the Guide, and the workbook has no data validation. "Width" is the column width of the input area in Excel character units, only a hint of when text may overflow. It is not a limit.
- **Status:** the Guide says no blanks; put N/A if not applicable. So **R** = must be answered or N/A. **IA** = the form says "if any" or "if applicable" (still N/A, not blank). **C** = only when a condition is met. **M** = completed by a person, not the app.
- **Type:** Text, Date (dd/mm/yyyy), Year, Number, Choice. All text is stored as `String?` (null = unanswered).
- **Validation:** only the official formats are listed as official. The app's checks warn and never block saving.
- **Font:** AN = Arial Narrow. Export must keep the cell's existing style.


## I. Personal Information (single entry)

| Official label | Property | Type | Status | Cell | Width | Font / format | Rule or note |
|---|---|---|---|---|---|---|---|
| 1. SURNAME | `personalInformation.name.surname` | Text | R | C1 D10:N10 | 106 | AN 8 |  |
| 2. FIRST NAME | `personalInformation.name.firstName` | Text | R | C1 D11:K11 | 74 | AN 8 |  |
| NAME EXTENSION (JR., SR) | `personalInformation.name.nameExtension` | Text | IA | C1 N11 | 11 | AN 7, wraps | Narrow cell |
| MIDDLE NAME | `personalInformation.name.middleName` | Text | R | C1 D12:N12 | 106 | AN 8 |  |
| 3. DATE OF BIRTH | `personalInformation.dateOfBirth` | Date | R | C1 D13:F14 | 31 | AN 8, wraps | Official: dd/mm/yyyy |
| 4. PLACE OF BIRTH | `personalInformation.placeOfBirth` | Text | R | C1 D15:F15 | 31 | AN 8 |  |
| 6. Other/s (specify) | `personalInformation.civilStatusOthers` | Text | C | C1 E20:F21 | 12 | AN 8 | Guide: be specific |
| 7. HEIGHT (m) | `personalInformation.heightM` | Number | R | C1 D22:F23 | 31 | AN 10 | App: non-negative number |
| 8. WEIGHT (kg) | `personalInformation.weightKg` | Number | R | C1 D24:F24 | 31 | AN 10 | App: non-negative number |
| 9. BLOOD TYPE | `personalInformation.bloodType` | Text | R | C1 D25:F26 | 31 | AN 10 |  |
| 10. UMID ID NO. | `personalInformation.umidIdNo` | Text | R | C1 D27:F28 | 31 | AN 10 | No official format |
| 11. PAG-IBIG ID NO. | `personalInformation.pagIbigIdNo` | Text | R | C1 D29:F30 | 31 | AN 10 | No official format |
| 12. PHILHEALTH NO. | `personalInformation.philHealthNo` | Text | R | C1 D31:F31 | 31 | AN 10 | No official format |
| 13. PhilSys Card Number (PCN) | `personalInformation.philSysCardNumber` | Text | R | C1 D32:F32 | 31 | AN 10 | No official format |
| 14. TIN NO. | `personalInformation.tinNo` | Text | R | C1 D33:F33 | 31 | AN 10 | No official format |
| 15 AGENCY EMPLOYEE NO. | `personalInformation.agencyEmployeeNo` | Text | R | C1 D34:F34 | 31 | AN 10 | Guide: ID number in current agency |
| 17. House/Block/Lot No. | `personalInformation.residentialAddress.houseBlockLotNo` | Text | R | C1 I17:K17 | 25 | AN 8 | Caption is below the input line |
| 17. Street | `personalInformation.residentialAddress.street` | Text | R | C1 L17:N17 | 31 | AN 8 | Caption is below the input line |
| 17. Subdivision/Village | `personalInformation.residentialAddress.subdivisionVillage` | Text | R | C1 I19:K20 | 25 | AN 8 | Caption is below the input line |
| 17. Barangay | `personalInformation.residentialAddress.barangay` | Text | R | C1 L19:N20 | 31 | AN 8 | Caption is below the input line |
| 17. City/Municipality | `personalInformation.residentialAddress.cityMunicipality` | Text | R | C1 I22:K22 | 25 | AN 8 | Caption is below the input line |
| 17. Province | `personalInformation.residentialAddress.province` | Text | R | C1 L22:N22 | 31 | AN 8 | Caption is below the input line |
| 17. ZIP CODE | `personalInformation.residentialAddress.zipCode` | Text | R | C1 I24:N24 | 56 | AN 8, wraps | Caption is below the input line |
| 18. House/Block/Lot No. | `personalInformation.permanentAddress.houseBlockLotNo` | Text | R | C1 I25:K25 | 25 | AN 8 | Caption is below the input line |
| 18. Street | `personalInformation.permanentAddress.street` | Text | R | C1 L25:N25 | 31 | AN 8 | Caption is below the input line |
| 18. Subdivision/Village | `personalInformation.permanentAddress.subdivisionVillage` | Text | R | C1 I27:K27 | 25 | AN 8 | Caption is below the input line |
| 18. Barangay | `personalInformation.permanentAddress.barangay` | Text | R | C1 L27:N27 | 31 | AN 8 | Caption is below the input line |
| 18. City/Municipality | `personalInformation.permanentAddress.cityMunicipality` | Text | R | C1 I29:K29 | 25 | AN 8 | Caption is below the input line |
| 18. Province | `personalInformation.permanentAddress.province` | Text | R | C1 L29:N29 | 31 | AN 9 | Caption is below the input line |
| 18. ZIP CODE | `personalInformation.permanentAddress.zipCode` | Text | R | C1 I31:N31 | 56 | AN 8 | Caption is below the input line |
| 19. TELEPHONE NO. | `personalInformation.telephoneNo` | Text | R | C1 I32:N32 | 56 | AN 8, wraps |  |
| 20. MOBILE NO. | `personalInformation.mobileNo` | Text | R | C1 I33:N33 | 56 | AN 8, wraps |  |
| 21. E-MAIL ADDRESS (if any) | `personalInformation.emailAddress` | Text | IA | C1 I34:N34 | 56 | Arial 11, wraps | App: address pattern |

### Choices (checkboxes and drop-down)
| Official label | Property | Status | Options and linked cells on C1 |
|---|---|---|---|
| 5. SEX AT BIRTH | `personalInformation.sexAtBirth` | R | Male D16, Female E16 |
| 6 CIVIL STATUS | `personalInformation.civilStatus` | R | Single D17, Married E17, Widowed D18, Separated E19, Other/s D20 |
| 16. CITIZENSHIP | `personalInformation.citizenship.filipino`, `.dualCitizenship` | R | Filipino J13, Dual Citizenship K13 |
| (dual citizenship details) | `personalInformation.citizenship.mode` | C | by birth L14, by naturalization M14 |
| Pls. indicate country: | `personalInformation.citizenship.country` | C | Drop-down: list Q11:Q217, selected index J16. Stored by name; match by name after trimming non-breaking spaces |

## II. Family Background (one spouse, father, mother)

| Official label | Property | Type | Status | Cell | Width | Font / format | Rule or note |
|---|---|---|---|---|---|---|---|
| 22. SPOUSE'S SURNAME | `familyBackground.spouse.name.surname` | Text | R | C1 D36:H36 | 50 | AN 10, wraps |  |
| FIRST NAME (spouse) | `familyBackground.spouse.name.firstName` | Text | R | C1 D37:F37 | 31 | AN 10, wraps |  |
| MIDDLE NAME (spouse) | `familyBackground.spouse.name.middleName` | Text | R | C1 D38:H38 | 50 | AN 10, wraps |  |
| NAME EXTENSION (spouse) | `familyBackground.spouse.name.nameExtension` | Text | IA | C1 H37 | 9 | AN 7, wraps | Narrow cell |
| OCCUPATION | `familyBackground.spouse.occupation` | Text | R | C1 D39:H39 | 50 | AN 10, wraps |  |
| EMPLOYER/BUSINESS NAME | `familyBackground.spouse.employerBusinessName` | Text | R | C1 D40:H40 | 50 | AN 10, wraps |  |
| BUSINESS ADDRESS | `familyBackground.spouse.businessAddress` | Text | R | C1 D41:H41 | 50 | Arial 10 |  |
| TELEPHONE NO. (spouse) | `familyBackground.spouse.telephoneNo` | Text | R | C1 D42:H42 | 50 | AN 10, wraps |  |
| 24. FATHER'S SURNAME | `familyBackground.father.surname` | Text | R | C1 D44:H44 | 50 | AN 10, wraps |  |
| FIRST NAME (father) | `familyBackground.father.firstName` | Text | R | C1 D45:F45 | 31 | AN 10, wraps |  |
| MIDDLE NAME (father) | `familyBackground.father.middleName` | Text | R | C1 D46:H46 | 50 | AN 10, wraps |  |
| NAME EXTENSION (father) | `familyBackground.father.nameExtension` | Text | IA | C1 H45 | 9 | AN 7, wraps | Narrow cell |
| 25. MOTHER'S MAIDEN NAME: SURNAME | `familyBackground.mothersMaidenName.surname` | Text | R | C1 D48:H48 | 50 | AN 10 | Name before marriage |
| FIRST NAME (mother) | `familyBackground.mothersMaidenName.firstName` | Text | R | C1 D49:H49 | 50 | AN 10 |  |
| MIDDLE NAME (mother) | `familyBackground.mothersMaidenName.middleName` | Text | R | C1 D50:H50 | 50 | AN 10, wraps |  |

## 23. Children

Property `familyBackground.children`, Room table `child`, one row per entry, ordered by `position`. C1 rows 37-49 (13), then C7 rows 4-23 (20). Capacity 33.

| Official column | Property | Type | Status | C1 | Width | C7 | Width | Font / format on C1 | Rule or note |
|---|---|---|---|---|---|---|---|---|---|
| NAME of CHILDREN | `fullName` | Text | R | I:L | 36 | I:K | 28 | AN 10, wraps | Guide: full names of all children |
| DATE OF BIRTH | `dateOfBirth` | Date | R | M:N | 20 | L | 13 | AN 10, wraps | dd/mm/yyyy |

## III. Educational Background

Property `educationalBackground`, Room table `education`. C1 has one fixed row per level (ELEMENTARY 55, SECONDARY 56, VOCATIONAL / TRADE COURSE 57, COLLEGE 58, GRADUATE STUDIES 59). Extra rows of any level go to C8 rows 6-42 (37), with the level written in A:C. Capacity 42.

| Official column | Property | Type | Status | C1 | Width | C8 | Width | Font / format on C1 | Rule or note |
|---|---|---|---|---|---|---|---|---|---|
| LEVEL | `level` | Choice | R | printed | - | A:C | - | - | Five official levels |
| NAME OF SCHOOL | `nameOfSchool` | Text | R | D:F | 31 | D:F | 25 | AN 8, wraps | Write in full |
| BASIC EDUCATION/DEGREE/COURSE | `basicEducationDegreeCourse` | Text | R | G:I | 29 | G:I | 25 | AN 8, wraps | Write in full; Guide gives wording for elementary and secondary |
| PERIOD OF ATTENDANCE From | `from` | Year | R | J | 8 | J | 8 | AN 9, wraps | yyyy |
| PERIOD OF ATTENDANCE To | `to` | Year | R | K | 8 | K | 8 | AN 9, wraps | yyyy |
| HIGHEST LEVEL/ UNITS EARNED | `highestLevelUnitsEarned` | Text | C | L | 11 | L | 13 | AN 10, wraps | If not graduated |
| YEAR GRADUATED | `yearGraduated` | Year | C | M | 9 | M | 8 | AN 10, wraps | If graduated |
| SCHOLARSHIP/ ACADEMIC HONORS RECEIVED | `scholarshipAcademicHonorsReceived` | Text | IA | N | 11 | N | 8 | AN 10, wraps |  |

## IV. 27. Civil Service Eligibility

Property `civilServiceEligibility`, Room table `eligibility`, one row per entry, ordered by `position`. C2 rows 5-11 (7), then C9 rows 5-28 (24). Capacity 31.

| Official column | Property | Type | Status | C2 | Width | C9 | Width | Font / format on C2 | Rule or note |
|---|---|---|---|---|---|---|---|---|---|
| Eligibility name | `eligibility` | Text | R | A:E | 37 | A:E | 37 | AN 8, wraps | Heading wording differs between C2 and C9 |
| RATING (If Applicable) | `rating` | Text | IA | F | 13 | F | 13 | AN 8, wraps, format `0.0_);\(0.0\)` | Cell has a number format |
| DATE OF EXAMINATION / CONFERMENT | `dateOfExaminationConferment` | Date | R | G:H | 14 | G:H | 13 | AN 8, wraps, format `mm-dd-yy` | Write as text; cell format is month-first |
| PLACE OF EXAMINATION / CONFERMENT | `placeOfExaminationConferment` | Text | R | I:K | 36 | I | 18 | AN 8, wraps, format `mm/dd/yyyy` |  |
| LICENSE NUMBER | `licenseNumber` | Text | IA | L | 11 | J | 11 | AN 8, wraps | Guide: required for RA 1080 licences |
| Date of Validity / Valid Until | `licenseDateOfValidity` | Date | IA | M | 8 | K | 11 | AN 8, wraps, format `mm-dd-yy` | Write as text |

## V. 28. Work Experience (most recent first)

Property `workExperience`, Room table `work_experience`, one row per entry, ordered by `position`. C2 rows 18-41 (24), then C6 rows 7-39 (33). Capacity 57.

| Official column | Property | Type | Status | C2 | Width | C6 | Width | Font / format on C2 | Rule or note |
|---|---|---|---|---|---|---|---|---|---|
| From | `from` | Date | R | A:B | 10 | A:B | 10 | AN 8, wraps, format `d/mm/yyyy;@` | dd/mm/yyyy |
| To | `to` | Date | R | C | 10 | C | 10 | AN 8, wraps, format `d/mm/yyyy;@` | App also accepts "Present" (owner decision; Guide is silent) |
| POSITION TITLE | `positionTitle` | Text | R | D:F | 30 | D:F | 30 | AN 8, wraps | Write in full |
| DEPARTMENT / AGENCY / OFFICE / COMPANY | `departmentAgencyOfficeCompany` | Text | R | G:I | 31 | G:I | 31 | AN 8, wraps | Write in full |
| MONTHLY SALARY | `monthlySalary` | Text | R | J | 8 | J | 8 | AN 8, wraps, format `"₱"#,##0.00` | Guide: figures, e.g. P21,877.00 |
| SALARY/ JOB/ PAY GRADE & STEP | `salaryGradeStep` | Text | IA | K | 10 | K | 9 | AN 8, wraps | Official: 00-0 |
| STATUS OF APPOINTMENT | `statusOfAppointment` | Text | R | L | 11 | L | 11 | AN 8, wraps | e.g. permanent, temporary, casual, contractual |
| GOV'T SERVICE (Y/ N) | `govtService` | Choice (Boolean?) | R | M | 8 | M | 8 | AN 8, wraps | Cannot hold "N/A" |

## 29. Learning and Development (most recent first)

Property `learningAndDevelopment`, Room table `learning_development`, one row per entry, ordered by `position`. C3 rows 5-21 (17), then C5 rows 6-49 (44). Capacity 61.

| Official column | Property | Type | Status | C3 | Width | C5 | Width | Font / format on C3 | Rule or note |
|---|---|---|---|---|---|---|---|---|---|
| TITLE | `title` | Text | R | A:D | 58 | A:D | 79 | AN 9, wraps | Write in full |
| From | `from` | Date | R | E | 10 | E | 10 | AN 9 | dd/mm/yyyy |
| To | `to` | Date | R | F | 10 | F | 10 | AN 9 | dd/mm/yyyy |
| NUMBER OF HOURS | `numberOfHours` | Number | R | G | 10 | G | 10 | AN 9, format `0.0_);\(0.0\)` | Total per program |
| Type of L&D | `typeOfLd` | Text | R | H | 11 | H | 11 | AN 9 | e.g. managerial, supervisory, technical |
| CONDUCTED/ SPONSORED BY | `conductedSponsoredBy` | Text | R | I:K | 34 | I:K | 34 | AN 9, wraps | Write in full |

## 30. Voluntary Work

Property `voluntaryWork`, Room table `voluntary_work`, one row per entry, ordered by `position`. C3 rows 27-35 (9), then C10 rows 6-34 (29). Capacity 38.

| Official column | Property | Type | Status | C3 | Width | C10 | Width | Font / format on C3 | Rule or note |
|---|---|---|---|---|---|---|---|---|---|
| NAME & ADDRESS OF ORGANIZATION | `nameAndAddressOfOrganization` | Text | R | A:D | 58 | A:D | 58 | AN 10, wraps | Write in full |
| From | `from` | Date | R | E | 10 | E | 10 | AN 10 | dd/mm/yyyy |
| To | `to` | Date | R | F | 10 | F | 10 | AN 10 | dd/mm/yyyy; ongoing work not addressed |
| NUMBER OF HOURS | `numberOfHours` | Number | R | G | 10 | G | 10 | AN 10, format `0.0_);\(0.0\)` |  |
| POSITION / NATURE OF WORK | `positionNatureOfWork` | Text | R | H:K | 45 | H:K | 45 | AN 10 |  |

## VIII. Other Information

Room table `other_information` (`kind`, `position`, `text`). C3 rows 39-45 (7), then C11 rows 4-34 (31). Capacity 38 per list. Type Text, status R.

| Official column | Property | C3 | C11 |
|---|---|---|---|
| 31. SPECIAL SKILLS and HOBBIES | `specialSkillsAndHobbies` | A:B | A:B |
| 32. NON-ACADEMIC DISTINCTIONS / RECOGNITION | `nonAcademicDistinctionsRecognition` | C:H | C:H |
| 33. MEMBERSHIP IN ASSOCIATION/ORGANIZATION | `membershipInAssociationOrganization` | I:K | I:K |

## Questions 34-40 (C4)

Each is `Answer(yes: Boolean?, details: String?)` under `questions`. Status: YES/NO is R; details are C (when YES).

| Item | Property | YES | NO | Details cell |
|---|---|---|---|---|
| 34 a | `questions.q34a` | H3 | J3 | I6:M6 |
| 34 b | `questions.q34b` | H8 | J8 | I11:M11 |
| 35 a | `questions.q35a` | H13 | J13 | I15:M15 |
| 35 b | `questions.q35b` | H18 | J18 | L19:M19 |
| 36 | `questions.q36` | H23 | J23 | I25:M25 |
| 37 | `questions.q37` | H27 | J27 | I29:M29 |
| 38 a | `questions.q38a` | H31 | J31 | L32:M32 |
| 38 b | `questions.q38b` | H34 | J34 | L35:M35 |
| 39 (country) | `questions.q39` | H37 | J37 | I39:M39 |
| 40 a (specify) | `questions.q40a` | H43 | J43 | M44 |
| 40 b (ID No) | `questions.q40b` | H45 | J45 | M46 |
| 40 c (ID No) | `questions.q40c` | H47 | J47 | M48 |

## 35 b extra fields

| Official label | Property | Type | Status | Cell | Width | Font / format | Rule or note |
|---|---|---|---|---|---|---|---|
| Date Filed | `questions.q35bDateFiled` | Date | C | C4 L20:M20 | 24 | AN 10, wraps, format `mm-dd-yy` | Write as text; cell format is month-first |
| Status of Case/s | `questions.q35bStatusOfCases` | Text | C | C4 L21:M21 | 24 | AN 10, wraps |  |

**34 a/b checkbox cells are unverified** and block Excel export.

## 41. References (up to 3)

Room table `reference_person`. C4 rows 52-54. Status R.

| Official column | Property | Cells | Rule |
|---|---|---|---|
| NAME | `references[].name` | A:F | Guide: FIRST NAME, MI, SURNAME |
| OFFICE / RESIDENTIAL ADDRESS | `references[].officeResidentialAddress` | G |  |
| CONTACT NO. AND/OR EMAIL | `references[].contactNoAndOrEmail` | H:J | Mobile, landline and/or email |

## 42. Government ID

| Official label | Property | Type | Status | Cell | Width | Font / format | Rule or note |
|---|---|---|---|---|---|---|---|
| Government Issued ID | `governmentIssuedId.type` | Text | R | C4 D61:E61 | 21 | AN 8 | Passport, GSIS, SSS, PRC, etc. |
| ID/License/Passport No. | `governmentIssuedId.idLicensePassportNo` | Text | R | C4 D62:E63 | 21 | AN 8 |  |
| Date/Place of Issuance (date) | `governmentIssuedId.dateOfIssuance` | Date | R | C4 D64:E65 | 21 | AN 8 | One cell for both; join format not specified |
| Date/Place of Issuance (place) | `governmentIssuedId.placeOfIssuance` | Text | R | C4 D64:E65 | 21 | AN 8 | Same cell |

## Declaration, signature and photo
| Item | Property | Status | Location | Note |
|---|---|---|---|---|
| Declaration under oath (item 42 text) | none (printed) | - | C4 row 55 | |
| PHOTO | `photoPath` | R | C4 box above L56 | 4.5 x 3.5 cm, unfiltered, taken within 6 months |
| Signature / e-signature | not stored | M | every page | Guide: on every page |
| Date Accomplished | `dateAccomplished` | R | C4 G64 and every used page | Entered once for C4; not copied to other pages without owner approval and a verified official requirement |
| Right Thumbmark | not stored | M | C4 above L65 | Guide: for those unable to sign |
| SUBSCRIBED AND SWORN, Person Administering Oath | not stored | M | C4 rows 67-69 | Left blank |

Signature / date cells: C1 D61/L61, C2 D43/J43, C3 C47/I47, C4 G60/G64, C5 C50/H50, C6 D40/I40, C7 C24/I24, C8 D43/L43, C9 D29/I29, C10 C35/I35, C11 C35/H35.

## Not mapped: Work Experience Sheet
The Guide requires it for vacancy applications. It is not in the workbook and its current official file has not been obtained, so no fields are mapped.

## App-only properties (never exported)
`id`, `profileName`, `schemaVersion`, `formRevision`, and `updatedAt` in the database.

