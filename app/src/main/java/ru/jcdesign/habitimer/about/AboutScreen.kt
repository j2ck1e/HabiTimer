package ru.jcdesign.habitimer.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.jcdesign.habitimer.BuildConfig
import ru.jcdesign.habitimer.R
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import ru.jcdesign.habitimer.ui.theme.Typography

@Preview
@Composable
private fun AboutScreenPreview() {
    HabiTimerTheme {
        AboutScreen()
    }
}

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AboutHeader()
        Spacer(modifier = Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AboutFeatureList()
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                modifier = Modifier.padding(top = 8.dp),
                text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                modifier = Modifier.padding(top = 4.dp),
                text = stringResource(R.string.about_build, BuildConfig.VERSION_CODE),
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Text(
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 4.dp, bottom = 16.dp),
            text = stringResource(R.string.about_created_by),
            style = Typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun AboutHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {

        Text(
            modifier = Modifier.align(Alignment.Center),
            text = stringResource(R.string.about_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}


@Composable
private fun AboutFeatureList() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(color = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.about_features_title),
                style = Typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            AboutFeature(text = stringResource(R.string.about_feature_create))
            AboutFeature(text = stringResource(R.string.about_feature_counter))
            AboutFeature(text = stringResource(R.string.about_feature_progress))
            AboutFeature(text = stringResource(R.string.about_feature_edit))
            AboutFeature(text = stringResource(R.string.about_feature_pin))
        }
    }
}

@Composable
private fun AboutFeature(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onPrimary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = Typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}
