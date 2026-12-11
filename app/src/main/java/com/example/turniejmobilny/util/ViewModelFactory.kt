package com.example.turniejmobilny.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.turniejmobilny.AppContainer

class AppViewModelFactory(
    private val creator: (CreationExtras) -> ViewModel
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return creator(extras) as T
    }

    companion object {
        fun simple(creator: () -> ViewModel): AppViewModelFactory =
            AppViewModelFactory { creator() }

        fun withSavedState(
            creator: (androidx.lifecycle.SavedStateHandle) -> ViewModel
        ): AppViewModelFactory = AppViewModelFactory { extras ->
            creator(extras.createSavedStateHandle())
        }
    }
}

fun AppContainer.simpleFactory(creator: () -> ViewModel): AppViewModelFactory =
    AppViewModelFactory.simple(creator)
