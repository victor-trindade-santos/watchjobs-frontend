package com.watchjobs.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.ui.components.ErrorBanner
import com.watchjobs.ui.components.GhostButton
import com.watchjobs.ui.components.Hairline
import com.watchjobs.ui.components.LabeledTextField
import com.watchjobs.ui.components.PrimaryButton
import com.watchjobs.ui.components.SecondaryButton
import com.watchjobs.ui.components.SectionLabel
import com.watchjobs.ui.theme.WatchJobsColors
import com.watchjobs.viewmodel.DeleteAccountViewModel
import com.watchjobs.viewmodel.ForgotPasswordViewModel
import com.watchjobs.viewmodel.GoogleSignInViewModel
import com.watchjobs.viewmodel.LoginViewModel
import com.watchjobs.viewmodel.SignupViewModel

// onHome (só na web): a logo leva de volta à landing.
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    googleViewModel: GoogleSignInViewModel,
    onLoggedIn: () -> Unit,
    onGoogleSuccess: (newUser: Boolean) -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
    onHome: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsState()
    val s = LocalStrings.current
    AuthLayout(onHome) {
        SectionLabel(s.loginKicker, color = WatchJobsColors.Red)
        Spacer(Modifier.height(10.dp))
        Text(s.loginTitle, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(6.dp))
        Text(s.loginSubtitle, style = MaterialTheme.typography.bodyLarge, color = WatchJobsColors.Muted)
        Spacer(Modifier.height(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            state.error?.let { ErrorBanner(it) }
            LabeledTextField(
                label = s.emailLabel,
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                error = state.fieldErrors["email"],
                placeholder = s.emailPlaceholder,
                keyboardType = KeyboardType.Email,
                tag = "loginEmail"
            )
            LabeledTextField(
                label = s.passwordLabel,
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                error = state.fieldErrors["password"],
                isPassword = true,
                tag = "loginPassword"
            )
            PrimaryButton(
                text = s.loginButton,
                onClick = { viewModel.submit(onLoggedIn) },
                loading = state.loading,
                modifier = Modifier.fillMaxWidth().testTag("loginButton")
            )
            GhostButton(
                s.forgotPassword,
                onForgotPassword,
                modifier = Modifier.fillMaxWidth().testTag("forgotPassword")
            )
            GoogleSignInSection(googleViewModel, onGoogleSuccess)
        }
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Hairline(Modifier.weight(1f))
            Text("  ${s.noAccount}  ", style = MaterialTheme.typography.labelSmall, color = WatchJobsColors.Muted)
            Hairline(Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        SecondaryButton(s.createAccount, onCreateAccount, modifier = Modifier.fillMaxWidth().testTag("goToSignup"))
    }
}

@Composable
fun SignupScreen(
    viewModel: SignupViewModel,
    googleViewModel: GoogleSignInViewModel,
    onSignedUp: (email: String, loggedIn: Boolean) -> Unit,
    onGoogleSuccess: (newUser: Boolean) -> Unit,
    onBackToLogin: () -> Unit,
    onHome: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsState()
    val form = state.form
    val errors = state.fieldErrors
    val s = LocalStrings.current
    AuthLayout(onHome) {
        SectionLabel(s.signupKicker, color = WatchJobsColors.Red)
        Spacer(Modifier.height(10.dp))
        Text(s.signupTitle, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(6.dp))
        Text(s.signupSubtitle, style = MaterialTheme.typography.bodyLarge, color = WatchJobsColors.Muted)
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            state.error?.let { ErrorBanner(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledTextField(
                    label = s.firstName,
                    value = form.firstName,
                    onValueChange = { v -> viewModel.update("firstName") { it.copy(firstName = v) } },
                    error = errors["firstName"],
                    modifier = Modifier.weight(1f),
                    tag = "signupFirstName"
                )
                LabeledTextField(
                    label = s.lastName,
                    value = form.lastName,
                    onValueChange = { v -> viewModel.update("lastName") { it.copy(lastName = v) } },
                    error = errors["lastName"],
                    modifier = Modifier.weight(1f),
                    tag = "signupLastName"
                )
            }
            LabeledTextField(
                label = s.birthDate,
                value = form.birthDate,
                onValueChange = { v -> viewModel.update("birthDate") { it.copy(birthDate = v) } },
                error = errors["birthDate"],
                placeholder = s.birthDatePlaceholder,
                keyboardType = KeyboardType.Number,
                tag = "signupBirthDate"
            )
            LabeledTextField(
                label = s.emailLabel,
                value = form.email,
                onValueChange = { v -> viewModel.update("email") { it.copy(email = v) } },
                error = errors["email"],
                placeholder = s.emailPlaceholder,
                keyboardType = KeyboardType.Email,
                tag = "signupEmail"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledTextField(
                    label = s.passwordLabel,
                    value = form.password,
                    onValueChange = { v -> viewModel.update("password") { it.copy(password = v) } },
                    error = errors["password"],
                    isPassword = true,
                    modifier = Modifier.weight(1f),
                    tag = "signupPassword"
                )
                LabeledTextField(
                    label = s.confirmPassword,
                    value = form.confirmPassword,
                    onValueChange = { v -> viewModel.update("confirmPassword") { it.copy(confirmPassword = v) } },
                    error = errors["confirmPassword"],
                    isPassword = true,
                    modifier = Modifier.weight(1f),
                    tag = "signupConfirmPassword"
                )
            }
            Text(s.passwordRule, style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    text = s.signupButton,
                    onClick = { viewModel.submit(onSignedUp) },
                    loading = state.loading,
                    modifier = Modifier.weight(1f).testTag("signupButton")
                )
                SecondaryButton(
                    text = s.clearFields,
                    onClick = viewModel::clear,
                    modifier = Modifier.weight(1f).testTag("signupClear")
                )
            }
            GoogleSignInSection(googleViewModel, onGoogleSuccess)
        }
        Spacer(Modifier.height(20.dp))
        GhostButton(s.haveAccount, onBackToLogin, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onDone: (String) -> Unit,
    onBackToLogin: () -> Unit,
    onHome: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsState()
    val s = LocalStrings.current
    AuthLayout(onHome) {
        SectionLabel(s.forgotKicker, color = WatchJobsColors.Red)
        Spacer(Modifier.height(10.dp))
        Text(
            if (state.step == 1) s.forgotTitleEmail else s.forgotTitleCode,
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(Modifier.height(6.dp))
        Text(s.forgotInfo, style = MaterialTheme.typography.bodyLarge, color = WatchJobsColors.Muted)
        Spacer(Modifier.height(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            state.error?.let { ErrorBanner(it) }
            state.info?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = WatchJobsColors.Ink) }
            if (state.step == 1) {
                LabeledTextField(
                    label = s.emailLabel,
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    error = state.fieldErrors["email"],
                    placeholder = s.emailPlaceholder,
                    keyboardType = KeyboardType.Email,
                    tag = "forgotEmail"
                )
                Text(s.forgotPasswordGoogleHint, style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted)
                PrimaryButton(
                    text = s.sendCode,
                    onClick = viewModel::requestCode,
                    loading = state.loading,
                    modifier = Modifier.fillMaxWidth().testTag("forgotSend")
                )
            } else {
                LabeledTextField(
                    label = s.code,
                    value = state.code,
                    onValueChange = viewModel::onCodeChange,
                    error = state.fieldErrors["code"],
                    placeholder = "000000",
                    keyboardType = KeyboardType.Number,
                    tag = "forgotCode"
                )
                LabeledTextField(
                    label = s.newPassword,
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    error = state.fieldErrors["newPassword"],
                    isPassword = true,
                    tag = "forgotPasswordNew"
                )
                LabeledTextField(
                    label = s.confirmPassword,
                    value = state.confirmPassword,
                    onValueChange = viewModel::onConfirmChange,
                    error = state.fieldErrors["confirmPassword"],
                    isPassword = true,
                    tag = "forgotPasswordConfirm"
                )
                Text(s.passwordRule, style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted)
                PrimaryButton(
                    text = s.resetPassword,
                    onClick = { viewModel.reset(onDone) },
                    loading = state.loading,
                    modifier = Modifier.fillMaxWidth().testTag("forgotReset")
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        GhostButton(s.backToLogin, onBackToLogin, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
fun DeleteAccountDialog(
    viewModel: DeleteAccountViewModel,
    onDeleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val s = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Excluir conta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Esta ação apaga a conta e todos os dados. Não dá para desfazer.")
                state.error?.let { ErrorBanner(it) }
                if (state.hasPassword) {
                    LabeledTextField(
                        label = "Senha",
                        value = state.password,
                        onValueChange = viewModel::onPasswordChange,
                        isPassword = true,
                        tag = "deleteAccountPassword"
                    )
                } else {
                    // Conta criada com o Google não tem senha: confirma digitando o e-mail.
                    Text(s.deleteAccountEmailPrompt(state.accountEmail))
                    LabeledTextField(
                        label = s.deleteAccountEmailLabel,
                        value = state.email,
                        onValueChange = viewModel::onEmailChange,
                        placeholder = s.emailPlaceholder,
                        keyboardType = KeyboardType.Email,
                        tag = "deleteAccountEmail"
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.confirmed,
                        onCheckedChange = viewModel::onConfirmedChange,
                        modifier = Modifier.testTag("deleteAccountConfirm")
                    )
                    Text("Confirmo que quero excluir a conta.")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { viewModel.submit(onDeleted) }, enabled = !state.loading, modifier = Modifier.testTag("deleteAccountSubmit")) {
                Text(if (state.loading) "Excluindo..." else "Excluir", color = WatchJobsColors.Red)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
