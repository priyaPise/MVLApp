package com.mvl.app.ui.screen4

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mvl.app.data.model.BookResponse
import com.mvl.app.ui.SharedViewModel
import com.mvl.app.ui.theme.TextGray

/**
 * Screen 4 – History for current month.
 * Shows total count + total price at top.
 * Each item shows A name / B name.
 * Tapping an item restores A & B on Screen 1 (optional enhancement).
 */
@Composable
fun HistoryScreen(
    viewModel: SharedViewModel = hiltViewModel(),
    onItemClick: (BookResponse) -> Unit // navigates back to Screen 1
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHistory()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // ── Totals header ─────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TotalColumn("Total Count", uiState.history.size.toString())
            TotalColumn("Total Price", uiState.history.sumOf { it.price }.toLong().toString())
        }

        Divider()

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        } else {
            LazyColumn {
                items(uiState.history) { book ->
                    HistoryItem(book = book, onClick = { onItemClick(book) })
                    Divider()
                }
            }
        }
    }
}

@Composable
private fun TotalColumn(label: String, value: String) {
    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Text(text = label, color = TextGray, fontSize = 12.sp)
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 24.sp)
    }
}

@Composable
private fun HistoryItem(book: BookResponse, onClick: () -> Unit) {
    // Assign a letter label based on index — simplified here as A/B/C/D sequence
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = "A   ${book.a.name}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "B   ${book.b.name}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
