package com.countryexplorer.app.data.repository

import com.countryexplorer.app.data.model.Capital
import com.countryexplorer.app.data.model.Country
import com.countryexplorer.app.data.model.CountryCodes
import com.countryexplorer.app.data.model.CountryFlag
import com.countryexplorer.app.data.model.CountryNames
import com.countryexplorer.app.data.model.Currency
import com.countryexplorer.app.data.model.Language
import com.countryexplorer.app.data.remote.CountryApiClient
import com.countryexplorer.app.data.remote.CountryApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Repository interface for managing Country data operations.
 */
interface CountryRepository {
    fun getCountries(): Flow<Result<List<Country>>>
    fun getCountryByAlpha2(code: String): Flow<Result<Country>>
}

/**
 * Concrete implementation of CountryRepository handling network requests and fallback seed data.
 */
class CountryRepositoryImpl(
    private val apiService: CountryApiService = CountryApiClient.apiService
) : CountryRepository {

    // In-memory cache for fast lookups & offline resilience
    private val countryCache = mutableMapOf<String, Country>()

    override fun getCountries(): Flow<Result<List<Country>>> = flow {
        try {
            val response = apiService.getAllCountries()
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                val countries = response.body()!!
                countries.forEach { country ->
                    country.codes?.alpha2?.let { countryCache[it.uppercase()] = country }
                    country.codes?.alpha3?.let { countryCache[it.uppercase()] = country }
                }
                emit(Result.success(countries))
            } else {
                // If the remote endpoint is unavailable or returns non-200, use the bundled seed dataset
                val fallbackList = getSeedCountries()
                fallbackList.forEach { country ->
                    country.codes?.alpha2?.let { countryCache[it.uppercase()] = country }
                    country.codes?.alpha3?.let { countryCache[it.uppercase()] = country }
                }
                emit(Result.success(fallbackList))
            }
        } catch (e: Exception) {
            // In case of network timeout or connection failure, return fallback countries
            val fallbackList = getSeedCountries()
            if (countryCache.isEmpty()) {
                fallbackList.forEach { country ->
                    country.codes?.alpha2?.let { countryCache[it.uppercase()] = country }
                    country.codes?.alpha3?.let { countryCache[it.uppercase()] = country }
                }
            }
            if (countryCache.isNotEmpty()) {
                emit(Result.success(countryCache.values.distinctBy { it.alpha2Code }))
            } else {
                emit(Result.failure(e))
            }
        }
    }.flowOn(Dispatchers.IO)

    override fun getCountryByAlpha2(code: String): Flow<Result<Country>> = flow {
        val upperCode = code.trim().uppercase()

        // 1. Check local cache first
        countryCache[upperCode]?.let { cachedCountry ->
            emit(Result.success(cachedCountry))
        }

        // 2. Query network endpoint
        try {
            val response = apiService.getCountryByAlpha2(upperCode)
            if (response.isSuccessful && response.body() != null) {
                val country = response.body()!!
                country.codes?.alpha2?.let { countryCache[it.uppercase()] = country }
                country.codes?.alpha3?.let { countryCache[it.uppercase()] = country }
                emit(Result.success(country))
            } else {
                // If API code endpoint 404s, search cached / seed by alpha-2 or alpha-3
                val fallbackCountry = findInSeed(upperCode)
                if (fallbackCountry != null) {
                    emit(Result.success(fallbackCountry))
                } else {
                    emit(Result.failure(Exception("Country with code '$upperCode' not found (HTTP ${response.code()})")))
                }
            }
        } catch (e: Exception) {
            val fallbackCountry = findInSeed(upperCode)
            if (fallbackCountry != null) {
                emit(Result.success(fallbackCountry))
            } else {
                emit(Result.failure(e))
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun findInSeed(code: String): Country? {
        val upper = code.trim().uppercase()
        return getSeedCountries().firstOrNull {
            it.codes?.alpha2?.uppercase() == upper ||
            it.codes?.alpha3?.uppercase() == upper ||
            it.commonName.uppercase() == upper
        }
    }

    /**
     * Bundled production-quality seed dataset matching the exact API JSON structure.
     */
    private fun getSeedCountries(): List<Country> = listOf(
        Country(
            names = CountryNames(common = "Canada", official = "Canada"),
            codes = CountryCodes(alpha2 = "CA", alpha3 = "CAN"),
            capitals = listOf(Capital("Ottawa")),
            flag = CountryFlag(
                emoji = "🇨🇦",
                urlSvg = "https://flags.restcountries.com/v5/svg/ca.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ca.png"
            ),
            region = "Americas",
            subregion = "North America",
            population = 38005238L,
            borders = listOf("USA"),
            callingCodes = listOf("1"),
            currencies = listOf(Currency(code = "CAD", name = "Canadian dollar", symbol = "$")),
            languages = listOf(Language(name = "English", bcp47 = "en"), Language(name = "French", bcp47 = "fr"))
        ),
        Country(
            names = CountryNames(common = "United States", official = "United States of America"),
            codes = CountryCodes(alpha2 = "US", alpha3 = "USA"),
            capitals = listOf(Capital("Washington, D.C.")),
            flag = CountryFlag(
                emoji = "🇺🇸",
                urlSvg = "https://flags.restcountries.com/v5/svg/us.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/us.png"
            ),
            region = "Americas",
            subregion = "North America",
            population = 331893745L,
            borders = listOf("CAN", "MEX"),
            callingCodes = listOf("1"),
            currencies = listOf(Currency(code = "USD", name = "United States dollar", symbol = "$")),
            languages = listOf(Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Germany", official = "Federal Republic of Germany"),
            codes = CountryCodes(alpha2 = "DE", alpha3 = "DEU"),
            capitals = listOf(Capital("Berlin")),
            flag = CountryFlag(
                emoji = "🇩🇪",
                urlSvg = "https://flags.restcountries.com/v5/svg/de.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/de.png"
            ),
            region = "Europe",
            subregion = "Western Europe",
            population = 83240525L,
            borders = listOf("AUT", "BEL", "CZE", "DNK", "FRA", "LUX", "NLD", "POL", "CHE"),
            callingCodes = listOf("49"),
            currencies = listOf(Currency(code = "EUR", name = "Euro", symbol = "€")),
            languages = listOf(Language(name = "German", bcp47 = "de"))
        ),
        Country(
            names = CountryNames(common = "Japan", official = "Japan"),
            codes = CountryCodes(alpha2 = "JP", alpha3 = "JPN"),
            capitals = listOf(Capital("Tokyo")),
            flag = CountryFlag(
                emoji = "🇯🇵",
                urlSvg = "https://flags.restcountries.com/v5/svg/jp.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/jp.png"
            ),
            region = "Asia",
            subregion = "Eastern Asia",
            population = 125836021L,
            borders = emptyList(),
            callingCodes = listOf("81"),
            currencies = listOf(Currency(code = "JPY", name = "Japanese yen", symbol = "¥")),
            languages = listOf(Language(name = "Japanese", bcp47 = "ja"))
        ),
        Country(
            names = CountryNames(common = "United Kingdom", official = "United Kingdom of Great Britain and Northern Ireland"),
            codes = CountryCodes(alpha2 = "GB", alpha3 = "GBR"),
            capitals = listOf(Capital("London")),
            flag = CountryFlag(
                emoji = "🇬🇧",
                urlSvg = "https://flags.restcountries.com/v5/svg/gb.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/gb.png"
            ),
            region = "Europe",
            subregion = "Northern Europe",
            population = 67215293L,
            borders = listOf("IRL"),
            callingCodes = listOf("44"),
            currencies = listOf(Currency(code = "GBP", name = "British pound", symbol = "£")),
            languages = listOf(Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "France", official = "French Republic"),
            codes = CountryCodes(alpha2 = "FR", alpha3 = "FRA"),
            capitals = listOf(Capital("Paris")),
            flag = CountryFlag(
                emoji = "🇫🇷",
                urlSvg = "https://flags.restcountries.com/v5/svg/fr.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/fr.png"
            ),
            region = "Europe",
            subregion = "Western Europe",
            population = 67391582L,
            borders = listOf("AND", "BEL", "DEU", "ITA", "LUX", "MCO", "ESP", "CHE"),
            callingCodes = listOf("33"),
            currencies = listOf(Currency(code = "EUR", name = "Euro", symbol = "€")),
            languages = listOf(Language(name = "French", bcp47 = "fr"))
        ),
        Country(
            names = CountryNames(common = "Australia", official = "Commonwealth of Australia"),
            codes = CountryCodes(alpha2 = "AU", alpha3 = "AUS"),
            capitals = listOf(Capital("Canberra")),
            flag = CountryFlag(
                emoji = "🇦🇺",
                urlSvg = "https://flags.restcountries.com/v5/svg/au.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/au.png"
            ),
            region = "Oceania",
            subregion = "Australia and New Zealand",
            population = 25687041L,
            borders = emptyList(),
            callingCodes = listOf("61"),
            currencies = listOf(Currency(code = "AUD", name = "Australian dollar", symbol = "$")),
            languages = listOf(Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Brazil", official = "Federative Republic of Brazil"),
            codes = CountryCodes(alpha2 = "BR", alpha3 = "BRA"),
            capitals = listOf(Capital("Brasília")),
            flag = CountryFlag(
                emoji = "🇧🇷",
                urlSvg = "https://flags.restcountries.com/v5/svg/br.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/br.png"
            ),
            region = "Americas",
            subregion = "South America",
            population = 212559409L,
            borders = listOf("ARG", "BOL", "COL", "GUF", "GUY", "PRY", "PER", "SUR", "URY", "VEN"),
            callingCodes = listOf("55"),
            currencies = listOf(Currency(code = "BRL", name = "Brazilian real", symbol = "R$")),
            languages = listOf(Language(name = "Portuguese", bcp47 = "pt"))
        ),
        Country(
            names = CountryNames(common = "India", official = "Republic of India"),
            codes = CountryCodes(alpha2 = "IN", alpha3 = "IND"),
            capitals = listOf(Capital("New Delhi")),
            flag = CountryFlag(
                emoji = "🇮🇳",
                urlSvg = "https://flags.restcountries.com/v5/svg/in.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/in.png"
            ),
            region = "Asia",
            subregion = "Southern Asia",
            population = 1380004385L,
            borders = listOf("BGD", "BTN", "CHN", "MMR", "NPL", "PAK"),
            callingCodes = listOf("91"),
            currencies = listOf(Currency(code = "INR", name = "Indian rupee", symbol = "₹")),
            languages = listOf(Language(name = "Hindi", bcp47 = "hi"), Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "South Africa", official = "Republic of South Africa"),
            codes = CountryCodes(alpha2 = "ZA", alpha3 = "ZAF"),
            capitals = listOf(Capital("Pretoria")),
            flag = CountryFlag(
                emoji = "🇿🇦",
                urlSvg = "https://flags.restcountries.com/v5/svg/za.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/za.png"
            ),
            region = "Africa",
            subregion = "Southern Africa",
            population = 59308690L,
            borders = listOf("BWA", "LSO", "MOZ", "NAM", "SWZ", "ZWE"),
            callingCodes = listOf("27"),
            currencies = listOf(Currency(code = "ZAR", name = "South African rand", symbol = "R")),
            languages = listOf(Language(name = "Afrikaans", bcp47 = "af"), Language(name = "English", bcp47 = "en"), Language(name = "isiZulu", bcp47 = "zu"))
        ),
        Country(
            names = CountryNames(common = "Italy", official = "Italian Republic"),
            codes = CountryCodes(alpha2 = "IT", alpha3 = "ITA"),
            capitals = listOf(Capital("Rome")),
            flag = CountryFlag(
                emoji = "🇮🇹",
                urlSvg = "https://flags.restcountries.com/v5/svg/it.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/it.png"
            ),
            region = "Europe",
            subregion = "Southern Europe",
            population = 59554023L,
            borders = listOf("AUT", "FRA", "SMR", "SVN", "CHE", "VAT"),
            callingCodes = listOf("39"),
            currencies = listOf(Currency(code = "EUR", name = "Euro", symbol = "€")),
            languages = listOf(Language(name = "Italian", bcp47 = "it"))
        ),
        Country(
            names = CountryNames(common = "Mexico", official = "United Mexican States"),
            codes = CountryCodes(alpha2 = "MX", alpha3 = "MEX"),
            capitals = listOf(Capital("Mexico City")),
            flag = CountryFlag(
                emoji = "🇲🇽",
                urlSvg = "https://flags.restcountries.com/v5/svg/mx.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/mx.png"
            ),
            region = "Americas",
            subregion = "North America",
            population = 128932753L,
            borders = listOf("BLZ", "GTM", "USA"),
            callingCodes = listOf("52"),
            currencies = listOf(Currency(code = "MXN", name = "Mexican peso", symbol = "$")),
            languages = listOf(Language(name = "Spanish", bcp47 = "es"))
        ),
        Country(
            names = CountryNames(common = "Egypt", official = "Arab Republic of Egypt"),
            codes = CountryCodes(alpha2 = "EG", alpha3 = "EGY"),
            capitals = listOf(Capital("Cairo")),
            flag = CountryFlag(
                emoji = "🇪🇬",
                urlSvg = "https://flags.restcountries.com/v5/svg/eg.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/eg.png"
            ),
            region = "Africa",
            subregion = "Northern Africa",
            population = 102334403L,
            borders = listOf("ISR", "LBY", "PSE", "SDN"),
            callingCodes = listOf("20"),
            currencies = listOf(Currency(code = "EGP", name = "Egyptian pound", symbol = "E£")),
            languages = listOf(Language(name = "Arabic", bcp47 = "ar"))
        ),
        Country(
            names = CountryNames(common = "South Korea", official = "Republic of Korea"),
            codes = CountryCodes(alpha2 = "KR", alpha3 = "KOR"),
            capitals = listOf(Capital("Seoul")),
            flag = CountryFlag(
                emoji = "🇰🇷",
                urlSvg = "https://flags.restcountries.com/v5/svg/kr.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/kr.png"
            ),
            region = "Asia",
            subregion = "Eastern Asia",
            population = 51780579L,
            borders = listOf("PRK"),
            callingCodes = listOf("82"),
            currencies = listOf(Currency(code = "KRW", name = "South Korean won", symbol = "₩")),
            languages = listOf(Language(name = "Korean", bcp47 = "ko"))
        ),
        Country(
            names = CountryNames(common = "China", official = "People's Republic of China"),
            codes = CountryCodes(alpha2 = "CN", alpha3 = "CHN"),
            capitals = listOf(Capital("Beijing")),
            flag = CountryFlag(
                emoji = "🇨🇳",
                urlSvg = "https://flags.restcountries.com/v5/svg/cn.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/cn.png"
            ),
            region = "Asia",
            subregion = "Eastern Asia",
            population = 1412000000L,
            borders = listOf("AFG", "BTN", "MMR", "HKG", "IND", "KAZ", "PRK", "KGZ", "LAO", "MAC", "MNG", "NPL", "PAK", "RUS", "TJK", "VNM"),
            callingCodes = listOf("86"),
            currencies = listOf(Currency(code = "CNY", name = "Chinese yuan", symbol = "¥")),
            languages = listOf(Language(name = "Chinese", bcp47 = "zh"))
        ),
        Country(
            names = CountryNames(common = "Indonesia", official = "Republic of Indonesia"),
            codes = CountryCodes(alpha2 = "ID", alpha3 = "IDN"),
            capitals = listOf(Capital("Jakarta")),
            flag = CountryFlag(
                emoji = "🇮🇩",
                urlSvg = "https://flags.restcountries.com/v5/svg/id.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/id.png"
            ),
            region = "Asia",
            subregion = "South-Eastern Asia",
            population = 273523615L,
            borders = listOf("MYS", "PNG", "TLS"),
            callingCodes = listOf("62"),
            currencies = listOf(Currency(code = "IDR", name = "Indonesian rupiah", symbol = "Rp")),
            languages = listOf(Language(name = "Indonesian", bcp47 = "id"))
        ),
        Country(
            names = CountryNames(common = "Saudi Arabia", official = "Kingdom of Saudi Arabia"),
            codes = CountryCodes(alpha2 = "SA", alpha3 = "SAU"),
            capitals = listOf(Capital("Riyadh")),
            flag = CountryFlag(
                emoji = "🇸🇦",
                urlSvg = "https://flags.restcountries.com/v5/svg/sa.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/sa.png"
            ),
            region = "Asia",
            subregion = "Western Asia",
            population = 34813871L,
            borders = listOf("IRQ", "JOR", "KWT", "OMN", "QAT", "ARE", "YEM"),
            callingCodes = listOf("966"),
            currencies = listOf(Currency(code = "SAR", name = "Saudi riyal", symbol = "ر.س")),
            languages = listOf(Language(name = "Arabic", bcp47 = "ar"))
        ),
        Country(
            names = CountryNames(common = "United Arab Emirates", official = "United Arab Emirates"),
            codes = CountryCodes(alpha2 = "AE", alpha3 = "ARE"),
            capitals = listOf(Capital("Abu Dhabi")),
            flag = CountryFlag(
                emoji = "🇦🇪",
                urlSvg = "https://flags.restcountries.com/v5/svg/ae.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ae.png"
            ),
            region = "Asia",
            subregion = "Western Asia",
            population = 9890402L,
            borders = listOf("OMN", "SAU"),
            callingCodes = listOf("971"),
            currencies = listOf(Currency(code = "AED", name = "United Arab Emirates dirham", symbol = "د.إ")),
            languages = listOf(Language(name = "Arabic", bcp47 = "ar"))
        ),
        Country(
            names = CountryNames(common = "Singapore", official = "Republic of Singapore"),
            codes = CountryCodes(alpha2 = "SG", alpha3 = "SGP"),
            capitals = listOf(Capital("Singapore")),
            flag = CountryFlag(
                emoji = "🇸🇬",
                urlSvg = "https://flags.restcountries.com/v5/svg/sg.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/sg.png"
            ),
            region = "Asia",
            subregion = "South-Eastern Asia",
            population = 5685807L,
            borders = emptyList(),
            callingCodes = listOf("65"),
            currencies = listOf(Currency(code = "SGD", name = "Singapore dollar", symbol = "$")),
            languages = listOf(Language(name = "English", bcp47 = "en"), Language(name = "Malay", bcp47 = "ms"), Language(name = "Chinese", bcp47 = "zh"), Language(name = "Tamil", bcp47 = "ta"))
        ),
        Country(
            names = CountryNames(common = "Thailand", official = "Kingdom of Thailand"),
            codes = CountryCodes(alpha2 = "TH", alpha3 = "THA"),
            capitals = listOf(Capital("Bangkok")),
            flag = CountryFlag(
                emoji = "🇹🇭",
                urlSvg = "https://flags.restcountries.com/v5/svg/th.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/th.png"
            ),
            region = "Asia",
            subregion = "South-Eastern Asia",
            population = 69799978L,
            borders = listOf("MMR", "KHM", "LAO", "MYS"),
            callingCodes = listOf("66"),
            currencies = listOf(Currency(code = "THB", name = "Thai baht", symbol = "฿")),
            languages = listOf(Language(name = "Thai", bcp47 = "th"))
        ),
        Country(
            names = CountryNames(common = "Vietnam", official = "Socialist Republic of Vietnam"),
            codes = CountryCodes(alpha2 = "VN", alpha3 = "VNM"),
            capitals = listOf(Capital("Hanoi")),
            flag = CountryFlag(
                emoji = "🇻🇳",
                urlSvg = "https://flags.restcountries.com/v5/svg/vn.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/vn.png"
            ),
            region = "Asia",
            subregion = "South-Eastern Asia",
            population = 97338579L,
            borders = listOf("KHM", "CHN", "LAO"),
            callingCodes = listOf("84"),
            currencies = listOf(Currency(code = "VND", name = "Vietnamese đồng", symbol = "₫")),
            languages = listOf(Language(name = "Vietnamese", bcp47 = "vi"))
        ),
        Country(
            names = CountryNames(common = "Malaysia", official = "Malaysia"),
            codes = CountryCodes(alpha2 = "MY", alpha3 = "MYS"),
            capitals = listOf(Capital("Kuala Lumpur")),
            flag = CountryFlag(
                emoji = "🇲🇾",
                urlSvg = "https://flags.restcountries.com/v5/svg/my.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/my.png"
            ),
            region = "Asia",
            subregion = "South-Eastern Asia",
            population = 32365999L,
            borders = listOf("BRN", "IDN", "THA"),
            callingCodes = listOf("60"),
            currencies = listOf(Currency(code = "MYR", name = "Malaysian ringgit", symbol = "RM")),
            languages = listOf(Language(name = "Malay", bcp47 = "ms"))
        ),
        Country(
            names = CountryNames(common = "Philippines", official = "Republic of the Philippines"),
            codes = CountryCodes(alpha2 = "PH", alpha3 = "PHL"),
            capitals = listOf(Capital("Manila")),
            flag = CountryFlag(
                emoji = "🇵🇭",
                urlSvg = "https://flags.restcountries.com/v5/svg/ph.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ph.png"
            ),
            region = "Asia",
            subregion = "South-Eastern Asia",
            population = 109581078L,
            borders = emptyList(),
            callingCodes = listOf("63"),
            currencies = listOf(Currency(code = "PHP", name = "Philippine peso", symbol = "₱")),
            languages = listOf(Language(name = "Filipino", bcp47 = "fil"), Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Pakistan", official = "Islamic Republic of Pakistan"),
            codes = CountryCodes(alpha2 = "PK", alpha3 = "PAK"),
            capitals = listOf(Capital("Islamabad")),
            flag = CountryFlag(
                emoji = "🇵🇰",
                urlSvg = "https://flags.restcountries.com/v5/svg/pk.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/pk.png"
            ),
            region = "Asia",
            subregion = "Southern Asia",
            population = 220892340L,
            borders = listOf("AFG", "CHN", "IND", "IRN"),
            callingCodes = listOf("92"),
            currencies = listOf(Currency(code = "PKR", name = "Pakistani rupee", symbol = "₨")),
            languages = listOf(Language(name = "Urdu", bcp47 = "ur"), Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Bangladesh", official = "People's Republic of Bangladesh"),
            codes = CountryCodes(alpha2 = "BD", alpha3 = "BGD"),
            capitals = listOf(Capital("Dhaka")),
            flag = CountryFlag(
                emoji = "🇧🇩",
                urlSvg = "https://flags.restcountries.com/v5/svg/bd.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/bd.png"
            ),
            region = "Asia",
            subregion = "Southern Asia",
            population = 164689383L,
            borders = listOf("MMR", "IND"),
            callingCodes = listOf("880"),
            currencies = listOf(Currency(code = "BDT", name = "Bangladeshi taka", symbol = "৳")),
            languages = listOf(Language(name = "Bengali", bcp47 = "bn"))
        ),
        Country(
            names = CountryNames(common = "Sri Lanka", official = "Democratic Socialist Republic of Sri Lanka"),
            codes = CountryCodes(alpha2 = "LK", alpha3 = "LKA"),
            capitals = listOf(Capital("Sri Jayawardenepura Kotte")),
            flag = CountryFlag(
                emoji = "🇱🇰",
                urlSvg = "https://flags.restcountries.com/v5/svg/lk.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/lk.png"
            ),
            region = "Asia",
            subregion = "Southern Asia",
            population = 21919000L,
            borders = emptyList(),
            callingCodes = listOf("94"),
            currencies = listOf(Currency(code = "LKR", name = "Sri Lankan rupee", symbol = "Rs")),
            languages = listOf(Language(name = "Sinhala", bcp47 = "si"), Language(name = "Tamil", bcp47 = "ta"))
        ),
        Country(
            names = CountryNames(common = "Nepal", official = "Federal Democratic Republic of Nepal"),
            codes = CountryCodes(alpha2 = "NP", alpha3 = "NPL"),
            capitals = listOf(Capital("Kathmandu")),
            flag = CountryFlag(
                emoji = "🇳🇵",
                urlSvg = "https://flags.restcountries.com/v5/svg/np.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/np.png"
            ),
            region = "Asia",
            subregion = "Southern Asia",
            population = 29136808L,
            borders = listOf("CHN", "IND"),
            callingCodes = listOf("977"),
            currencies = listOf(Currency(code = "NPR", name = "Nepalese rupee", symbol = "₨")),
            languages = listOf(Language(name = "Nepali", bcp47 = "ne"))
        ),
        Country(
            names = CountryNames(common = "Qatar", official = "State of Qatar"),
            codes = CountryCodes(alpha2 = "QA", alpha3 = "QAT"),
            capitals = listOf(Capital("Doha")),
            flag = CountryFlag(
                emoji = "🇶🇦",
                urlSvg = "https://flags.restcountries.com/v5/svg/qa.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/qa.png"
            ),
            region = "Asia",
            subregion = "Western Asia",
            population = 2881053L,
            borders = listOf("SAU"),
            callingCodes = listOf("974"),
            currencies = listOf(Currency(code = "QAR", name = "Qatari riyal", symbol = "ر.ق")),
            languages = listOf(Language(name = "Arabic", bcp47 = "ar"))
        ),
        Country(
            names = CountryNames(common = "Nigeria", official = "Federal Republic of Nigeria"),
            codes = CountryCodes(alpha2 = "NG", alpha3 = "NGA"),
            capitals = listOf(Capital("Abuja")),
            flag = CountryFlag(
                emoji = "🇳🇬",
                urlSvg = "https://flags.restcountries.com/v5/svg/ng.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ng.png"
            ),
            region = "Africa",
            subregion = "Western Africa",
            population = 206139589L,
            borders = listOf("BEN", "CMR", "TCD", "NER"),
            callingCodes = listOf("234"),
            currencies = listOf(Currency(code = "NGN", name = "Nigerian naira", symbol = "₦")),
            languages = listOf(Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Kenya", official = "Republic of Kenya"),
            codes = CountryCodes(alpha2 = "KE", alpha3 = "KEN"),
            capitals = listOf(Capital("Nairobi")),
            flag = CountryFlag(
                emoji = "🇰🇪",
                urlSvg = "https://flags.restcountries.com/v5/svg/ke.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ke.png"
            ),
            region = "Africa",
            subregion = "Eastern Africa",
            population = 53771296L,
            borders = listOf("ETH", "SOM", "SSD", "TZA", "UGA"),
            callingCodes = listOf("254"),
            currencies = listOf(Currency(code = "KES", name = "Kenyan shilling", symbol = "Sh")),
            languages = listOf(Language(name = "Swahili", bcp47 = "sw"), Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Morocco", official = "Kingdom of Morocco"),
            codes = CountryCodes(alpha2 = "MA", alpha3 = "MAR"),
            capitals = listOf(Capital("Rabat")),
            flag = CountryFlag(
                emoji = "🇲🇦",
                urlSvg = "https://flags.restcountries.com/v5/svg/ma.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ma.png"
            ),
            region = "Africa",
            subregion = "Northern Africa",
            population = 36910560L,
            borders = listOf("DZA", "ESH", "ESP"),
            callingCodes = listOf("212"),
            currencies = listOf(Currency(code = "MAD", name = "Moroccan dirham", symbol = "د.م.")),
            languages = listOf(Language(name = "Arabic", bcp47 = "ar"), Language(name = "Berber", bcp47 = "ber"))
        ),
        Country(
            names = CountryNames(common = "Ghana", official = "Republic of Ghana"),
            codes = CountryCodes(alpha2 = "GH", alpha3 = "GHA"),
            capitals = listOf(Capital("Accra")),
            flag = CountryFlag(
                emoji = "🇬🇭",
                urlSvg = "https://flags.restcountries.com/v5/svg/gh.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/gh.png"
            ),
            region = "Africa",
            subregion = "Western Africa",
            population = 31072940L,
            borders = listOf("BFA", "CIV", "TGO"),
            callingCodes = listOf("233"),
            currencies = listOf(Currency(code = "GHS", name = "Ghanaian cedi", symbol = "₵")),
            languages = listOf(Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Ethiopia", official = "Federal Democratic Republic of Ethiopia"),
            codes = CountryCodes(alpha2 = "ET", alpha3 = "ETH"),
            capitals = listOf(Capital("Addis Ababa")),
            flag = CountryFlag(
                emoji = "🇪🇹",
                urlSvg = "https://flags.restcountries.com/v5/svg/et.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/et.png"
            ),
            region = "Africa",
            subregion = "Eastern Africa",
            population = 114963588L,
            borders = listOf("DJI", "ERI", "KEN", "SOM", "SSD", "SDN"),
            callingCodes = listOf("251"),
            currencies = listOf(Currency(code = "ETB", name = "Ethiopian birr", symbol = "Br")),
            languages = listOf(Language(name = "Amharic", bcp47 = "am"))
        ),
        Country(
            names = CountryNames(common = "Tanzania", official = "United Republic of Tanzania"),
            codes = CountryCodes(alpha2 = "TZ", alpha3 = "TZA"),
            capitals = listOf(Capital("Dodoma")),
            flag = CountryFlag(
                emoji = "🇹🇿",
                urlSvg = "https://flags.restcountries.com/v5/svg/tz.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/tz.png"
            ),
            region = "Africa",
            subregion = "Eastern Africa",
            population = 59734218L,
            borders = listOf("BDI", "COD", "KEN", "MWI", "MOZ", "RWA", "UGA", "ZMB"),
            callingCodes = listOf("255"),
            currencies = listOf(Currency(code = "TZS", name = "Tanzanian shilling", symbol = "Sh")),
            languages = listOf(Language(name = "Swahili", bcp47 = "sw"), Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Rwanda", official = "Republic of Rwanda"),
            codes = CountryCodes(alpha2 = "RW", alpha3 = "RWA"),
            capitals = listOf(Capital("Kigali")),
            flag = CountryFlag(
                emoji = "🇷🇼",
                urlSvg = "https://flags.restcountries.com/v5/svg/rw.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/rw.png"
            ),
            region = "Africa",
            subregion = "Eastern Africa",
            population = 12952218L,
            borders = listOf("BDI", "COD", "TZA", "UGA"),
            callingCodes = listOf("250"),
            currencies = listOf(Currency(code = "RWF", name = "Rwandan franc", symbol = "Fr")),
            languages = listOf(Language(name = "Kinyarwanda", bcp47 = "rw"), Language(name = "English", bcp47 = "en"), Language(name = "French", bcp47 = "fr"))
        ),
        Country(
            names = CountryNames(common = "Algeria", official = "People's Democratic Republic of Algeria"),
            codes = CountryCodes(alpha2 = "DZ", alpha3 = "DZA"),
            capitals = listOf(Capital("Algiers")),
            flag = CountryFlag(
                emoji = "🇩🇿",
                urlSvg = "https://flags.restcountries.com/v5/svg/dz.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/dz.png"
            ),
            region = "Africa",
            subregion = "Northern Africa",
            population = 44700000L,
            borders = listOf("TUN", "LBY", "NER", "ESH", "MRT", "MLI", "MAR"),
            callingCodes = listOf("213"),
            currencies = listOf(Currency(code = "DZD", name = "Algerian dinar", symbol = "د.ج")),
            languages = listOf(Language(name = "Arabic", bcp47 = "ar"))
        ),
        Country(
            names = CountryNames(common = "Uganda", official = "Republic of Uganda"),
            codes = CountryCodes(alpha2 = "UG", alpha3 = "UGA"),
            capitals = listOf(Capital("Kampala")),
            flag = CountryFlag(
                emoji = "🇺🇬",
                urlSvg = "https://flags.restcountries.com/v5/svg/ug.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ug.png"
            ),
            region = "Africa",
            subregion = "Eastern Africa",
            population = 45741007L,
            borders = listOf("COD", "KEN", "RWA", "SSD", "TZA"),
            callingCodes = listOf("256"),
            currencies = listOf(Currency(code = "UGX", name = "Ugandan shilling", symbol = "Sh")),
            languages = listOf(Language(name = "English", bcp47 = "en"), Language(name = "Swahili", bcp47 = "sw"))
        ),
        Country(
            names = CountryNames(common = "Senegal", official = "Republic of Senegal"),
            codes = CountryCodes(alpha2 = "SN", alpha3 = "SEN"),
            capitals = listOf(Capital("Dakar")),
            flag = CountryFlag(
                emoji = "🇸🇳",
                urlSvg = "https://flags.restcountries.com/v5/svg/sn.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/sn.png"
            ),
            region = "Africa",
            subregion = "Western Africa",
            population = 16743927L,
            borders = listOf("GMB", "GIN", "GNB", "MLI", "MRT"),
            callingCodes = listOf("221"),
            currencies = listOf(Currency(code = "XOF", name = "West African CFA franc", symbol = "Fr")),
            languages = listOf(Language(name = "French", bcp47 = "fr"), Language(name = "Wolof", bcp47 = "wo"))
        ),
        Country(
            names = CountryNames(common = "New Zealand", official = "New Zealand"),
            codes = CountryCodes(alpha2 = "NZ", alpha3 = "NZL"),
            capitals = listOf(Capital("Wellington")),
            flag = CountryFlag(
                emoji = "🇳🇿",
                urlSvg = "https://flags.restcountries.com/v5/svg/nz.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/nz.png"
            ),
            region = "Oceania",
            subregion = "Australia and New Zealand",
            population = 5084300L,
            borders = emptyList(),
            callingCodes = listOf("64"),
            currencies = listOf(Currency(code = "NZD", name = "New Zealand dollar", symbol = "$")),
            languages = listOf(Language(name = "English", bcp47 = "en"), Language(name = "Māori", bcp47 = "mi"))
        ),
        Country(
            names = CountryNames(common = "Fiji", official = "Republic of Fiji"),
            codes = CountryCodes(alpha2 = "FJ", alpha3 = "FJI"),
            capitals = listOf(Capital("Suva")),
            flag = CountryFlag(
                emoji = "🇫🇯",
                urlSvg = "https://flags.restcountries.com/v5/svg/fj.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/fj.png"
            ),
            region = "Oceania",
            subregion = "Melanesia",
            population = 896444L,
            borders = emptyList(),
            callingCodes = listOf("679"),
            currencies = listOf(Currency(code = "FJD", name = "Fijian dollar", symbol = "$")),
            languages = listOf(Language(name = "English", bcp47 = "en"), Language(name = "Fijian", bcp47 = "fj"), Language(name = "Fiji Hindi", bcp47 = "hif"))
        ),
        Country(
            names = CountryNames(common = "Papua New Guinea", official = "Independent State of Papua New Guinea"),
            codes = CountryCodes(alpha2 = "PG", alpha3 = "PNG"),
            capitals = listOf(Capital("Port Moresby")),
            flag = CountryFlag(
                emoji = "🇵🇬",
                urlSvg = "https://flags.restcountries.com/v5/svg/pg.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/pg.png"
            ),
            region = "Oceania",
            subregion = "Melanesia",
            population = 8947027L,
            borders = listOf("IDN"),
            callingCodes = listOf("675"),
            currencies = listOf(Currency(code = "PGK", name = "Papua New Guinean kina", symbol = "K")),
            languages = listOf(Language(name = "English", bcp47 = "en"), Language(name = "Tok Pisin", bcp47 = "tpi"), Language(name = "Hiri Motu", bcp47 = "ho"))
        ),
        Country(
            names = CountryNames(common = "Samoa", official = "Independent State of Samoa"),
            codes = CountryCodes(alpha2 = "WS", alpha3 = "WSM"),
            capitals = listOf(Capital("Apia")),
            flag = CountryFlag(
                emoji = "🇼🇸",
                urlSvg = "https://flags.restcountries.com/v5/svg/ws.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ws.png"
            ),
            region = "Oceania",
            subregion = "Polynesia",
            population = 198410L,
            borders = emptyList(),
            callingCodes = listOf("685"),
            currencies = listOf(Currency(code = "WST", name = "Samoan tālā", symbol = "T")),
            languages = listOf(Language(name = "Samoan", bcp47 = "sm"), Language(name = "English", bcp47 = "en"))
        ),
        Country(
            names = CountryNames(common = "Spain", official = "Kingdom of Spain"),
            codes = CountryCodes(alpha2 = "ES", alpha3 = "ESP"),
            capitals = listOf(Capital("Madrid")),
            flag = CountryFlag(
                emoji = "🇪🇸",
                urlSvg = "https://flags.restcountries.com/v5/svg/es.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/es.png"
            ),
            region = "Europe",
            subregion = "Southern Europe",
            population = 47351567L,
            borders = listOf("AND", "FRA", "GIB", "PRT", "MAR"),
            callingCodes = listOf("34"),
            currencies = listOf(Currency(code = "EUR", name = "Euro", symbol = "€")),
            languages = listOf(Language(name = "Spanish", bcp47 = "es"))
        ),
        Country(
            names = CountryNames(common = "Switzerland", official = "Swiss Confederation"),
            codes = CountryCodes(alpha2 = "CH", alpha3 = "CHE"),
            capitals = listOf(Capital("Bern")),
            flag = CountryFlag(
                emoji = "🇨🇭",
                urlSvg = "https://flags.restcountries.com/v5/svg/ch.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ch.png"
            ),
            region = "Europe",
            subregion = "Western Europe",
            population = 8654622L,
            borders = listOf("AUT", "FRA", "ITA", "LIE", "DEU"),
            callingCodes = listOf("41"),
            currencies = listOf(Currency(code = "CHF", name = "Swiss franc", symbol = "CHF")),
            languages = listOf(Language(name = "German", bcp47 = "de"), Language(name = "French", bcp47 = "fr"), Language(name = "Italian", bcp47 = "it"), Language(name = "Romansh", bcp47 = "rm"))
        ),
        Country(
            names = CountryNames(common = "Netherlands", official = "Kingdom of the Netherlands"),
            codes = CountryCodes(alpha2 = "NL", alpha3 = "NLD"),
            capitals = listOf(Capital("Amsterdam")),
            flag = CountryFlag(
                emoji = "🇳🇱",
                urlSvg = "https://flags.restcountries.com/v5/svg/nl.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/nl.png"
            ),
            region = "Europe",
            subregion = "Western Europe",
            population = 17441139L,
            borders = listOf("BEL", "DEU"),
            callingCodes = listOf("31"),
            currencies = listOf(Currency(code = "EUR", name = "Euro", symbol = "€")),
            languages = listOf(Language(name = "Dutch", bcp47 = "nl"))
        ),
        Country(
            names = CountryNames(common = "Sweden", official = "Kingdom of Sweden"),
            codes = CountryCodes(alpha2 = "SE", alpha3 = "SWE"),
            capitals = listOf(Capital("Stockholm")),
            flag = CountryFlag(
                emoji = "🇸🇪",
                urlSvg = "https://flags.restcountries.com/v5/svg/se.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/se.png"
            ),
            region = "Europe",
            subregion = "Northern Europe",
            population = 10353442L,
            borders = listOf("FIN", "NOR"),
            callingCodes = listOf("46"),
            currencies = listOf(Currency(code = "SEK", name = "Swedish krona", symbol = "kr")),
            languages = listOf(Language(name = "Swedish", bcp47 = "sv"))
        ),
        Country(
            names = CountryNames(common = "Argentina", official = "Argentine Republic"),
            codes = CountryCodes(alpha2 = "AR", alpha3 = "ARG"),
            capitals = listOf(Capital("Buenos Aires")),
            flag = CountryFlag(
                emoji = "🇦🇷",
                urlSvg = "https://flags.restcountries.com/v5/svg/ar.svg",
                urlPng = "https://flags.restcountries.com/v5/w640/ar.png"
            ),
            region = "Americas",
            subregion = "South America",
            population = 45376763L,
            borders = listOf("BOL", "BRA", "CHL", "PRY", "URY"),
            callingCodes = listOf("54"),
            currencies = listOf(Currency(code = "ARS", name = "Argentine peso", symbol = "$")),
            languages = listOf(Language(name = "Spanish", bcp47 = "es"))
        )
    )
}
