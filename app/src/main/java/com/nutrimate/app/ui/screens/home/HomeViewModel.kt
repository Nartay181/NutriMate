package com.nutrimate.app.ui.screens.home

import androidx.lifecycle.viewModelScope
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nutrimate.app.data.repository.RecipeOfDayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { viewModelScope.launch { RecipeOfDayRepository(application).recipeOfDay.collect { recipe -> _uiState.update { it.copy(recipeOfDay = recipe, isLoading = false) } } } }
}
