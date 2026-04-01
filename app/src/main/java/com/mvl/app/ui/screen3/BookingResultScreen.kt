package com.mvl.app.ui.screen3

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mvl.app.ui.SharedViewModel
import com.mvl.app.ui.theme.Black
import com.mvl.app.ui.theme.TextGray
import com.mvl.app.ui.theme.Yellow

/**
 * Screen 3 – Displays the booking result (A, B, price).
 * Navigates to Screen 4 (History) via button.
 * Back navigation returns Screen 1 to initial state.
 */
@Composable
fun BookingResultScreen(
    viewModel: SharedViewModel = hiltViewModel(),
    onNavigateToHistory: () -> Unit,
    onBack: () -> Unit  // will reset state
) {
    val uiState by viewModel.uiState.collectAsState()
    val result = uiState.bookingResult

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (result == null) {
            CircularProgressIndicator()
            return@Column
        }

        // A
        SectionHeader("A")
        LabelValueRow("latitude", result.a.latitude.toString())
        LabelValueRow("longitude", result.a.longitude.toString())
        LabelValueRow("aqi", result.a.aqi.toString())
        LabelValueRow("name", result.a.name)

        Spacer(modifier = Modifier.height(20.dp))

        // B
        SectionHeader("B")
        LabelValueRow("latitude", result.b.latitude.toString())
        LabelValueRow("longitude", result.b.longitude.toString())
        LabelValueRow("aqi", result.b.aqi.toString())
        LabelValueRow("name", result.b.name)

        Spacer(modifier = Modifier.height(20.dp))

        // Price
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("price", color = TextGray, fontSize = 14.sp)
            Text(
                text = result.price.toLong().toString(),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Navigate to History
        Button(
            onClick = onNavigateToHistory,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("View History", color = Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }

    // Handle back navigation: reset state
    LaunchedEffect(Unit) {
        // We register the back intent via the caller (MainActivity NavGraph)
    }
}

@Composable
private fun SectionHeader(slot: String) {
    Text(
        text = slot,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun LabelValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextGray, fontSize = 13.sp)
        Text(text = value, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
    Divider(color = androidx.compose.ui.graphics.Color.LightGray, thickness = 0.5.dp)
}
