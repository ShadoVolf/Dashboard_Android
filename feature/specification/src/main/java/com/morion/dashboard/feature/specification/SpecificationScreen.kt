package com.morion.dashboard.feature.specification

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecificationScreen(
    viewModel: SpecificationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Спецификации") })
        Column(Modifier.padding(12.dp)) {
            OutlinedTextField(
                value = state.typeFilter,
                onValueChange = viewModel::onTypeFilter,
                label = { Text("Тип резонатора") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = { viewModel.load() }) { Text("Загрузить") }
        }
        when {
            state.loading -> LoadingBox()
            state.error != null -> ErrorText(state.error!!)
            else -> DataTable(rows = state.rows, modifier = Modifier.fillMaxSize().padding(4.dp))
        }
    }
}
