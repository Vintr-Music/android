package pw.vintr.music.login.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pw.vintr.music.core.domain.alert.interactor.AlertInteractor
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.login.domain.model.LoginError
import pw.vintr.music.login.domain.usecase.AuthorizeUseCase
import pw.vintr.music.register.presentation.navigation.RegisterNavigationScreen
import pw.vintr.music.server.selection.presentation.navigation.ServerSelectionNavigationScreen

internal class LoginViewModel(
    private val authorizeUseCase: AuthorizeUseCase,
    private val alertInteractor: AlertInteractor,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow(LoginScreenState())

    val screenState = _screenState.asStateFlow()

    fun changeLogin(value: String) {
        _screenState.update {
            if ((value.length - it.login.length) > 1) {
                it.copy(login = value.trim())
            } else {
                it.copy(login = value)
            }
        }
    }

    fun changePassword(value: String) {
        _screenState.update { it.copy(password = value) }
    }

    fun authorize() {
        launch(createExceptionHandler {
            _screenState.update { it.copy(isAuthorizing = false) }
            alertInteractor.showAlert(LoginError())
        }) {
            _screenState.update { it.copy(isAuthorizing = true) }

            authorizeUseCase.invoke(
                login = _screenState.value.login.trim(),
                password = _screenState.value.password.trim(),
            )

            _screenState.update { it.copy(isAuthorizing = false) }
            openSelectServer()
        }
    }

    fun openRegister() {
        navigator.forward(RegisterNavigationScreen)
    }

    private fun openSelectServer() {
        navigator.replaceAll(ServerSelectionNavigationScreen())
    }
}

internal data class LoginScreenState(
    val login: String = String.Empty,
    val password: String = String.Empty,
    val isAuthorizing: Boolean = false,
) {
    val formIsValid = login.isNotBlank() && password.isNotBlank()
}
