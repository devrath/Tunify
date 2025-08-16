package com.istudio.tunify.core.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews

@Composable
fun TunifyNoConnectivity(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    icon: ImageVector = Icons.Outlined.WifiOff,
    testTag: String? = null,
    primaryActionLabel: String? = null
) {
    val resolvedTitle = title ?: stringResource(R.string.tunify_no_connection_title)
    val resolvedMessage = message ?: stringResource(R.string.tunify_no_connection_message)
    val resolvedPrimary = primaryActionLabel ?: stringResource(R.string.tunify_retry)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(TunifyDimen.current.dimen24)
                .semantics { }, // merge not needed; text provides semantics
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(TunifyDimen.current.dimen72)
            )
            Spacer(Modifier.height(TunifyDimen.current.dimen16))
            Text(
                text = resolvedTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(TunifyDimen.current.dimen8))
            Text(
                text = resolvedMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(TunifyDimen.current.dimen24))
            Row(horizontalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen12)) {
                Button(onClick = onRetry) {
                    Text(resolvedPrimary)
                }
            }
        }
    }
}


@CompletePreviews
@Composable
private fun TunifyNoConnectivityScreenPreview() {
    TunifyAppTheme {
        TunifyNoConnectivity(
            onRetry = {

            }
        )
    }
}