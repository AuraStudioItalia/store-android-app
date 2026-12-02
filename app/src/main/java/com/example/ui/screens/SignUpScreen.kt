package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.openExternalUrl
import com.example.ui.components.pressScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onNavigateBack: () -> Unit,
    onCreateAccount: (nome: String, cognome: String, email: String, password: String, (Boolean, String?) -> Unit) -> Unit,
    onFinishedAccountCreation: (String) -> Unit = {},
    onSendAnonymousPing: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    // Step state: 0 = Benvenuto & Nome/Cognome, 1 = Email & Credenziali, 2 = Sicurezza & Termini/Privacy, 3 = Email di Verifica Inviata
    var currentStep by remember { mutableIntStateOf(0) }

    var nome by remember { mutableStateOf("") }
    var cognome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var termsAccepted by remember { mutableStateOf(false) }
    var privacyAccepted by remember { mutableStateOf(false) }
    var anonymousPingAccepted by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Intercept back key: if in step 1 or 2, go back one step; if in step 0 or 3, exit
    BackHandler(enabled = true) {
        if (!isLoading) {
            when (currentStep) {
                0 -> onNavigateBack()
                1 -> {
                    errorMessage = null
                    currentStep = 0
                }
                2 -> {
                    errorMessage = null
                    currentStep = 1
                }
                3 -> onNavigateBack()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentStep) {
                            0 -> "Come ti chiami?"
                            1 -> "I tuoi accessi"
                            2 -> "Termini e Sicurezza"
                            else -> "Verifica Email"
                        },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (!isLoading) {
                                when (currentStep) {
                                    0 -> onNavigateBack()
                                    1 -> {
                                        errorMessage = null
                                        currentStep = 0
                                    }
                                    2 -> {
                                        errorMessage = null
                                        currentStep = 1
                                    }
                                    3 -> onNavigateBack()
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("btn_signup_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Indietro",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                windowInsets = WindowInsets.statusBars
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated Multi-Step Indicator Header
            if (currentStep < 3) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    val progress by animateFloatAsState(
                        targetValue = (currentStep + 1) / 3f,
                        animationSpec = tween(400, easing = FastOutSlowInEasing),
                        label = "progress_step"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Passaggio ${currentStep + 1} di 3",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = when (currentStep) {
                                0 -> "Profilo"
                                1 -> "Credenziali"
                                else -> "Consensi"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(100.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Friendly Pill Badges for Steps
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepPill(title = "1. Chi sei", isCurrent = currentStep == 0, isDone = currentStep > 0, modifier = Modifier.weight(1f))
                        StepPill(title = "2. Account", isCurrent = currentStep == 1, isDone = currentStep > 1, modifier = Modifier.weight(1f))
                        StepPill(title = "3. Regole", isCurrent = currentStep == 2, isDone = currentStep > 2, modifier = Modifier.weight(1f))
                    }
                }
            }

            // Animated Screen Content with Android Horizontal Slide Transitions
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(380, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(300)))
                                .togetherWith(
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> -fullWidth / 3 },
                                        animationSpec = tween(350, easing = FastOutSlowInEasing)
                                    ) + fadeOut(animationSpec = tween(220))
                                )
                        } else {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> -fullWidth },
                                animationSpec = tween(380, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(300)))
                                .togetherWith(
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> fullWidth / 3 },
                                        animationSpec = tween(350, easing = FastOutSlowInEasing)
                                    ) + fadeOut(animationSpec = tween(220))
                                )
                        }
                    },
                    label = "multi_step_transition"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedVisibility(
                            visible = errorMessage != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(14.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        when (step) {
                            0 -> {
                                // STEP 0: Benvenuto & Nome / Cognome
                                StepHeader(
                                    icon = Icons.Default.WavingHand,
                                    badgeText = "BENVENUTO",
                                    title = "Piacere di conoscerti!",
                                    subtitle = "Iniziamo dalle basi: come ti chiami?"
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                fun advanceFromStep0() {
                                    if (nome.trim().isBlank()) {
                                        errorMessage = "Inserisci il tuo nome per continuare."
                                        return
                                    }
                                    if (cognome.trim().isBlank()) {
                                        errorMessage = "Inserisci il tuo cognome per continuare."
                                        return
                                    }
                                    focusManager.clearFocus()
                                    errorMessage = null
                                    currentStep = 1
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        ),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp)
                                    ) {
                                        Text(
                                            text = "Informazioni personali",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        OutlinedTextField(
                                            value = nome,
                                            onValueChange = {
                                                nome = it
                                                errorMessage = null
                                            },
                                            label = { Text("Nome") },
                                            placeholder = { Text("Es. Mario") },
                                            leadingIcon = {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Text,
                                                imeAction = ImeAction.Next
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                            ),
                                            shape = RoundedCornerShape(100.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = Color.Transparent,
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("input_create_nome")
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        OutlinedTextField(
                                            value = cognome,
                                            onValueChange = {
                                                cognome = it
                                                errorMessage = null
                                            },
                                            label = { Text("Cognome") },
                                            placeholder = { Text("Es. Rossi") },
                                            leadingIcon = {
                                                Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Text,
                                                imeAction = ImeAction.Done
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onDone = { advanceFromStep0() }
                                            ),
                                            shape = RoundedCornerShape(100.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = Color.Transparent,
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("input_create_cognome")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                val step1NextInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = { advanceFromStep0() },
                                    interactionSource = step1NextInteraction,
                                    shape = RoundedCornerShape(100.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .pressScale(step1NextInteraction)
                                        .testTag("btn_step1_next")
                                ) {
                                    Text("Avanti", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }

                            1 -> {
                                // STEP 1: Email & Password
                                StepHeader(
                                    icon = Icons.Default.Email,
                                    badgeText = "CREDENZIALI",
                                    title = "I tuoi dati di accesso",
                                    subtitle = "Inserisci l'email su cui riceverai il link di verifica e scegli una password sicura."
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                fun advanceFromStep1() {
                                    val cleanEmail = email.trim()
                                    if (cleanEmail.isBlank() || !cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                                        errorMessage = "Inserisci un indirizzo email valido."
                                        return
                                    }
                                    if (password.length < 6) {
                                        errorMessage = "La password deve contenere almeno 6 caratteri."
                                        return
                                    }
                                    if (password != confirmPassword) {
                                        errorMessage = "Le due password non coincidono."
                                        return
                                    }
                                    focusManager.clearFocus()
                                    errorMessage = null
                                    currentStep = 2
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        ),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp)
                                    ) {
                                        Text(
                                            text = "Email e Password",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        OutlinedTextField(
                                            value = email,
                                            onValueChange = {
                                                email = it
                                                errorMessage = null
                                            },
                                            label = { Text("Email") },
                                            placeholder = { Text("nome@esempio.it") },
                                            leadingIcon = {
                                                Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Email,
                                                imeAction = ImeAction.Next
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                            ),
                                            shape = RoundedCornerShape(100.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = Color.Transparent,
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("input_create_email")
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        OutlinedTextField(
                                            value = password,
                                            onValueChange = {
                                                password = it
                                                errorMessage = null
                                            },
                                            label = { Text("Password (min. 6 caratteri)") },
                                            leadingIcon = {
                                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            },
                                            trailingIcon = {
                                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                    Icon(
                                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                        contentDescription = "Mostra password"
                                                    )
                                                }
                                            },
                                            singleLine = true,
                                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Password,
                                                imeAction = ImeAction.Next
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                            ),
                                            shape = RoundedCornerShape(100.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = Color.Transparent,
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("input_create_password")
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        OutlinedTextField(
                                            value = confirmPassword,
                                            onValueChange = {
                                                confirmPassword = it
                                                errorMessage = null
                                            },
                                            label = { Text("Conferma Password") },
                                            leadingIcon = {
                                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            },
                                            singleLine = true,
                                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Password,
                                                imeAction = ImeAction.Done
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onDone = { advanceFromStep1() }
                                            ),
                                            shape = RoundedCornerShape(100.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = Color.Transparent,
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("input_create_confirm_password")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            errorMessage = null
                                            currentStep = 0
                                        },
                                        shape = RoundedCornerShape(100.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp)
                                    ) {
                                        Text("Indietro", fontWeight = FontWeight.Bold)
                                    }

                                    val step2NextInteraction = remember { MutableInteractionSource() }
                                    Button(
                                        onClick = { advanceFromStep1() },
                                        interactionSource = step2NextInteraction,
                                        shape = RoundedCornerShape(100.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp)
                                            .pressScale(step2NextInteraction)
                                            .testTag("btn_step2_next")
                                    ) {
                                        Text("Avanti", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            2 -> {
                                // STEP 2: Termini, Condizioni & Privacy Policy
                                StepHeader(
                                    icon = Icons.Default.Policy,
                                    badgeText = "TRASPARENZA",
                                    title = "Quasi pronto!",
                                    subtitle = "Per completare l'iscrizione ad Aura e ricevere la verifica, ti chiediamo di accettare i termini ufficiali."
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp)
                                    ) {
                                        Text(
                                            text = "Consensi e Trattamento Dati",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // CHECKBOX 1: Termini e Condizioni
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = termsAccepted,
                                                onCheckedChange = {
                                                    termsAccepted = it
                                                    errorMessage = null
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                                                modifier = Modifier.testTag("checkbox_accept_terms")
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))

                                            val termsAnnotatedString = buildAnnotatedString {
                                                append("Dichiaro di aver letto e di accettare i ")
                                                pushStringAnnotation(
                                                    tag = "URL",
                                                    annotation = "https://privacy.aurastudioitalia.it/tos"
                                                )
                                                withStyle(
                                                    style = SpanStyle(
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                        textDecoration = TextDecoration.Underline
                                                    )
                                                ) {
                                                    append("Termini e Condizioni")
                                                }
                                                pop()
                                                append(" *")
                                            }

                                            ClickableText(
                                                text = termsAnnotatedString,
                                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                                onClick = { offset ->
                                                    termsAnnotatedString.getStringAnnotations(tag = "URL", start = offset, end = offset)
                                                        .firstOrNull()?.let { annotation ->
                                                            openExternalUrl(context, annotation.item)
                                                        } ?: run {
                                                            termsAccepted = !termsAccepted
                                                            errorMessage = null
                                                        }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // CHECKBOX 2: Privacy Policy
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = privacyAccepted,
                                                onCheckedChange = {
                                                    privacyAccepted = it
                                                    errorMessage = null
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                                                modifier = Modifier.testTag("checkbox_accept_privacy")
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))

                                            val privacyAnnotatedString = buildAnnotatedString {
                                                append("Dichiaro di aver preso visione e di accettare l'Informativa sulla ")
                                                pushStringAnnotation(
                                                    tag = "URL",
                                                    annotation = "https://privacy.aurastudioitalia.it/privacypolicy"
                                                )
                                                withStyle(
                                                    style = SpanStyle(
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                        textDecoration = TextDecoration.Underline
                                                    )
                                                ) {
                                                    append("Privacy Policy")
                                                }
                                                pop()
                                                append(" *")
                                            }

                                            ClickableText(
                                                text = privacyAnnotatedString,
                                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                                onClick = { offset ->
                                                    privacyAnnotatedString.getStringAnnotations(tag = "URL", start = offset, end = offset)
                                                        .firstOrNull()?.let { annotation ->
                                                            openExternalUrl(context, annotation.item)
                                                        } ?: run {
                                                            privacyAccepted = !privacyAccepted
                                                            errorMessage = null
                                                        }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // CHECKBOX 3: Ping Anonimo Mensile (Facoltativa)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = anonymousPingAccepted,
                                                onCheckedChange = {
                                                    anonymousPingAccepted = it
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                                                modifier = Modifier.testTag("checkbox_anonymous_ping")
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))

                                            val pingAnnotatedString = buildAnnotatedString {
                                                append("Vuoi mandare un ping anonimo per la creazione del tuo account? ")
                                                pushStringAnnotation(
                                                    tag = "URL",
                                                    annotation = "https://store.aurastudioitalia.it/wiki/ping.html"
                                                )
                                                withStyle(
                                                    style = SpanStyle(
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                        textDecoration = TextDecoration.Underline
                                                    )
                                                ) {
                                                    append("Cos'è?")
                                                }
                                                pop()
                                            }

                                            ClickableText(
                                                text = pingAnnotatedString,
                                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                                onClick = { offset ->
                                                    pingAnnotatedString.getStringAnnotations(tag = "URL", start = offset, end = offset)
                                                        .firstOrNull()?.let { annotation ->
                                                            openExternalUrl(context, annotation.item)
                                                        } ?: run {
                                                            anonymousPingAccepted = !anonymousPingAccepted
                                                        }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (!isLoading) {
                                                errorMessage = null
                                                currentStep = 1
                                            }
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(100.dp),
                                        modifier = Modifier
                                            .weight(0.8f)
                                            .height(52.dp)
                                    ) {
                                        Text("Indietro", fontWeight = FontWeight.Bold)
                                    }

                                    val submitCreateInteraction = remember { MutableInteractionSource() }
                                    Button(
                                        onClick = {
                                            if (!termsAccepted) {
                                                errorMessage = "È obbligatorio accettare i Termini e Condizioni per registrarsi."
                                                return@Button
                                            }
                                            if (!privacyAccepted) {
                                                errorMessage = "È obbligatorio accettare la Privacy Policy per registrarsi."
                                                return@Button
                                            }

                                            isLoading = true
                                            errorMessage = null

                                            onCreateAccount(
                                                nome.trim(),
                                                cognome.trim(),
                                                email.trim(),
                                                password
                                            ) { success, msg ->
                                                isLoading = false
                                                if (success) {
                                                    if (anonymousPingAccepted) {
                                                        onSendAnonymousPing()
                                                    }
                                                    currentStep = 3
                                                } else {
                                                    errorMessage = msg ?: "Errore durante la creazione dell'account."
                                                }
                                            }
                                        },
                                        enabled = !isLoading,
                                        interactionSource = submitCreateInteraction,
                                        shape = RoundedCornerShape(100.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .height(52.dp)
                                            .pressScale(submitCreateInteraction)
                                            .testTag("btn_submit_create_account")
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(22.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Creazione...", fontWeight = FontWeight.Bold)
                                        } else {
                                            Text("Crea Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                    }
                                }
                            }

                            3 -> {
                                // STEP 3: Email di verifica inviata!
                                Spacer(modifier = Modifier.height(28.dp))

                                val badgeScale = remember { Animatable(0.55f) }
                                LaunchedEffect(Unit) {
                                    badgeScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .graphicsLayer {
                                            scaleX = badgeScale.value
                                            scaleY = badgeScale.value
                                        }
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MarkEmailRead,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(52.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                    text = "Email di verifica inviata!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Abbiamo inviato un messaggio di verifica all'indirizzo:\n\n$email\n\nApri la tua casella di posta e clicca sul link di verifica per attivare il tuo indirizzo. Il tuo account Aura è già attivo e pronto: entra subito in Aura Store per iniziare!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 24.sp
                                )

                                Spacer(modifier = Modifier.height(36.dp))

                                val enterStoreInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = {
                                        onFinishedAccountCreation(nome.trim())
                                        onNavigateBack()
                                    },
                                    interactionSource = enterStoreInteraction,
                                    shape = RoundedCornerShape(100.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .pressScale(enterStoreInteraction)
                                        .testTag("btn_close_signup_success")
                                ) {
                                    Text(
                                        text = "Entra in Aura Store",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StepHeader(
    icon: ImageVector,
    badgeText: String,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(100.dp)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun StepPill(
    title: String,
    isCurrent: Boolean,
    isDone: Boolean,
    modifier: Modifier = Modifier
) {
    val targetBgColor = when {
        isDone -> MaterialTheme.colorScheme.primaryContainer
        isCurrent -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val targetTextColor = when {
        isDone -> MaterialTheme.colorScheme.onPrimaryContainer
        isCurrent -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val bgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 280),
        label = "step_pill_bg"
    )
    val textColor by animateColorAsState(
        targetValue = targetTextColor,
        animationSpec = tween(durationMillis = 280),
        label = "step_pill_fg"
    )

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(100.dp),
        modifier = modifier.height(30.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}

