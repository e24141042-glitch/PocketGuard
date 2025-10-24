package com.vic.agora.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vic.agora.data.TransactionEntity
import com.vic.agora.data.TransactionType
import com.vic.agora.ui.TransactionViewModel
import com.vic.agora.data.StandardIncomeCategories
import com.vic.agora.data.StandardExpenseCategories
import androidx.compose.material3.ExperimentalMaterial3Api
import com.vic.agora.ui.ThemeViewModel
import com.vic.agora.ui.theme.ThemeOption
import com.vic.agora.ui.UiState
import com.vic.agora.ui.MessageType
import com.vic.agora.ui.UserMessage

// Add imports for icon and animation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Divider
import androidx.compose.material3.contentColorFor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(viewModel: TransactionViewModel, themeViewModel: ThemeViewModel, modifier: Modifier = Modifier) {
    val transactions by viewModel.transactions.collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    val userMessages by viewModel.userMessages.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showThemeMenu by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    
    // Simulate loading when transactions change
    LaunchedEffect(transactions) {
        isLoading = true
        kotlinx.coroutines.delay(300) // Brief delay for animation
        isLoading = false
    }
    
    // Show the latest message as a snackbar
    userMessages.firstOrNull()?.let { message ->
        LaunchedEffect(message) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(message.message)
                viewModel.dismissMessage(message.id)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PocketGuard") },
                actions = {
                    Box {
                        TextButton(onClick = { showThemeMenu = !showThemeMenu }) { Text("Theme") }
                        DropdownMenu(expanded = showThemeMenu, onDismissRequest = { showThemeMenu = false }) {
                            ThemeOption.values().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.name) },
                                    onClick = {
                                        themeViewModel.setTheme(option)
                                        showThemeMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            // Animate color to smoothly reflect theme changes
            val fabColor by animateColorAsState(
                targetValue = MaterialTheme.colorScheme.primary,
                label = "fabColor"
            )
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = fabColor,
                contentColor = contentColorFor(fabColor)
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Add transaction")
            }
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(16.dp)
            ) { data ->
                val messageType = userMessages.firstOrNull()?.type ?: MessageType.INFO
                MessageSnackbar(
                    message = data.visuals.message,
                    type = messageType,
                    onDismiss = { data.dismiss() }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Animated balance card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .animateContentSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Current Balance",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$ ${String.format("%.2f", viewModel.computeBalance())}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                // Loading indicator
                AnimatedVisibility(
                    visible = isLoading,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                
                // Transactions list with animation
                AnimatedVisibility(
                    visible = !isLoading,
                    enter = fadeIn(animationSpec = tween(durationMillis = 300)),
                    exit = fadeOut(animationSpec = tween(durationMillis = 150))
                ) {
                    if (transactions.isEmpty()) {
                        // Empty state
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No transactions yet. Add one!",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(transactions) { transaction ->
                                TransactionRow(
                                    t = transaction,
                                    onDelete = { viewModel.deleteTransaction(transaction) }
                                )
                            }
                        }
                    }
                }
            }
            
            // Operation state overlay
            if (operationState is UiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .zIndex(10f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { amount, type, category, note ->
                viewModel.addTransaction(amount, type, category, note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun TransactionRow(t: TransactionEntity, onDelete: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    
    // Animate card elevation and background color based on expansion state
    val elevation by animateDpAsState(
        targetValue = if (isExpanded) 8.dp else 2.dp,
        label = "cardElevation"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = if (t.type == TransactionType.INCOME) 
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isExpanded) 0.15f else 0.05f)
        else 
            MaterialTheme.colorScheme.errorContainer.copy(alpha = if (isExpanded) 0.15f else 0.05f),
        label = "backgroundColor"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(modifier = Modifier.animateContentSize()) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t.category,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (!t.note.isNullOrBlank() || isExpanded) {
                        AnimatedVisibility(visible = !t.note.isNullOrBlank()) {
                            Text(
                                text = t.note ?: "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                
                val prefix = if (t.type == TransactionType.INCOME) "+" else "-"
                val amountColor = if (t.type == TransactionType.INCOME) 
                    MaterialTheme.colorScheme.primary
                else 
                    MaterialTheme.colorScheme.error
                
                Text(
                    text = "$prefix${String.format("%.2f", t.amount)}",
                    color = amountColor,
                    style = MaterialTheme.typography.titleMedium
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete transaction",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            // Show additional details when expanded
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Text(
                         text = "Type: " + t.type.name.lowercase().replaceFirstChar { it.uppercase() },
                         style = MaterialTheme.typography.bodyMedium
                     )
                     val dateText = remember(t.timestamp) {
                         java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(java.util.Date(t.timestamp))
                     }
                     Text(
                         text = "Date: $dateText",
                         style = MaterialTheme.typography.bodyMedium
                     )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onAdd: (amount: Double, type: TransactionType, category: String, note: String?) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toDoubleOrNull()
                if (amount != null && category.isNotBlank()) {
                    onAdd(amount, type, category, note.takeIf { it.isNotBlank() })
                }
            }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text("Add Transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Type:")
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = type == TransactionType.EXPENSE,
                        onClick = { type = TransactionType.EXPENSE },
                        label = { Text("Expense") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = type == TransactionType.INCOME,
                        onClick = { type = TransactionType.INCOME },
                        label = { Text("Income") }
                    )
                }

                var expanded by remember { mutableStateOf(false) }
                val categories = if (type == TransactionType.EXPENSE) StandardExpenseCategories else StandardIncomeCategories

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true),
                        singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = false
                )
            }
        }
    )
}

@Composable
fun MessageSnackbar(
    message: String,
    type: MessageType,
    onDismiss: () -> Unit
) {
    val backgroundColor = when (type) {
        MessageType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
        MessageType.ERROR -> MaterialTheme.colorScheme.errorContainer
        MessageType.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
        MessageType.INFO -> MaterialTheme.colorScheme.surfaceVariant
    }
    
    val contentColor = when (type) {
        MessageType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
        MessageType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
        MessageType.WARNING -> MaterialTheme.colorScheme.onTertiaryContainer
        MessageType.INFO -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    val icon = when (type) {
        MessageType.SUCCESS -> Icons.Default.CheckCircle
        MessageType.ERROR -> Icons.Default.Error
        MessageType.WARNING -> Icons.Default.Warning
        MessageType.INFO -> Icons.Default.Info
    }
    
    Snackbar(
        containerColor = backgroundColor,
        contentColor = contentColor,
        action = {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = contentColor
                )
            }
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(message)
        }
    }
}