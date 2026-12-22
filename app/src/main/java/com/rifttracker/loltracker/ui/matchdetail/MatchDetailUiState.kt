package com.rifttracker.loltracker.ui.matchdetail

import android.os.Messenger
import com.rifttracker.loltracker.domain.model.MatchDetail

sealed interface MatchDetailUiState {

    data object Loading : MatchDetailUiState

    data class Success(val matchDetail: MatchDetail) : MatchDetailUiState

    data class Error(val message: String) : MatchDetailUiState
}
