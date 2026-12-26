package ph.pdseasy.model

/**
 * Other names people may type, keyed by the official workbook entry. They are only used for
 * searching: the list shows, and the profile saves, the official name.
 */
private val SEARCH_ALIASES = mapOf(
    "Burma" to listOf("Myanmar"),
    "Cape Verde" to listOf("Cabo Verde"),
    "Cote d'Ivoire" to listOf("Côte d'Ivoire", "Ivory Coast"),
    "Czech Republic" to listOf("Czechia"),
    "Holy See" to listOf("Vatican City"),
    "Macedonia" to listOf("North Macedonia"),
    "Swaziland" to listOf("Eswatini"),
    "Turkey" to listOf("Türkiye", "Turkiye"),
    "Vietnam" to listOf("Viet Nam"),
)

/** The entries of [countries] whose name or other name contains [query], in the same order. */
fun searchCountries(countries: List<String>, query: String): List<String> {
    val q = query.trim()
    return countries.filter { country ->
        country.contains(q, ignoreCase = true) ||
            SEARCH_ALIASES[country].orEmpty().any { it.contains(q, ignoreCase = true) }
    }
}
