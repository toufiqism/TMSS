package com.banglatrac.tmss.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.banglatrac.tmss.R
import com.banglatrac.tmss.presentation.common.TmsLogoMark
import com.banglatrac.tmss.ui.theme.TmsBorder
import com.banglatrac.tmss.ui.theme.TmsDivider
import com.banglatrac.tmss.ui.theme.TmsGreen
import com.banglatrac.tmss.ui.theme.TmsGreenLight
import com.banglatrac.tmss.ui.theme.TmsGreenDark
import com.banglatrac.tmss.ui.theme.TmsInputBackground
import com.banglatrac.tmss.ui.theme.TmsLoginAccentGreen
import com.banglatrac.tmss.ui.theme.TmsSurfaceWhite
import com.banglatrac.tmss.ui.theme.TmsTextDark
import com.banglatrac.tmss.ui.theme.TmsTextMutedAlt
import com.banglatrac.tmss.ui.theme.TmsTextSubtle
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                LoginEvent.NavigateToDashboard -> onLoginSuccess()
            }
        }
    }

    LoginContent(
        uiState = uiState,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::submit,
        modifier = modifier
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TmsSurfaceWhite)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.login_bg),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(modifier = Modifier.fillMaxSize().background(TmsGreenLight.copy(alpha = 0.4f)))
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(24.dp)) {
                TmsLogoMark(badgeColor = TmsGreenDark, glyphColor = TmsLoginAccentGreen, size = 32.dp)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.login_tagline_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TmsTextDark
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.login_tagline_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TmsTextSubtle
                )
            }
        }

        HorizontalDivider(color = TmsDivider, modifier = Modifier.padding(horizontal = 28.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.login_heading),
                style = MaterialTheme.typography.titleLarge,
                color = TmsTextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.login_subheading),
                style = MaterialTheme.typography.bodyMedium,
                color = TmsTextMutedAlt
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )
            }

            LabeledField(
                label = stringResource(R.string.login_username_label),
                value = uiState.username,
                onValueChange = onUsernameChange,
                placeholder = stringResource(R.string.login_username_placeholder),
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(14.dp))

            LabeledField(
                label = stringResource(R.string.login_password_label),
                value = uiState.password,
                onValueChange = onPasswordChange,
                placeholder = stringResource(R.string.login_password_placeholder),
                keyboardType = KeyboardType.Password,
                isPassword = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            val forgotText = buildAnnotatedString {
                append(stringResource(R.string.login_forgot_password) + " ")
                withStyle(style = androidx.compose.ui.text.SpanStyle(color = TmsGreen, fontWeight = FontWeight.Bold)) {
                    append(stringResource(R.string.login_contact_admin))
                }
            }
            Text(text = forgotText, style = MaterialTheme.typography.bodyMedium, color = TmsTextMutedAlt)

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSubmit,
                enabled = !uiState.isLoading,
                shape = MaterialTheme.shapes.small,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = TmsGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(R.string.login_sign_in_button),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = TmsTextSubtle
        )
        Spacer(modifier = Modifier.height(6.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = MaterialTheme.shapes.small,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = TmsInputBackground,
                unfocusedContainerColor = TmsInputBackground,
                disabledContainerColor = TmsInputBackground,
                focusedIndicatorColor = TmsBorder,
                unfocusedIndicatorColor = TmsBorder,
                disabledIndicatorColor = TmsBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
