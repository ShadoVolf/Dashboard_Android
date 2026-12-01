package com.morion.dashboard.feature.tempprofile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.morion.dashboard.core.ui.DataTable
import com.morion.dashboard.core.ui.ErrorText
import com.morion.dashboard.core.ui.LoadingBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TempProfileScreen(
    viewModel: TempProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Температурные профили / интервалы") })
        when {
            state.loading -> LoadingBox()
            state.error != null -> ErrorText(state.error!!)
            state.selectedProfile != null -> {
                Column(Modifier.padding(8.dp)) {
                    Text("Профиль: ${state.selectedProfile}")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "← К списку",
                        modifier = Modifier
                            .clickable { viewModel.clearSelection() }
                            .padding(8.dp),
                    )
                    DataTable(rows = state.profileRows, modifier = Modifier.fillMaxSize())
                }
            }
            else -> {
                LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
                    items(state.names) { name ->
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.selectProfile(name) },
                        ) {
                            Text(name, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }
    }
}
