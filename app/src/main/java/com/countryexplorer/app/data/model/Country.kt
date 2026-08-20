package com.countryexplorer.app.data.model

import com.google.gson.annotations.SerializedName
import java.text.NumberFormat
import java.util.Locale

/**
 * Root Country data model matching the REST Countries API JSON schema.
 */
data class Country(
    @SerializedName("names")
    val names: CountryNames? = null,

    @SerializedName("codes")
    val codes: CountryCodes? = null,

    @SerializedName("capitals")
    val capitals: List<Capital>? = emptyList(),

    @SerializedName("flag")
    val flag: CountryFlag? = null,

    @SerializedName("region")
    val region: String? = null,

    @SerializedName("subregion")
    val subregion: String? = null,

    @SerializedName("population")
    val population: Long? = 0L,

    @SerializedName("borders")
    val borders: List<String>? = emptyList(),

    @SerializedName("calling_codes")
    val callingCodes: List<String>? = emptyList(),

    @SerializedName("currencies")
    val currencies: List<Currency>? = emptyList(),

    @SerializedName("languages")
    val languages: List<Language>? = emptyList()
) {
    // Convenience helper accessors
    val commonName: String
        get() = names?.common?.takeIf { it.isNotBlank() } ?: "Unknown"

    val officialName: String
        get() = names?.official?.takeIf { it.isNotBlank() } ?: commonName

    val alpha2Code: String
        get() = codes?.alpha2?.uppercase() ?: ""

    val alpha3Code: String
        get() = codes?.alpha3?.uppercase() ?: ""

    val primaryCapital: String
        get() = capitals?.firstOrNull()?.name?.takeIf { it.isNotBlank() } ?: "N/A"

    val flagEmoji: String
        get() = flag?.emoji?.takeIf { it.isNotBlank() } ?: "🏳️"

    val flagSvgUrl: String?
        get() = flag?.urlSvg?.takeIf { it.isNotBlank() }

    val flagPngUrl: String?
        get() = flag?.urlPng?.takeIf { it.isNotBlank() }

    val preferredFlagUrl: String?
        get() = flagSvgUrl ?: flagPngUrl

    val formattedPopulation: String
        get() {
            val pop = population ?: 0L
            return NumberFormat.getNumberInstance(Locale.US).format(pop)
        }

    val displayRegion: String
        get() = region?.takeIf { it.isNotBlank() } ?: "Unknown Region"

    val displaySubregion: String
        get() = subregion?.takeIf { it.isNotBlank() } ?: "Unknown Subregion"

    val formattedCurrencies: String
        get() {
            val list = currencies ?: emptyList()
            if (list.isEmpty()) return "None"
            return list.joinToString(", ") { curr ->
                val symbol = curr.symbol?.let { " ($it)" } ?: ""
                "${curr.name ?: curr.code ?: "Unknown"}$symbol"
            }
        }

    val formattedLanguages: String
        get() {
            val list = languages ?: emptyList()
            if (list.isEmpty()) return "None"
            return list.joinToString(", ") { it.name ?: it.bcp47 ?: "Unknown" }
        }

    val formattedCallingCodes: String
        get() {
            val list = callingCodes ?: emptyList()
            if (list.isEmpty()) return "N/A"
            return list.joinToString(", ") { if (it.startsWith("+")) it else "+$it" }
        }
}

/**
 * Common and Official naming variants.
 */
data class CountryNames(
    @SerializedName("common")
    val common: String? = null,

    @SerializedName("official")
    val official: String? = null
)

/**
 * Alpha-2 and Alpha-3 ISO country codes.
 */
data class CountryCodes(
    @SerializedName("alpha_2")
    val alpha2: String? = null,

    @SerializedName("alpha_3")
    val alpha3: String? = null
)

/**
 * Capital city details.
 */
data class Capital(
    @SerializedName("name")
    val name: String? = null
)

/**
 * Country flag metadata including emoji, SVG, and PNG assets.
 */
data class CountryFlag(
    @SerializedName("emoji")
    val emoji: String? = null,

    @SerializedName("url_svg")
    val urlSvg: String? = null,

    @SerializedName("url_png")
    val urlPng: String? = null
)

/**
 * Currency representation.
 */
data class Currency(
    @SerializedName("code")
    val code: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("symbol")
    val symbol: String? = null
)

/**
 * Language representation.
 */
data class Language(
    @SerializedName("name")
    val name: String? = null,

    @SerializedName("bcp47")
    val bcp47: String? = null
)
