package dev.tade.gtvloader

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.tade.gtvloader.ui.theme.GoogleTvLoaderTheme

@Composable
fun LoaderDemoScreen() {
    var sizeIndex by remember { mutableIntStateOf(1) }
    val sizes = listOf(72.dp, 128.dp, 188.dp)
    val labels = listOf("Small", "TV", "Large")
    val background by animateColorAsState(
        targetValue = GoogleTvLoaderDefaults.background,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "tv-background",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Google TV",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Loading",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                GoogleTvLoadingIndicator(
                    size = sizes[sizeIndex],
                    contentDescription = stringResource(R.string.loader_content_description),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                labels.forEachIndexed { index, label ->
                    FilterChip(
                        selected = sizeIndex == index,
                        onClick = { sizeIndex = index },
                        label = { Text(label) },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GoogleTvLoadingIndicator(size = 36.dp, contentDescription = "Small loader")
                Column {
                    Text(
                        text = "Material 3 Expressive",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Split, orbit, merge, settle",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF6F778C, widthDp = 360, heightDp = 740)
@Composable
private fun LoaderDemoPreview() {
    GoogleTvLoaderTheme {
        LoaderDemoScreen()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF6F778C)
@Composable
private fun LoaderPreview() {
    GoogleTvLoaderTheme {
        Box(
            modifier = Modifier
                .size(180.dp)
                .background(GoogleTvLoaderDefaults.background),
            contentAlignment = Alignment.Center,
        ) {
            GoogleTvLoadingIndicator(size = 128.dp)
        }
    }
}
