package com.rifttracker.loltracker.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rifttracker.loltracker.core.result.ApiResult
import com.rifttracker.loltracker.domain.model.ProfileData
import com.rifttracker.loltracker.domain.model.RiotRegion
import com.rifttracker.loltracker.domain.repository.SummonerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    savedStateHandle: SavedStateHandle,
    private val summonerRepository: SummonerRepository
) : ViewModel() {
    private val args: ProfileFragmentArgs =
        ProfileFragmentArgs.fromSavedStateHandle(savedStateHandle)

    private val region: RiotRegion = RiotRegion.fromName(args.region)

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadProfile()
    }

    fun refresh(): Boolean {
        if (_uiState.value is ProfileUiState.Loading || loadJob?.isActive == true) {
            return false
        }
        _isRefreshing.value = true
        loadJob = fetchProfile(showLoading = false)
        return true
    }

    private fun loadProfile() {
        loadJob?.cancel()
        loadJob = fetchProfile(showLoading = true)
    }

    fun onRetry() = loadProfile()

    private fun fetchProfile(showLoading: Boolean): Job = viewModelScope.launch {
        try {
            if (args.gameName.isBlank() || args.tagLine.isBlank()) {
                _uiState.value = ProfileUiState.Error("Busque um invocador para ver o perfil.")
                return@launch
            }
            if (showLoading) {
                _uiState.value = ProfileUiState.Loading
            }
            val summoner = when (val result =
                summonerRepository.getSummonerByRiotId(args.gameName, args.tagLine, region)) {
                is ApiResult.Success -> {
                    result.data
                }

                is ApiResult.NotFound -> {
                    _uiState.value = ProfileUiState.Error("Invocador não encontrado")
                    return@launch
                }

                is ApiResult.Error -> {
                    _uiState.value = ProfileUiState.Error(result.message)
                    return@launch
                }
            }

            coroutineScope {
                val iconDeferred = async {
                    (summonerRepository.getProfileIconUrl(summoner.profileIconId)
                        as? ApiResult.Success)?.data
                }
                val rankDeferred = async {
                    (summonerRepository.getSoloRank(summoner.puuid, region)
                        as? ApiResult.Success)?.data
                }
                val matchesDeferred = async {
                    summonerRepository.getMatchHistory(summoner.puuid, region)
                }

                val matchesResult = matchesDeferred.await()
                val matches = (matchesResult as? ApiResult.Success)?.data.orEmpty()
                val matchesError = (matchesResult as? ApiResult.Error)?.message

                _uiState.value = ProfileUiState.Success(
                    data = ProfileData(
                        summoner = summoner,
                        soloRank = rankDeferred.await(),
                        profileIconUrl = iconDeferred.await(),
                        matches = matches,
                    ),
                    matchesError = matchesError,
                )
            }
        } finally {
            _isRefreshing.value = false
        }
    }
}
