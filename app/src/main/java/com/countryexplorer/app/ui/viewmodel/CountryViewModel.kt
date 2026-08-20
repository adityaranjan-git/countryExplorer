package com.countryexplorer.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.countryexplorer.app.data.model.Country
import com.countryexplorer.app.data.repository.CountryRepository
import com.countryexplorer.app.data.repository.CountryRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State representation for the Home Screen.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val countries: List<Country> = emptyList(),
    val filteredCountries: List<Country> = emptyList(),
    val searchQuery: String = "",
    val selectedRegion: String? = null,
    val isGridView: Boolean = true,
    val availableRegions: List<String> = emptyList(),
    val errorMessage: String? = null
)

/**
 * UI State representation for the Country Detail Screen.
 */
data class DetailUiState(
    val isLoading: Boolean = true,
    val country: Country? = null,
    val errorMessage: String? = null
)

/**
 * ViewModel managing UI states for Country Explorer following MVVM pattern.
 */
class CountryViewModel(
    private val repository: CountryRepository = CountryRepositoryImpl()
) : ViewModel() {

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _detailState = MutableStateFlow(DetailUiState())
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    init {
        fetchCountries()
    }

    /**
     * Loads the full list of countries.
     */
    fun fetchCountries() {
        viewModelScope.launch {
            _homeState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getCountries().collect { result ->
                result.fold(
                    onSuccess = { countryList ->
                        val regions = countryList.mapNotNull { it.region?.trim() }
                            .filter { it.isNotBlank() }
                            .distinct()
                            .sorted()

                        _homeState.update { current ->
                            current.copy(
                                isLoading = false,
                                countries = countryList,
                                availableRegions = regions,
                                errorMessage = null
                            )
                        }
                        applyFilters()
                    },
                    onFailure = { throwable ->
                        _homeState.update { current ->
                            current.copy(
                                isLoading = false,
                                errorMessage = throwable.localizedMessage ?: "Failed to load countries"
                            )
                        }
                    }
                )
            }
        }
    }

    /**
     * Updates the search query and re-filters the displayed country list.
     */
    fun onSearchQueryChanged(query: String) {
        _homeState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    /**
     * Updates the selected region filter.
     */
    fun onRegionSelected(region: String?) {
        _homeState.update { it.copy(selectedRegion = region) }
        applyFilters()
    }

    /**
     * Toggles between Grid and List view styles.
     */
    fun toggleViewMode() {
        _homeState.update { it.copy(isGridView = !it.isGridView) }
    }

    /**
     * Loads a specific country for the Detail screen by Alpha code.
     */
    fun loadCountryDetail(alphaCode: String) {
        viewModelScope.launch {
            _detailState.update { it.copy(isLoading = true, errorMessage = null, country = null) }

            // Check if already in homeState country list
            val existing = _homeState.value.countries.firstOrNull {
                it.alpha2Code.equals(alphaCode, ignoreCase = true) ||
                it.alpha3Code.equals(alphaCode, ignoreCase = true)
            }

            if (existing != null) {
                _detailState.update { it.copy(isLoading = false, country = existing, errorMessage = null) }
            }

            // Fetch latest details from repository
            repository.getCountryByAlpha2(alphaCode).collect { result ->
                result.fold(
                    onSuccess = { country ->
                        _detailState.update {
                            it.copy(isLoading = false, country = country, errorMessage = null)
                        }
                    },
                    onFailure = { throwable ->
                        // If we already had cached data, preserve it; otherwise show error
                        _detailState.update { current ->
                            if (current.country != null) {
                                current.copy(isLoading = false)
                            } else {
                                current.copy(
                                    isLoading = false,
                                    errorMessage = throwable.localizedMessage ?: "Failed to fetch country details"
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    /**
     * Reapplies active search and region filter conditions.
     */
    private fun applyFilters() {
        val current = _homeState.value
        val query = current.searchQuery.trim().lowercase()
        val region = current.selectedRegion

        val filtered = current.countries.filter { country ->
            val matchesRegion = region == null || country.region.equals(region, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                    country.commonName.lowercase().contains(query) ||
                    country.officialName.lowercase().contains(query) ||
                    country.alpha2Code.lowercase().contains(query) ||
                    country.alpha3Code.lowercase().contains(query) ||
                    country.primaryCapital.lowercase().contains(query)

            matchesRegion && matchesQuery
        }

        _homeState.update { it.copy(filteredCountries = filtered) }
    }
}
