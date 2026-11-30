package pt.isel.pdm.app.ui.utils

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing

private val PREVIEW_AVATAR_SIZE = 52.dp
private val INDICATOR_STROKE_WIDTH = 2.dp

object AsyncAvatarLoadColors {
    @Composable
    fun errorIcon() = MaterialTheme.colorScheme.onPrimaryContainer

    @Composable
    fun loadingIndicator() = MaterialTheme.colorScheme.primary

    @Composable
    fun previewBackground() = MaterialTheme.colorScheme.primaryContainer
}

@Composable
fun AsyncAvatarLoad(
    data: Any?,
    @StringRes description: Int,
    modifier: Modifier = Modifier,
    onError: @Composable () -> Unit = {
        Icon(
            Icons.Default.AccountCircle,
            contentDescription = null,
            tint = AsyncAvatarLoadColors.errorIcon(),
            modifier = Modifier.fillMaxSize(),
        )
    },
) {
    if (data == null) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center,
        ) {
            onError()
        }
        return
    }

    if (LocalInspectionMode.current) {
        Image(
            painter = painterResource(R.drawable.preview_avatar),
            contentDescription = stringResource(description),
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(data)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(description),
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(MaterialTheme.spacing.small),
                        strokeWidth = INDICATOR_STROKE_WIDTH,
                        color = AsyncAvatarLoadColors.loadingIndicator(),
                    )
                }
            },
            error = { onError() },
        )
    }
}

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Composable
private fun AsyncAvatarLoadImagePreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AsyncAvatarLoad(
            modifier = Modifier
                .size(PREVIEW_AVATAR_SIZE)
                .clip(CircleShape)
                .background(AsyncAvatarLoadColors.previewBackground()),
            data = "preview_avatar_url",
            description = R.string.author_avatar_description,
        )
    }
}

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Composable
private fun AsyncAvatarLoadIconPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AsyncAvatarLoad(
            modifier = Modifier
                .size(PREVIEW_AVATAR_SIZE)
                .clip(CircleShape)
                .background(AsyncAvatarLoadColors.previewBackground()),
            data = null,
            description = R.string.author_avatar_description,
        )
    }
}
