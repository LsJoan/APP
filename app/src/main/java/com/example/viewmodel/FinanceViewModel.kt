package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.model.Transaction
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("mini_finanzas_prefs", Context.MODE_PRIVATE)

    // Moshi para serializar la lista de transacciones en SharedPreferences
    private val moshi = Moshi.Builder().build()
    private val transactionListType = Types.newParameterizedType(List::class.java, Transaction::class.java)
    private val jsonAdapter = moshi.adapter<List<Transaction>>(transactionListType)

    // Estado para el Balance Total
    private val _balanceState = MutableStateFlow(0.0)
    val balanceState: StateFlow<Double> = _balanceState.asStateFlow()

    // Estado para la lista histórica de transacciones (movimientos)
    private val _transactionsState = MutableStateFlow<List<Transaction>>(emptyList())
    val transactionsState: StateFlow<List<Transaction>> = _transactionsState.asStateFlow()

    // Estados para los campos de texto
    val incomeInput = MutableStateFlow("")
    val expenseInput = MutableStateFlow("")

    val incomeNote = MutableStateFlow("")
    val expenseNote = MutableStateFlow("")

    // Estados para mensajes de error
    private val _incomeError = MutableStateFlow<String?>(null)
    val incomeError: StateFlow<String?> = _incomeError.asStateFlow()

    private val _expenseError = MutableStateFlow<String?>(null)
    val expenseError: StateFlow<String?> = _expenseError.asStateFlow()

    init {
        loadData()
    }

    /**
     * Carga el balance y los movimientos guardados desde SharedPreferences.
     */
    private fun loadData() {
        val savedBalanceString = prefs.getString("balance", "0.0") ?: "0.0"
        _balanceState.value = savedBalanceString.toDoubleOrNull() ?: 0.0

        val savedTransactionsJson = prefs.getString("transactions_json", "[]") ?: "[]"
        try {
            val list = jsonAdapter.fromJson(savedTransactionsJson)
            _transactionsState.value = list ?: emptyList()
        } catch (e: Exception) {
            _transactionsState.value = emptyList()
        }
    }

    /**
     * Guarda el balance y los movimientos en SharedPreferences.
     */
    private fun saveData() {
        prefs.edit().apply {
            putString("balance", _balanceState.value.toString())
            putString("transactions_json", jsonAdapter.toJson(_transactionsState.value))
            apply()
        }
    }

    /**
     * Suma un ingreso al balance actual.
     */
    fun addIncome() {
        val textValue = incomeInput.value.trim()
        val amount = textValue.toDoubleOrNull()

        if (textValue.isEmpty()) {
            _incomeError.value = "Por favor, ingresa un monto"
            return
        }

        if (amount == null || amount <= 0) {
            _incomeError.value = "Ingresa un número positivo válido"
            return
        }

        // Validación exitosa
        _incomeError.value = null

        val note = incomeNote.value.trim().ifEmpty { "Ingreso de dinero" }
        val newTx = Transaction(
            id = UUID.randomUUID().toString(),
            amount = amount,
            isIncome = true,
            timestamp = System.currentTimeMillis(),
            note = note
        )

        _balanceState.value += amount
        _transactionsState.value = listOf(newTx) + _transactionsState.value

        // Limpiar campos
        incomeInput.value = ""
        incomeNote.value = ""

        saveData()
    }

    /**
     * Resta un gasto al balance actual.
     */
    fun subtractExpense() {
        val textValue = expenseInput.value.trim()
        val amount = textValue.toDoubleOrNull()

        if (textValue.isEmpty()) {
            _expenseError.value = "Por favor, ingresa un monto"
            return
        }

        if (amount == null || amount <= 0) {
            _expenseError.value = "Ingresa un número positivo válido"
            return
        }

        // Validación exitosa
        _expenseError.value = null

        val note = expenseNote.value.trim().ifEmpty { "Gasto de dinero" }
        val newTx = Transaction(
            id = UUID.randomUUID().toString(),
            amount = amount,
            isIncome = false,
            timestamp = System.currentTimeMillis(),
            note = note
        )

        _balanceState.value -= amount
        _transactionsState.value = listOf(newTx) + _transactionsState.value

        // Limpiar campos
        expenseInput.value = ""
        expenseNote.value = ""

        saveData()
    }

    /**
     * Reinicia el balance general y limpia el historial.
     */
    fun resetBalance() {
        _balanceState.value = 0.0
        _transactionsState.value = emptyList()
        _incomeError.value = null
        _expenseError.value = null
        incomeInput.value = ""
        expenseInput.value = ""
        incomeNote.value = ""
        expenseNote.value = ""

        saveData()
    }

    /**
     * Elimina un movimiento individual del historial (Bonus para comodidad de usuario).
     */
    fun deleteTransaction(tx: Transaction) {
        if (tx.isIncome) {
            _balanceState.value -= tx.amount
        } else {
            _balanceState.value += tx.amount
        }
        _transactionsState.value = _transactionsState.value.filter { it.id != tx.id }
        saveData()
    }
}
