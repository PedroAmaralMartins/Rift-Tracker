package com.rifttracker.loltracker.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.rifttracker.loltracker.ui.matchdetail.MatchDetailViewModel
import com.rifttracker.loltracker.ui.profile.ProfileViewModel
import com.rifttracker.loltracker.ui.search.SearchViewModel

/**
 * Sem Hilt, o ViewModelProvider não sabe como construir um ViewModel que tem
 * dependências no construtor (ex.: um repositório). Esta Factory resolve
 * isso: ela recebe o AppContainer e decide, na mão, como montar cada
 * ViewModel pedido.
 *
 * Uso em um Fragment:
 * ```
 * private val viewModel: SearchViewModel by viewModels {
 *     ViewModelFactory(appContainer)
 * }
 * ```
 *
 * Para adicionar um novo ViewModel, inclua um `when` case abaixo passando as
 * dependências necessárias do [container].
 */
class ViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(SearchViewModel::class.java) -> {
                SearchViewModel(container.summonerRepository, container.recentSearchRepository) as T
            }

            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                val savedStateHandle = extras.createSavedStateHandle()
                ProfileViewModel(
                    savedStateHandle = savedStateHandle,
                    summonerRepository = container.summonerRepository,
                ) as T
            }

            modelClass.isAssignableFrom(MatchDetailViewModel::class.java) -> {
                val savedStateHandle = extras.createSavedStateHandle()
                MatchDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    repository = container.summonerRepository,
                ) as T
            }

            else -> throw IllegalArgumentException("ViewModel desconhecido: ${modelClass.name}")
        }
    }
}
