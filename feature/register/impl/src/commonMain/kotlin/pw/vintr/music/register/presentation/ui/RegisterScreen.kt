package pw.vintr.music.register.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.ui.kit.button.ButtonRegular
import pw.vintr.music.core.ui.kit.input.AppTextField
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.tools.compose.StatusBarEffect
import pw.vintr.music.feature.register.impl.resources.Res
import pw.vintr.music.feature.register.impl.resources.enter_password
import pw.vintr.music.feature.register.impl.resources.first_name
import pw.vintr.music.feature.register.impl.resources.last_name
import pw.vintr.music.feature.register.impl.resources.login_field
import pw.vintr.music.feature.register.impl.resources.make_register
import pw.vintr.music.feature.register.impl.resources.password
import pw.vintr.music.feature.register.impl.resources.register
import pw.vintr.music.feature.register.impl.resources.repeat_password
import pw.vintr.music.register.presentation.viewmodel.RegisterViewModel

@Composable
internal fun RegisterScreen(
    viewModel: RegisterViewModel = koinViewModel(),
) {
    StatusBarEffect()

    val screenState = viewModel.screenState.collectAsState()

    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.register),
                onBackPressed = { viewModel.navigateBack() },
            )
        },
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .padding(scaffoldPadding)
                .fillMaxSize()
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                AppTextField(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    label = stringResource(Res.string.login_field),
                    hint = stringResource(Res.string.login_field),
                    value = screenState.value.login,
                    onValueChange = { viewModel.changeLogin(it) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                )
                AppTextField(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    label = stringResource(Res.string.password),
                    hint = stringResource(Res.string.enter_password),
                    value = screenState.value.password,
                    visualTransformation = PasswordVisualTransformation(),
                    onValueChange = { viewModel.changePassword(it) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                )
                AppTextField(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    label = stringResource(Res.string.repeat_password),
                    hint = stringResource(Res.string.repeat_password),
                    value = screenState.value.repeatPassword,
                    visualTransformation = PasswordVisualTransformation(),
                    onValueChange = { viewModel.changeRepeatPassword(it) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                )
                AppTextField(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    label = stringResource(Res.string.first_name),
                    hint = stringResource(Res.string.first_name),
                    value = screenState.value.firstName,
                    onValueChange = { viewModel.changeFirstName(it) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        capitalization = KeyboardCapitalization.Words,
                    ),
                )
                AppTextField(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    label = stringResource(Res.string.last_name),
                    hint = stringResource(Res.string.last_name),
                    value = screenState.value.lastName,
                    onValueChange = { viewModel.changeLastName(it) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        capitalization = KeyboardCapitalization.Words,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            ButtonRegular(
                modifier = Modifier.padding(horizontal = 20.dp),
                text = stringResource(Res.string.make_register),
                enabled = screenState.value.formIsValid,
                isLoading = screenState.value.isRegistering,
                onClick = { viewModel.register() },
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
