package pt.isel.pdm.app.ui.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing


private const val SKELETON_TITLE_WIDTH_FRACTION = 0.8f
private const val SKELETON_SUBTITLE_WIDTH_FRACTION = 0.5f

object TextLoadingColors {
    @Composable
    fun default() = MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun TextLoading(
    modifier: Modifier = Modifier,
    color: Color = TextLoadingColors.default(),
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    verticalArrangement: Arrangement.Vertical = Arrangement.Center,
) {
    Column(
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = verticalArrangement,
        modifier = modifier
    ) {
        val modifierShimmer = Modifier
            .clip(
                shape = RoundedCornerShape(MaterialTheme.dimensions.smallCornerRadius)
            )
            .shimmer(color)

        Box(
            modifier = modifierShimmer
                .fillMaxWidth(SKELETON_TITLE_WIDTH_FRACTION)
                .height(MaterialTheme.spacing.medium)
        )
        Box(
            modifier = modifierShimmer
                .fillMaxWidth(SKELETON_SUBTITLE_WIDTH_FRACTION)
                .height(MaterialTheme.spacing.medium)
        )
    }
}