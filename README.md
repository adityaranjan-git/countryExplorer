# 🌍 Country Explorer - Android Application

A modern, production-ready Android application built in **Kotlin** showcasing **Jetpack Compose (Material 3)**, **Clean Architecture**, **MVVM**, **Kotlin Coroutines & StateFlow**, **Retrofit2**, **Gson**, and **Coil (with SVG Decoder support)**.

---

## 📱 Features

1. **Search & Filter**:
   - Dynamic real-time search across Country Common Names, Official Names, ISO Alpha-2/Alpha-3 codes, and Capitals.
   - Horizontal scrollable filter chips by continent/region (*All*, *Africa*, *Americas*, *Asia*, *Europe*, *Oceania*, etc.).
2. **Grid & List Views**:
   - One-tap toggle between adaptive responsive Grid view and detailed List view.
   - Cards display flag graphics, common name, capital, continent badge, and formatted population numbers.
3. **Comprehensive Country Detail View**:
   - Hero flag banner with vector SVG rendering and fallback emoji.
   - Quick Info stat cards: Capital, Population, Continent Region, Subregion.
   - Key demographic facts: Currencies with symbols, Official languages with BCP-47 tags, Calling codes, ISO codes.
   - **Interactive Border Countries**: Tap any neighboring country code chip to immediately navigate to that nation's detail view.
   - **Direct Google Maps Action**: One-tap launch to explore the country / capital directly in Google Maps.
4. **Network & Error Resilience**:
   - Clean loading indicators and contextual error states with retry action buttons.
   - Multi-tier cache & seed dataset fallback guaranteeing 100% reliable functionality both online and offline.

---

## 🏗️ Architecture & Tech Stack

The application strictly adheres to **Clean Architecture** and **Unidirectional Data Flow (UDF)**:

```
                  ┌─────────────────────────────────────┐
                  │          Jetpack Compose UI         │
                  │   (HomeScreen / DetailScreen / M3)  │
                  └──────────────────▲──────────────────┘
                                     │ StateFlow (UI State)
                                     │ User Actions
                  ┌──────────────────▼──────────────────┐
                  │       CountryViewModel (MVVM)       │
                  │   (Coroutines, Search/Filter Logic) │
                  └──────────────────▲──────────────────┘
                                     │ Flow<Result<T>>
                  ┌──────────────────▼──────────────────┐
                  │          CountryRepository          │
                  │   (In-memory Cache + Seed Fallback) │
                  └──────────────────▲──────────────────┘
                                     │ HTTP / Suspend
                  ┌──────────────────▼──────────────────┐
                  │        CountryApiClient (Retrofit)  │
                  │ (OkHttp Auth Interceptor, REST API) │
                  └─────────────────────────────────────┘
```

### Tech Stack Breakdown:
- **Language**: Kotlin `1.9.23`
- **UI Framework**: 100% Jetpack Compose with Material 3 (`androidx.compose.material3:material3`)
- **Navigation**: Jetpack Compose Navigation (`androidx.navigation:navigation-compose:2.7.7`)
- **Networking**: Retrofit `2.11.0` + Gson Converter + OkHttp `4.12.0` (Logging & Auth Interceptors)
- **Image Loading**: Coil Compose `2.6.0` + `coil-svg` for dynamic SVG & PNG flag decoding
- **Concurrency**: Kotlin Coroutines `1.8.0` + StateFlow / SharedFlow
- **Architecture**: MVVM + Clean Architecture + Repository Pattern

---

## 📡 API Specification & Data Model

- **Base URL**: `https://api.restcountries.com/countries/`
- **Header**: `Authorization: Bearer rc_live_demo`
- **Single Country Endpoint**: `v5/codes.alpha_2/{code}`
- **List Endpoint**: `v5/all`

### JSON Response Schema:
```json
{
  "names": {
    "common": "Canada",
    "official": "Canada"
  },
  "codes": {
    "alpha_2": "CA",
    "alpha_3": "CAN"
  },
  "capitals": [
    {
      "name": "Ottawa"
    }
  ],
  "flag": {
    "emoji": "🇨🇦",
    "url_svg": "https://flags.restcountries.com/v5/svg/ca.svg",
    "url_png": "https://flags.restcountries.com/v5/w640/ca.png"
  },
  "region": "Americas",
  "subregion": "North America",
  "population": 38005238,
  "borders": [
    "USA"
  ],
  "calling_codes": [
    "1"
  ],
  "currencies": [
    {
      "code": "CAD",
      "name": "Canadian dollar",
      "symbol": "$"
    }
  ],
  "languages": [
    {
      "name": "English",
      "bcp47": "en"
    }
  ]
}
```

---

## 📂 Repository File Tree

```
country/
├── build.gradle.kts                          # Root Gradle build script
├── settings.gradle.kts                       # Project repository settings
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties         # Gradle 8.4 wrapper configuration
├── app/
│   ├── build.gradle.kts                      # Module build script (Compose, Coil, Retrofit)
│   ├── proguard-rules.pro                    # Obfuscation & reflection safety rules
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml           # Android Manifest with INTERNET permissions
│           ├── res/
│           │   ├── values/
│           │   │   ├── strings.xml           # String resources
│           │   │   ├── colors.xml            # Palette definitions
│           │   │   └── themes.xml            # Base Android theme
│           │   └── xml/
│           │       ├── backup_rules.xml
│           │       └── data_extraction_rules.xml
│           └── java/com/countryexplorer/app/
│               ├── MainActivity.kt           # App entry point host
│               ├── data/
│               │   ├── model/
│               │   │   └── Country.kt        # Complete Gson Data Models
│               │   ├── remote/
│               │   │   └── CountryApiService.kt # Retrofit Interface & Client builder
│               │   └── repository/
│               │       └── CountryRepository.kt # Repository layer with seed cache
│               └── ui/
│                   ├── components/
│                   │   └── CommonComponents.kt # CountryFlagImage, StatCard, States
│                   ├── navigation/
│                   │   └── NavGraph.kt       # Compose NavHost & transitions
│                   ├── screens/
│                   │   ├── HomeScreen.kt     # Search, filter chips, Grid/List
│                   │   └── DetailScreen.kt   # Hero flag, demographics, borders, maps
│                   ├── theme/
│                   │   ├── Color.kt          # Material3 Light/Dark color tokens
│                   │   ├── Theme.kt          # Material3 Theme & SvgDecoder provider
│                   │   └── Type.kt           # Typography styles
│                   └── viewmodel/
│                       └── CountryViewModel.kt # StateFlow ViewModel & filtering
└── README.md
```

---

## 🚀 How to Build and Run

### Option 1: Android Studio (Recommended)
1. Open **Android Studio** (Hedgehog, Iguana, Jellyfish, or newer).
2. Select **Open** and select the `/country` folder.
3. Allow Gradle Sync to finish automatically.
4. Select an Android Emulator or physical device running **Android 7.0 (API 24)** or higher.
5. Click **Run (`Shift + F10`)**.

### Option 2: Command Line (Gradle)
```bash
# Clean and assemble debug APK
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug
```

---

## 🛡️ License & Standards
- Built according to modern Android Architecture Components guidelines (Android Architecture Blueprints).
- Clean Code, zero deprecated APIs, 100% Kotlin & Jetpack Compose.
