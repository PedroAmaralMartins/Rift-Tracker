package com.rifttracker.loltracker.ui.profile

import com.rifttracker.loltracker.domain.model.ProfileData

interface ProfileUiState {
    data object Loading : ProfileUiState

    data class Success(
        val data: ProfileData,
        val matchesError: String? = null,
    ) : ProfileUiState

    data class Error(val messenger: String) : ProfileUiState
}
