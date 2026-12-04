package com.jysusale.hyrulecompendium.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jysusale.hyrulecompendium.R
import com.jysusale.hyrulecompendium.data.remote.ApiResult
import com.jysusale.hyrulecompendium.data.remote.RetrofitHelper
import com.jysusale.hyrulecompendium.data.remote.safeApiCall
import com.jysusale.hyrulecompendium.data.remote.model.CompendiumEntryDto
import com.jysusale.hyrulecompendium.ui.components.EntryImage
import com.jysusale.hyrulecompendium.ui.components.isUsableImageUrl

private sealed interface EntryDetailUiState {
    data object Loading : EntryDetailUiState
    data object Empty : EntryDetailUiState
    data object Error : EntryDetailUiState
    data class Content(val entry: CompendiumEntryDto) : EntryDetailUiState
}

@Composable
fun EntryDetailScreen(
    entryId: Int,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var retryKey by remember(entryId) { mutableIntStateOf(0) }
    var uiState by remember(entryId) {
        mutableStateOf<EntryDetailUiState>(EntryDetailUiState.Loading)
    }

    LaunchedEffect(entryId, retryKey) {
        uiState = EntryDetailUiState.Loading
        if (entryId <= 0) {
            uiState = EntryDetailUiState.Empty
            return@LaunchedEffect
        }

        uiState = when (val result = safeApiCall {
            RetrofitHelper.hyruleApi.getEntry(entryId.toString())
        }) {
            is ApiResult.Success -> {
                val entry = result.data
                val hasDetails = !entry.name.isNullOrBlank() ||
                    !entry.category.isNullOrBlank() ||
                    !entry.description.isNullOrBlank() ||
                    !entry.image.isNullOrBlank() ||
                    !entry.commonLocations.isNullOrEmpty()
                if (hasDetails) EntryDetailUiState.Content(entry) else EntryDetailUiState.Empty
            }
            is ApiResult.HttpError -> {
                if (result.statusCode == 404) EntryDetailUiState.Empty else EntryDetailUiState.Error
            }
            ApiResult.NetworkError,
            ApiResult.InvalidResponse -> EntryDetailUiState.Error
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
        ) {
            Text(stringResource(R.string.action_back))
        }

        when (val state = uiState) {
            EntryDetailUiState.Loading -> DetailStatus(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.detail_loading),
                showProgress = true
            )
            EntryDetailUiState.Empty -> DetailStatus(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.detail_not_found)
            )
            EntryDetailUiState.Error -> DetailStatus(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.detail_load_error),
                retry = { retryKey++ }
            )
            is EntryDetailUiState.Content -> EntryDetails(
                entry = state.entry,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EntryDetails(
    entry: CompendiumEntryDto,
    modifier: Modifier = Modifier
) {
    val name = entry.name?.takeIf(String::isNotBlank)
        ?: stringResource(R.string.detail_name_unavailable)
    val imageAvailable = isUsableImageUrl(entry.image)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            EntryImage(
                imageUrl = entry.image,
                contentDescription = if (imageAvailable) {
                    stringResource(R.string.entry_image_description, name)
                } else {
                    null
                },
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
            )
        }
        if (!imageAvailable) {
            Text(
                text = stringResource(R.string.detail_image_unavailable),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        DetailField(
            label = stringResource(R.string.detail_category_label),
            value = entry.category?.takeIf(String::isNotBlank)
                ?: stringResource(R.string.detail_category_unavailable)
        )
        DetailField(
            label = stringResource(R.string.detail_description_label),
            value = entry.description?.takeIf(String::isNotBlank)
                ?: stringResource(R.string.detail_description_unavailable)
        )
        Text(
            text = stringResource(R.string.detail_locations_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        val locations = entry.commonLocations.orEmpty().filter(String::isNotBlank)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (locations.isEmpty()) {
                    Text(stringResource(R.string.detail_locations_empty))
                } else {
                    locations.forEach { location ->
                        Text(location, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun DetailStatus(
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
        if (showProgress) CircularProgressIndicator()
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
