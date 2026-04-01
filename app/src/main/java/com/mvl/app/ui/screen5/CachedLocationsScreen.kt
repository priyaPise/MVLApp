package com.mvl.app.ui.screen5

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mvl.app.data.model.LocationInfo
import com.mvl.app.ui.SharedViewModel

/**
 * Screen 5 – Lets the user pick from previously cached locations.
 * Shown when A or B is not yet set and the user taps the corresponding label.
 * Button label updates based on which slot is being set (Set A / Set B).
 */
@Composable
fun CachedLocationsScreen(
    slot: String,
    viewModel: SharedViewModel = hiltViewModel(),
    onLocationSelected: () -> Unit
) {
    val cached = remember { viewModel.getCachedLocations() }
    val labels = ('A'..'Z').map { it.toString() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Set $slot",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        if (cached.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No cached locations yet.\nMove the map and set a location first.")
            }
        } else {
            LazyColumn {
                itemsIndexed(cached) { index, location ->
                    CachedLocationItem(
                        label = labels.getOrElse(index) { index.toString() },
                        location = location,
                        onClick = {
                            viewModel.setLocationFromCache(slot, location)
                            onLocationSelected()
                        }
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
private fun CachedLocationItem(
    label: String,
    location: LocationInfo,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.width(32.dp)
        )
        Text(
            text = location.nickname.ifBlank { location.name },
            fontSize = 14.sp
        )
    }
}
