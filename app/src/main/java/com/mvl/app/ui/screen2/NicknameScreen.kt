package com.mvl.app.ui.screen2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mvl.app.ui.SharedViewModel
import com.mvl.app.ui.theme.Black
import com.mvl.app.ui.theme.TextGray
import com.mvl.app.ui.theme.Yellow

/**
 * Screen 2 – Shows selected A/B location info, allows setting a nickname (max 20 chars).
 * After confirming, navigates back to Screen 1 where the label shows the nickname.
 */
@Composable
fun NicknameScreen(
    slot: String,
    viewModel: SharedViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val location = if (slot == "A") uiState.locationA else uiState.locationB
    var nickname by remember { mutableStateOf(location?.nickname ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // ── A/B Header ────────────────────────────────────────────────────────
        Text(
            text = slot,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = location?.name ?: "",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(12.dp))

        // AQI row
        LabelValueRow(label = "aqi", value = location?.aqi?.toString() ?: "0")

        // Nickname row (show current if set)
        if (location?.nickname?.isNotBlank() == true) {
            LabelValueRow(label = "nickname", value = location.nickname)
        }

        Spacer(modifier = Modifier.weight(1f))

        // Nickname input
        OutlinedTextField(
            value = nickname,
            onValueChange = { if (it.length <= 20) nickname = it },
            placeholder = { Text("nickname", color = TextGray) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Confirm button (V)
        Button(
            onClick = {
                viewModel.setNickname(slot, nickname.trim())
                onBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("✓", color = Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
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
        Text(text = value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
    Divider(color = androidx.compose.ui.graphics.Color.LightGray, thickness = 0.5.dp)
}
