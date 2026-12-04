package com.jysusale.hyrulecompendium.ui.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.jysusale.hyrulecompendium.R

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun EntryImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (isUsableImageUrl(imageUrl)) {
        GlideImage(
            model = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            loading = placeholder(painterResource(R.drawable.ic_entry_placeholder)),
            failure = placeholder(painterResource(R.drawable.ic_entry_placeholder))
        )
    } else {
        Image(
            painter = painterResource(R.drawable.ic_entry_placeholder),
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

fun isUsableImageUrl(imageUrl: String?): Boolean {
    if (imageUrl.isNullOrBlank()) return false
    val uri = Uri.parse(imageUrl)
    return uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
}
