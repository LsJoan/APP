package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Transaction
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FinanceViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.navigationBars
                ) { innerPadding ->
                    FinanceDashboardScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun FinanceDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: FinanceViewModel = viewModel()
) {
    val balance by viewModel.balanceState.collectAsState()
    val transactions by viewModel.transactionsState.collectAsState()

    val incomeInput by viewModel.incomeInput.collectAsState()
    val expenseInput by viewModel.expenseInput.collectAsState()

    val incomeNote by viewModel.incomeNote.collectAsState()
    val expenseNote by viewModel.expenseNote.collectAsState()

    val incomeError by viewModel.incomeError.collectAsState()
    val expenseError by viewModel.expenseError.collectAsState()

    val haptic = LocalHapticFeedback.current

    // Estado para controlar el diálogo de confirmación de reinicio
    var showResetDialog by remember { mutableStateOf(false) }

    // Colores para el balance
    val (balanceColor, balanceBgColor, balanceLabelColor) = when {
        balance > 0.0 -> Triple(
            Color(0xFF2E7D32), // Verde bosque elegante
            Color(0xFFE8F5E9), // Fondo verde claro suave
            Color(0xFF1B5E20)  // Texto verde oscuro
        )
        balance < 0.0 -> Triple(
            Color(0xFFD32F2F), // Rojo elegante
            Color(0xFFFFEBEE), // Fondo rojo claro suave
            Color(0xFFB71C1C)  // Texto rojo oscuro
        )
        else -> Triple(
            Color(0xFF616161), // Gris neutro oscuro
            Color(0xFFF5F5F5), // Fondo gris claro suave
            Color(0xFF212121)  // Texto gris oscuro
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = "¿Reiniciar Mini Finanzas?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "Esta acción eliminará permanentemente todo tu historial de transacciones y restablecerá tu balance actual a cero. Esta acción es irreversible."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.resetBalance()
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reiniciar Todo", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Usamos LazyColumn para que sea responsive, scrollable y maneje teclados de forma óptima
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFC)), // Fondo claro moderno y sutil
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = WindowInsets.navigationBars.asPaddingValues()
    ) {
        // Cabecera de la App
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mini Finanzas",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF101828),
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Tu contabilidad personal, instantánea.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF667085)
                    )
                }

                // Botón de Reinicio en la barra superior
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showResetDialog = true
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.White, CircleShape)
                        .clip(CircleShape)
                        .testTag("reset_balance_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reiniciar Balance",
                        tint = Color(0xFF667085)
                    )
                }
            }
        }

        // Card del Balance Grande Centrado
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 24.dp)
                    .testTag("balance_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = balanceBgColor
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BALANCE ACTUAL",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = balanceColor.copy(alpha = 0.8f),
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Transición de texto animada al actualizar balance
                    AnimatedContent(
                        targetState = balance,
                        label = "BalanceAnimation"
                    ) { targetBalance ->
                        Text(
                            text = formatCurrency(targetBalance),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 42.sp
                            ),
                            color = balanceColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("balance_value_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tip sutil o estado descriptivo
                    val statusText = when {
                        balance > 0.0 -> "¡Vas súper bien! Tienes superávit positivo. 📈"
                        balance < 0.0 -> "Cuidado, estás con balance negativo. 📉"
                        else -> "Balance en cero. Agrega un ingreso para empezar. 📝"
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = balanceLabelColor.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Formularios de Ingresos y Gastos
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // SECCIÓN INGRESOS
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("income_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFFE8F5E9), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black), color = Color(0xFF2E7D32))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sumar Ingreso",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF101828)
                            )
                        }

                        // Campo numérico de ingreso
                        OutlinedTextField(
                            value = incomeInput,
                            onValueChange = { newValue ->
                                // Validaciones rápidas de escritura
                                if (newValue.all { it.isDigit() || it == '.' || it == ',' }) {
                                    viewModel.incomeInput.value = newValue
                                }
                            },
                            label = { Text("Monto del ingreso ($)") },
                            placeholder = { Text("Ej: 500") },
                            isError = incomeError != null,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2E7D32),
                                focusedLabelColor = Color(0xFF2E7D32),
                                cursorColor = Color(0xFF2E7D32)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("income_input")
                        )

                        // Opcional: Concepto o etiqueta rápida
                        OutlinedTextField(
                            value = incomeNote,
                            onValueChange = { viewModel.incomeNote.value = it },
                            label = { Text("Nota / Concepto (Opcional)") },
                            placeholder = { Text("Ej: Sueldo, Venta, Regalo") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (incomeError != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = incomeError ?: "",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.addIncome()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E7D32)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_income_button")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sumar Ingreso", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // SECCIÓN GASTOS
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("expense_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFFFFEBEE), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("-", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black), color = Color(0xFFD32F2F))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Restar Gasto",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF101828)
                            )
                        }

                        // Campo numérico de gasto
                        OutlinedTextField(
                            value = expenseInput,
                            onValueChange = { newValue ->
                                if (newValue.all { it.isDigit() || it == '.' || it == ',' }) {
                                    viewModel.expenseInput.value = newValue
                                }
                            },
                            label = { Text("Monto del gasto ($)") },
                            placeholder = { Text("Ej: 120") },
                            isError = expenseError != null,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFD32F2F),
                                focusedLabelColor = Color(0xFFD32F2F),
                                cursorColor = Color(0xFFD32F2F)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expense_input")
                        )

                        // Opcional: Concepto o etiqueta rápida
                        OutlinedTextField(
                            value = expenseNote,
                            onValueChange = { viewModel.expenseNote.value = it },
                            label = { Text("Nota / Concepto (Opcional)") },
                            placeholder = { Text("Ej: Cena, Alquiler, Transporte") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (expenseError != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = expenseError ?: "",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.subtractExpense()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD32F2F)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("subtract_expense_button")
                        ) {
                            Text("-", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restar Gasto", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // HISTORIAL DE MOVIMIENTOS RECIENTES
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .testTag("history_section_container")
            ) {
                Text(
                    text = "Últimos Movimientos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101828),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (transactions.isEmpty()) {
                    // Estado vacío amigable
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFF98A2B3),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Sin movimientos registrados aún.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF667085),
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Los ingresos y gastos que agregues aparecerán aquí.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF98A2B3),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Renderizar los elementos históricos dinámicamente
        items(
            items = transactions,
            key = { it.id }
        ) { tx ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            ) {
                TransactionHistoryItem(
                    transaction = tx,
                    onDelete = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.deleteTransaction(tx)
                    }
                )
            }
        }

        // Espaciador final para evitar choque con barra de navegación del sistema
        item {
            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
fun TransactionHistoryItem(
    transaction: Transaction,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val txColor = if (transaction.isIncome) Color(0xFF2E7D32) else Color(0xFFD32F2F)
    val prefix = if (transaction.isIncome) "+" else "-"
    val txBgColor = if (transaction.isIncome) Color(0xFFE8F5E9) else Color(0xFFFFFFEBEE)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_item_${transaction.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Indicador circular de Tipo
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(txBgColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = prefix,
                        style = MaterialTheme.typography.titleMedium,
                        color = txColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Detalles del movimiento
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.note,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF101828),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatDateTime(transaction.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF667085)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$prefix ${formatCurrency(transaction.amount)}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Black,
                    color = txColor,
                    modifier = Modifier.testTag("tx_amount_${transaction.id}")
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_tx_button_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Borrar transacción",
                        tint = Color(0xFFFDA29B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Formatea un valor monetario Double en la visualización en pesos/euros del sistema.
 */
fun formatCurrency(amount: Double): String {
    return try {
        val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
        format.format(amount)
    } catch (e: Exception) {
        val absAmount = Math.abs(amount)
        val formatted = String.format(Locale.US, "%.2f", absAmount)
        val parts = formatted.split(".")
        val integerPart = parts[0].reversed().chunked(3).joinToString(".").reversed()
        val decimalPart = parts[1]
        val sign = if (amount < 0) "-" else ""
        "$sign$ $integerPart,$decimalPart"
    }
}

/**
 * Formatea la marca de tiempo de la transacción en un formato leíble en español.
 */
fun formatDateTime(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("dd LLL yyyy, HH:mm", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        "Reciente"
    }
}
