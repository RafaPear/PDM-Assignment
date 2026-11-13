package pt.isel.pdm.app.utils

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.theme.spacing

@Composable
fun AsyncAvatarLoad(
    modifier: Modifier = Modifier,
    data: Any?,
    @StringRes description: Int,
    onError: @Composable () -> Unit = {
        Icon(
            Icons.Default.AccountCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.inversePrimary,
            modifier = Modifier.fillMaxSize(),
        )
    },
) {
    val isPreview = LocalInspectionMode.current
    val imageModel = if (isPreview) {
        R.drawable.ic_launcher_foreground
    } else {
        ImageRequest.Builder(LocalContext.current)
            .data(data)
            .crossfade(true)
            .build()
    }

    SubcomposeAsyncImage(
        model = imageModel,
        contentDescription = stringResource(description),
        contentScale = ContentScale.Fit,
        modifier = modifier,
        loading = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(MaterialTheme.spacing.small),
                    strokeWidth = 2.dp,
                )
            }
        },
        error = { onError() },
    )
}
