package com.example.ui.util

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R

object ImageUtil {
    fun getDrawableResId(context: Context, resName: String): Int {
        if (resName.isEmpty()) return R.drawable.avatar_user_default_1787818140452
        val id = context.resources.getIdentifier(resName, "drawable", context.packageName)
        return if (id != 0) id else R.drawable.avatar_user_default_1787818140452
    }

    fun isUriOrUrl(source: String): Boolean {
        return source.startsWith("content://") ||
                source.startsWith("file://") ||
                source.startsWith("http://") ||
                source.startsWith("https://")
    }
}

@Composable
fun AppImage(
    model: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    defaultFallbackRes: Int = R.drawable.avatar_user_default_1787818140452
) {
    val context = LocalContext.current
    if (ImageUtil.isUriOrUrl(model)) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(model)
                .crossfade(true)
                .error(defaultFallbackRes)
                .placeholder(defaultFallbackRes)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        val resId = ImageUtil.getDrawableResId(context, model)
        Image(
            painter = painterResource(id = if (resId != 0) resId else defaultFallbackRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

