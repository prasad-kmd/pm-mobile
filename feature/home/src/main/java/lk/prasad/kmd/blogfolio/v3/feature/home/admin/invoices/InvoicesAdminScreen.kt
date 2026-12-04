package lk.prasad.kmd.blogfolio.v3.feature.home.admin.invoices

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.LoadingState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ErrorState
import lk.prasad.kmd.blogfolio.v3.core.model.Invoice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoicesAdminScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InvoicesAdminViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Invoice Studio") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is InvoicesAdminUiState.Loading -> LoadingState()
            is InvoicesAdminUiState.Error -> ErrorState(state.message, viewModel::refresh)
            is InvoicesAdminUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${state.invoices.size} invoices",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Total: ${state.totalAmount}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    items(state.invoices) { invoice ->
                        InvoiceCard(invoice = invoice)
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceCard(invoice: Invoice) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = invoice.invoiceNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = invoice.clientName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Due: ${invoice.dueDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${invoice.currency} ${String.format("%.2f", invoice.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusChip(status = invoice.status)
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val (color, label) = when (status) {
        "paid" -> MaterialTheme.colorScheme.primary to "Paid"
        "sent" -> MaterialTheme.colorScheme.tertiary to "Sent"
        "overdue" -> MaterialTheme.colorScheme.error to "Overdue"
        else -> MaterialTheme.colorScheme.outline to "Draft"
    }

    SuggestionChip(
        onClick = { },
        label = { Text(label) },
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = color.copy(alpha = 0.1f),
            labelColor = color
        )
    )
}
