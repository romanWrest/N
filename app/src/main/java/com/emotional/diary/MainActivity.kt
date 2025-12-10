package com.emotional.diary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.emotional.diary.di.AppModule
import com.emotional.diary.navigation.AppNavigation
import com.emotional.diary.navigation.Screen
import com.emotional.diary.ui.theme.EmotionalDiaryTheme
import com.emotional.diary.ui.viewmodel.AuthState
import com.emotional.diary.ui.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Получаем тему из настроек пользователя (можно расширить)
            val darkTheme = isSystemInDarkTheme()

            EmotionalDiaryTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel(
                        factory = AuthViewModelFactory(
                            authManager = AppModule.provideAuthManager(),
                            userRepository = AppModule.provideUserRepository()
                        )
                    )

                    val authState by authViewModel.authState.collectAsState()

                    // Определяем стартовый экран на основе состояния авторизации
                    val startDestination = when (authState) {
                        is AuthState.Authenticated -> Screen.Home.route
                        else -> Screen.Login.route
                    }

                    AppNavigation(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}

// ViewModelFactory для AuthViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.emotional.diary.auth.AuthManager
import com.emotional.diary.data.repository.UserRepository
import com.emotional.diary.ui.viewmodel.AuthViewModel

class AuthViewModelFactory(
    private val authManager: AuthManager,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authManager, userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
