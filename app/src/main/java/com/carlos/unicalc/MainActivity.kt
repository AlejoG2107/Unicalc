package com.carlos.unicalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlos.unicalc.ui.LoginDialog
import com.carlos.unicalc.ui.ProfileDialog
import com.carlos.unicalc.ui.RegisterDialog
import com.carlos.unicalc.ui.theme.UniCalcTheme
import com.carlos.unicalc.utils.SessionManager

class MainActivity : ComponentActivity() {
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this,)

        setContent {
            UniCalcTheme {
                UniCalcApp(sessionManager = sessionManager)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniCalcApp(sessionManager: SessionManager) {
    var isLoggedIn by remember { mutableStateOf(sessionManager.isLoggedIn()) }
    var currentUser by remember { mutableStateOf(sessionManager.getUser()) }

    var showLoginDialog by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    // Categorías disponibles
    val categories = listOf(
        "📏 Longitud", "⚖️ Masa", "🌡️ Temperatura",
        "⏱️ Tiempo", "💾 Almacenamiento", "🚀 Velocidad",
        "💵 Moneda", "📐 Área", "🧪 Volumen"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isLoggedIn) "UniCalc - ${currentUser?.nombres ?: ""}" else "UniCalc",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    Button(
                        onClick = {
                            if (isLoggedIn) {
                                showProfileDialog = true
                            } else {
                                showLoginDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(if (isLoggedIn) "👤 Mi cuenta" else "🔐 Iniciar sesión")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Grid de categorías en la parte superior
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        CategoryButton(category = category)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Área de conversión en el centro
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                ConversorCentral()
            }
        }
    }

    // Diálogos
    if (showLoginDialog) {
        LoginDialog(
            onLoginSuccess = { email, password ->
                if (sessionManager.loginUser(email, password)) {
                    isLoggedIn = true
                    currentUser = sessionManager.getUser()
                    showLoginDialog = false
                }
            },
            onRegisterClick = {
                showLoginDialog = false
                showRegisterDialog = true
            },
            onDismiss = { showLoginDialog = false }
        )
    }

    if (showRegisterDialog) {
        RegisterDialog(
            onRegisterSuccess = { user ->
                if (sessionManager.registerUser(user)) {
                    sessionManager.saveUser(user)
                    isLoggedIn = true
                    currentUser = user
                    showRegisterDialog = false
                }
            },
            onDismiss = { showRegisterDialog = false }
        )
    }

    if (showProfileDialog && currentUser != null) {
        ProfileDialog(
            user = currentUser,
            onLogout = {
                sessionManager.logout()
                isLoggedIn = false
                currentUser = null
                showProfileDialog = false
            },
            onDismiss = { showProfileDialog = false }
        )
    }
}

class ExperimentalMaterial3Api(markerClass: Any) {

}

@Composable
fun CategoryButton(category: String) {
    Button(
        onClick = { /* Acción al seleccionar categoría */ },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = category,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

@Composable
fun ConversorCentral() {
    var inputValue by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0.0") }
    var fromUnit by remember { mutableStateOf("Metros") }
    var toUnit by remember { mutableStateOf("Kilómetros") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Convertidor Inteligente",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Entrada de valor
            OutlinedTextField(
                value = inputValue,
                onValueChange = { newValue ->
                    inputValue = newValue
                    // Conversión simple de ejemplo (metros a kilómetros)
                    result = (newValue.toDoubleOrNull()?.div(1000) ?: 0.0).toString()
                    if (result == "0.0" && newValue.isNotBlank()) result = "0.0"
                },
                label = { Text("Ingrese valor ($fromUnit)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Selectores de unidades (simplificados)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Selector unidad origen
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = fromUnit,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "→",
                    modifier = Modifier.padding(horizontal = 8.dp),
                    fontSize = 20.sp
                )

                // Selector unidad destino
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = toUnit,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Resultado
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Resultado ($toUnit):",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = result,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}