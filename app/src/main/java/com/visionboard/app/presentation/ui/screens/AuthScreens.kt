package com.visionboard.app.presentation.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.visionboard.app.presentation.ui.auth.LeafHeader
import com.visionboard.app.presentation.ui.auth.LeafSprig
import com.visionboard.app.presentation.ui.theme.ErrorRed
import com.visionboard.app.presentation.ui.theme.InkMuted
import com.visionboard.app.presentation.ui.theme.LocalAppColors
import com.visionboard.app.presentation.ui.theme.Page
import com.visionboard.app.presentation.ui.theme.White
import com.visionboard.app.presentation.viewmodel.AuthViewModel

// The sign-in screens use a deeper forest green than the rest of the app.
private val Forest = Color(0xFF41734D)
private val ForestDeep: Color @Composable get() = LocalAppColors.current.loginText
private val Sage: Color @Composable get() = LocalAppColors.current.loginField

private fun isEmail(text: String) = Patterns.EMAIL_ADDRESS.matcher(text.trim()).matches()

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onSignUpClick: () -> Unit = {},
    onGuestClick: () -> Unit = {}
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val authState by viewModel.authState.observeAsState()
    val isLoading = authState?.isLoading ?: false
    val errorMessage = authState?.errorMessage

    BoxWithConstraints(Modifier.fillMaxSize().background(Page)) {
        val headerHeight = min(maxHeight * 0.30f, 300.dp)
        // At least a full screen tall, so the button rests near the bottom; taller content scrolls.
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LeafHeader(Modifier.fillMaxWidth().height(headerHeight))
                Spacer(Modifier.height(4.dp))
                Title("Welcome Back", "Log in to VisionBoard+")
                Form {
                    Field(email, { email = it }, "Email", Icons.Default.Email, !isLoading, KeyboardType.Email)
                    PasswordField(password, { password = it }, "Password", !isLoading, ImeAction.Done)
                    ErrorText(errorMessage)
                    authState?.infoMessage?.let {
                        Text(it, color = ForestDeep, style = MaterialTheme.typography.bodyMedium)
                    }
                    TextButton(
                        onClick = { viewModel.sendPasswordReset(email) },
                        enabled = !isLoading && isEmail(email),
                        // It says what to do, so it must be readable while it can't be tapped.
                        colors = ButtonDefaults.textButtonColors(disabledContentColor = InkMuted),
                        modifier = Modifier.align(Alignment.End)
                    ) { Text(if (isEmail(email)) "Forgot password?" else "Forgot password? Type your email first") }
                }
            }
            Form {
                PillButton(
                    label = "Log in",
                    enabled = email.isNotEmpty() && password.isNotEmpty() && !isLoading,
                    loading = isLoading
                ) { viewModel.signIn(email, password) }

                SwitchRow("Don't have an account?", "Sign up", !isLoading, onSignUpClick)
                TextButton(
                    onClick = onGuestClick,
                    enabled = !isLoading,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { Text("Continue without an account", color = InkMuted) }
            }
        }
    }
}

@Composable
fun SignUpScreen(viewModel: AuthViewModel, onSignInClick: () -> Unit = {}) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }

    val authState by viewModel.authState.observeAsState()
    val isLoading = authState?.isLoading ?: false
    val errorMessage = authState?.errorMessage
    val mismatch = confirmPassword.isNotEmpty() && password != confirmPassword

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Page)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().widthIn(max = 464.dp).padding(start = 28.dp, top = 24.dp)) {
            IconButton(
                onClick = onSignInClick,
                enabled = !isLoading,
                modifier = Modifier.background(Sage, CircleShape)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Back", tint = ForestDeep)
            }
        }
        Spacer(Modifier.height(20.dp))
        Title("Register", "Create your new account")
        Form {
            Field(name, { name = it }, "Full name", Icons.Default.Person, !isLoading, KeyboardType.Text)
            Field(
                email, { email = it }, "Email", Icons.Default.Email, !isLoading, KeyboardType.Email,
                trailing = if (isEmail(email)) {
                    { Icon(Icons.Default.Check, contentDescription = "Looks like an email address", tint = ForestDeep) }
                } else null
            )
            PasswordField(password, { password = it }, "Password", !isLoading, ImeAction.Next)
            PasswordField(
                confirmPassword, { confirmPassword = it }, "Confirm password", !isLoading, ImeAction.Done,
                isError = mismatch
            )
            ErrorText(if (mismatch) "The passwords don't match" else errorMessage)
            PillButton(
                label = "Create account",
                enabled = email.isNotEmpty() && password.isNotEmpty() &&
                    confirmPassword.isNotEmpty() && password == confirmPassword && !isLoading,
                loading = isLoading
            ) { viewModel.signUp(name, email, password) }
            SwitchRow("Already have an account?", "Sign in", !isLoading, onSignInClick)
        }
    }
}

/** A column that stays a comfortable width on tablets and larger screens. */
@Composable
private fun Form(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.widthIn(max = 464.dp).fillMaxWidth().padding(horizontal = 32.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun Title(title: String, subtitle: String) {
    Box(Modifier.widthIn(max = 464.dp).fillMaxWidth()) {
        LeafSprig(Modifier.align(Alignment.CenterEnd).size(width = 56.dp, height = 72.dp))
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = ForestDeep)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        }
    }
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    keyboard: KeyboardType,
    imeAction: ImeAction = ImeAction.Next,
    isError: Boolean = false,
    visual: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(12.dp)
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        trailingIcon = trailing,
        enabled = enabled,
        isError = isError,
        singleLine = true,
        visualTransformation = visual,
        keyboardOptions = KeyboardOptions(
            capitalization = if (keyboard == KeyboardType.Text) KeyboardCapitalization.Words else KeyboardCapitalization.None,
            autoCorrectEnabled = keyboard == KeyboardType.Text,
            keyboardType = keyboard,
            imeAction = imeAction
        ),
        interactionSource = interaction,
        shape = shape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Sage,
            unfocusedContainerColor = Sage,
            disabledContainerColor = Sage.copy(alpha = 0.5f),
            errorContainerColor = Sage,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
            focusedLabelColor = ForestDeep,
            unfocusedLabelColor = ForestDeep,
            focusedLeadingIconColor = ForestDeep,
            unfocusedLeadingIconColor = ForestDeep,
            cursorColor = ForestDeep
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, if (isError) ErrorRed else if (focused) ForestDeep else Color.Transparent, shape)
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    imeAction: ImeAction,
    isError: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    Field(
        value, onValueChange, label, Icons.Default.Lock, enabled, KeyboardType.Password, imeAction, isError,
        visual = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = {
            IconButton(onClick = { visible = !visible }, enabled = enabled) {
                Icon(
                    if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password",
                    tint = ForestDeep
                )
            }
        }
    )
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) {
        Text(message, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PillButton(label: String, enabled: Boolean, loading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Forest,
            contentColor = White,
            disabledContainerColor = if (loading) Forest else Forest.copy(alpha = 0.45f),
            disabledContentColor = White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(color = White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        } else {
            Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ColumnScope.SwitchRow(question: String, action: String, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        Text(question, color = InkMuted, style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onClick, enabled = enabled) {
            Text(action, color = ForestDeep, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
        }
    }
}
