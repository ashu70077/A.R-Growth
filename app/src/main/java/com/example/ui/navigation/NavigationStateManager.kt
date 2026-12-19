package com.example.ui.navigation

import androidx.lifecycle.ViewModel
import com.example.MainDestination
import com.example.SubDestination
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque

/**
 * Top-level screen states for navigation without conventional routing libraries.
 */
sealed class RootScreenState {
    data object Splash : RootScreenState()
    data class Login(val initialMobile: String = "") : RootScreenState()
    data class Otp(
        val mobile: String,
        val generatedCode: String,
        val fullName: String = "",
        val nickname: String = "",
        val referralCode: String = "",
        val isRegistration: Boolean = false
    ) : RootScreenState()
    data class Register(val initialMobile: String = "") : RootScreenState()
    data object AdminLogin : RootScreenState()
    data class Main(
        val user: UserProfile,
        val mainTab: MainDestination = MainDestination.HOME,
        val subScreen: SubDestination = SubDestination.NONE,
        val isInAdminMode: Boolean = false
    ) : RootScreenState()
}

/**
 * Top-level state manager for coordinating screen switching and navigation backstack.
 */
class NavigationStateManager : ViewModel() {

    private val backStack = ArrayDeque<RootScreenState>()

    private val _screenState = MutableStateFlow<RootScreenState>(RootScreenState.Splash)
    val screenState: StateFlow<RootScreenState> = _screenState.asStateFlow()

    fun navigateTo(destination: RootScreenState, clearBackStack: Boolean = false) {
        if (clearBackStack) {
            backStack.clear()
        } else {
            backStack.push(_screenState.value)
        }
        _screenState.value = destination
    }

    fun popBack(): Boolean {
        // If inside Main and viewing a subscreen, close the subscreen first
        val current = _screenState.value
        if (current is RootScreenState.Main) {
            if (current.isInAdminMode) {
                _screenState.value = current.copy(isInAdminMode = false)
                return true
            }
            if (current.subScreen != SubDestination.NONE) {
                _screenState.value = current.copy(subScreen = SubDestination.NONE)
                return true
            }
            if (current.mainTab != MainDestination.HOME) {
                _screenState.value = current.copy(mainTab = MainDestination.HOME)
                return true
            }
        }

        if (backStack.isNotEmpty()) {
            _screenState.value = backStack.pop()
            return true
        }
        return false
    }

    fun onAuthenticated(user: UserProfile) {
        backStack.clear()
        _screenState.value = RootScreenState.Main(user = user)
    }

    fun onLogout() {
        backStack.clear()
        _screenState.value = RootScreenState.Login()
    }

    fun setMainTab(tab: MainDestination) {
        val current = _screenState.value
        if (current is RootScreenState.Main) {
            _screenState.value = current.copy(mainTab = tab, subScreen = SubDestination.NONE)
        }
    }

    fun openSubScreen(sub: SubDestination) {
        val current = _screenState.value
        if (current is RootScreenState.Main) {
            _screenState.value = current.copy(subScreen = sub)
        }
    }

    fun closeSubScreen() {
        val current = _screenState.value
        if (current is RootScreenState.Main) {
            _screenState.value = current.copy(subScreen = SubDestination.NONE)
        }
    }

    fun toggleAdminMode(enable: Boolean) {
        val current = _screenState.value
        if (current is RootScreenState.Main) {
            _screenState.value = current.copy(isInAdminMode = enable)
        }
    }
}
