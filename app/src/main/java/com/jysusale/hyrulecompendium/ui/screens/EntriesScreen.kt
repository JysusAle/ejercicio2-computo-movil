package com.jysusale.hyrulecompendium.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jysusale.hyrulecompendium.R
import com.jysusale.hyrulecompendium.data.remote.ApiResult
import com.jysusale.hyrulecompendium.data.remote.RetrofitHelper
import com.jysusale.hyrulecompendium.data.remote.safeApiCall
import com.jysusale.hyrulecompendium.data.remote.model.CompendiumEntryDto
import com.jysusale.hyrulecompendium.ui.CompendiumCategory

private sealed interface EntriesUiState {
    data object Loading : EntriesUiState
    data object Empty : EntriesUiState
    data object Error : EntriesUiState
    data class Content(val entries: List<CompendiumEntryDto>) : EntriesUiState
}

@Composable
fun EntriesScreen(
    category: CompendiumCategory,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onEntrySelected: (Int) -> Unit
) {
    var retryKey by remember(category) { mutableIntStateOf(0) }
    var uiState by remember(category) { mutableStateOf<EntriesUiState>(EntriesUiState.Loading) }
    val listState = rememberLazyListState()

    LaunchedEffect(category.apiKey, retryKey) {
        uiState = EntriesUiState.Loading
        uiState = when (val result = safeApiCall {
            RetrofitHelper.hyruleApi.getCategoryEntries(category.apiKey)
        }) {
            is ApiResult.Success -> {
                val entries = result.data
                    .filter { entry -> entry.id != null && !entry.name.isNullOrBlank() }
                    .distinctBy { entry -> entry.id }
                if (entries.isEmpty()) EntriesUiState.Empty else EntriesUiState.Content(entries)
            }
            is ApiResult.HttpError,
            ApiResult.NetworkError,
            ApiResult.InvalidResponse -> EntriesUiState.Error
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.action_back))
            }
            Text(
                text = stringResource(category.labelResource),
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.titleLarge
            )
        }

        when (val state = uiState) {
            EntriesUiState.Loading -> StatusContent(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.entries_loading),
                showProgress = true
            )
            EntriesUiState.Empty -> StatusContent(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.entries_empty)
            )
            EntriesUiState.Error -> StatusContent(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.entries_load_error),
                retry = { retryKey++ }
            )
            is EntriesUiState.Content -> LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = state.entries,
                    key = { entry -> requireNotNull(entry.id) }
                ) { entry ->
                    CompendiumItem(
                        entry = entry,
                        onClick = { selected ->
                            selected.id?.let(onEntrySelected)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusContent(
    modifier: Modifier = Modifier,
    message: String,
    showProgress: Boolean = false,
    retry: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (showProgress) {
            CircularProgressIndicator()
        }
        Text(
            text = message,
            modifier = Modifier.padding(top = if (showProgress) 16.dp else 0.dp)
        )
        if (retry != null) {
            TextButton(onClick = retry) {
                Text(stringResource(R.string.action_retry))
            }
        }
    }
}
