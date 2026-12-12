package ru.jcdesign.habitimer.about

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import ru.jcdesign.habitimer.BuildConfig
import ru.jcdesign.habitimer.R
import ru.jcdesign.habitimer.ui.components.ChronoBadgePill
import ru.jcdesign.habitimer.ui.components.ChronoCircleIconButton
import ru.jcdesign.habitimer.ui.components.ChronoMicroLabel
import ru.jcdesign.habitimer.ui.components.ChronoTopBar
import ru.jcdesign.habitimer.ui.preview.FormFactorPreviews
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme

private const val CHECK_BORDER_ALPHA = 0.5f
private const val BRAND_ICON_SIZE_DP = 96
private const val BRAND_ICON_CANVAS_DP = 144
private const val BRAND_ICON_CORNER_DP = 24
private const val TWO_PANE_WIDTH_DP = 720
private const val COMPACT_LANDSCAPE_WIDTH_DP = 600
private const val COMPACT_LANDSCAPE_HEIGHT_DP = 520
private const val MAX_SINGLE_PANE_WIDTH_DP = 600
private const val MAX_TWO_PANE_WIDTH_DP = 960
private const val PIN_AUTHOR_MIN_HEIGHT_DP = 560
private const val LEFT_PANE_WEIGHT = 0.42f
private const val RIGHT_PANE_WEIGHT = 0.58f

@FormFactorPreviews
@Composable
private fun AboutScreenPreview() {
    HabiTimerTheme {
        AboutScreen()
    }
}

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    val colors = HabiTimerTheme.colors
    val context = LocalContext.current
    val email = stringResource(R.string.about_email)
    val openEmail: () -> Unit = {
        val intent = Intent(Intent.ACTION_SENDTO, "mailto:$email".toUri())
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No email client installed; keep the screen responsive.
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val useTwoPane = maxWidth >= TWO_PANE_WIDTH_DP.dp ||
                (maxWidth >= COMPACT_LANDSCAPE_WIDTH_DP.dp && maxHeight < COMPACT_LANDSCAPE_HEIGHT_DP.dp)
            val pinAuthorAtBottom = !useTwoPane && maxHeight >= PIN_AUTHOR_MIN_HEIGHT_DP.dp
            val containerMaxWidth = if (useTwoPane) MAX_TWO_PANE_WIDTH_DP.dp else MAX_SINGLE_PANE_WIDTH_DP.dp

            Column(
                modifier = Modifier
                    .widthIn(max = containerMaxWidth)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AboutTopBar(onBackClick = onBackClick)
                if (useTwoPane) {
                    AboutTwoPaneBody(
                        email = email,
                        onEmailClick = openEmail,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    AboutSinglePaneBody(
                        email = email,
                        pinAuthorAtBottom = pinAuthorAtBottom,
                        onEmailClick = openEmail,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutSinglePaneBody(
    email: String,
    pinAuthorAtBottom: Boolean,
    onEmailClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AboutBrandHeader()
            Spacer(modifier = Modifier.height(22.dp))
            AboutFeatureCard()
            if (!pinAuthorAtBottom) {
                Spacer(modifier = Modifier.height(16.dp))
                AboutAuthorCard(email = email, onEmailClick = onEmailClick)
            }
        }
        if (pinAuthorAtBottom) {
            AboutAuthorCard(email = email, onEmailClick = onEmailClick)
        }
    }
}

@Composable
private fun AboutTwoPaneBody(
    email: String,
    onEmailClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(LEFT_PANE_WEIGHT)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AboutBrandHeader()
            AboutAuthorCard(email = email, onEmailClick = onEmailClick)
        }
        Column(
            modifier = Modifier
                .weight(RIGHT_PANE_WEIGHT)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
        ) {
            AboutFeatureCard()
        }
    }
}

@Composable
private fun AboutTopBar(onBackClick: () -> Unit) {
    val colors = HabiTimerTheme.colors
    ChronoTopBar(
        leadingAction = {
            ChronoCircleIconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.about_back),
                    tint = colors.text,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    ) {
        Text(
            text = stringResource(R.string.about_title),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.text,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AboutBrandHeader() {
    val colors = HabiTimerTheme.colors
    val iconShape = RoundedCornerShape(BRAND_ICON_CORNER_DP.dp)
    Surface(
        modifier = Modifier.size(BRAND_ICON_SIZE_DP.dp),
        shape = iconShape,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_background),
                contentDescription = null,
                modifier = Modifier.requiredSize(BRAND_ICON_CANVAS_DP.dp),
            )
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.requiredSize(BRAND_ICON_CANVAS_DP.dp),
            )
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = colors.text,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ChronoBadgePill(
        text = stringResource(
            R.string.about_version_date,
            BuildConfig.VERSION_NAME,
            BuildConfig.BUILD_DATE,
        ),
    )
}

@Composable
private fun AboutFeatureCard() {
    val colors = HabiTimerTheme.colors
    val features = listOf(
        stringResource(R.string.about_feature_create),
        stringResource(R.string.about_feature_counter),
        stringResource(R.string.about_feature_progress),
        stringResource(R.string.about_feature_edit),
        stringResource(R.string.about_feature_pin),
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ChronoMicroLabel(text = stringResource(R.string.about_features_title))
            features.forEach { text ->
                AboutFeatureRow(text = text)
            }
        }
    }
}

@Composable
private fun AboutFeatureRow(text: String) {
    val colors = HabiTimerTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(colors.accentSoft)
                .border(1.dp, colors.accent.copy(alpha = CHECK_BORDER_ALPHA), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = colors.accentText,
                modifier = Modifier.size(12.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.text,
        )
    }
}

@Composable
private fun AboutAuthorCard(
    email: String,
    onEmailClick: () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.about_author_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Text(
                    text = stringResource(R.string.about_author_name),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.text,
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = colors.border,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.about_email_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                    ),
                    color = colors.accentText,
                    modifier = Modifier.clickable(onClick = onEmailClick),
                )
            }
        }
    }
}
