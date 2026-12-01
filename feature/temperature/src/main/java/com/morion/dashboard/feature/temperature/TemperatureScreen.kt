package com.morion.dashboard.feature.temperature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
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

/**
 * Temperature_Measure — просмотр и анализ данных (без управления приборами).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemperatureScreen(
    viewModel: TemperatureViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Температурные измерения (данные)") })
        Column(Modifier.padding(12.dp)) {
            OutlinedTextField(
                value = state.specFilter,
                onValueChange = viewModel::onSpecFilter,
                label = { Text("Спецификация") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.mskFilter,
                onValueChange = viewModel::onMskFilter,
                label = { Text("МСК (для детализации)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = { viewModel.loadBatches() }) { Text("Список партий") }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { viewModel.loadMeasure() },
                enabled = state.mskFilter.isNotBlank(),
            ) { Text("Данные по МСК") }
        }
        when {
            state.loading -> LoadingBox()
            state.error != null -> ErrorText(state.error!!)
            else -> DataTable(rows = state.rows, modifier = Modifier.fillMaxSize().padding(4.dp))
        }
    }
}
