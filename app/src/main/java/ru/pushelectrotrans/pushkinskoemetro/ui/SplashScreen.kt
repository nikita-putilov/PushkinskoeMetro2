package ru.pushelectrotrans.pushkinskoemetro.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.pushelectrotrans.pushkinskoemetro.BuildConfig
import ru.pushelectrotrans.pushkinskoemetro.R

@Composable
fun SplashScreen(
    darkTheme: Boolean,
    onSkip: () -> Unit
) {
    val background = if (darkTheme) NightBackground else Navy
    val progress = remember { Animatable(0f) }

    var status by remember {
        mutableStateOf(stringResource(R.string.splash_starting))
    }

    val starting = stringResource(R.string.splash_starting)
    val maps = stringResource(R.string.splash_maps)
    val stations = stringResource(R.string.splash_stations)
    val ready = stringResource(R.string.splash_ready)

    LaunchedEffect(Unit) {
        progress.animateTo(0.35f, tween(450, easing = FastOutSlowInEasing))
        status = maps
        progress.animateTo(0.65f, tween(450, easing = FastOutSlowInEasing))
        status = stations
        progress.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        status = ready
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.app_icon),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(108.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                stringResource(R.string.app_name),
                color = androidx.compose.ui.graphics.Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                stringResource(R.string.organization),
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.75f)
            )

            Spacer(Modifier.height(20.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress.value)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(MetroRed)
                )
            }

            Text(
                status,
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                stringResource(R.string.version_format, BuildConfig.VERSION_NAME),
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelSmall
            )

            TextButton(onClick = onSkip) {
                Text(
                    stringResource(R.string.splash_skip),
                    color = androidx.compose.ui.graphics.Color.White
                )
            }
        }
    }
}
