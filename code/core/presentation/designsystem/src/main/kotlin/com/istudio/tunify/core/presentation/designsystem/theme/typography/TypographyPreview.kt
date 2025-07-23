package com.istudio.tunify.core.presentation.designsystem.theme.typography

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.presentation.designsystem.theme.MaterialAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.previews.WindowSizeClassPreviews

@Composable
fun TypographyShowcase() {
    val typography = TunifyTypography

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Display Large",
            style = typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Display Medium",
            style = typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Display Small",
            style = typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            "Headline Large",
            style = typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Headline Medium",
            style = typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Headline Small",
            style = typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            "Title Large",
            style = typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Title Medium",
            style = typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Title Small",
            style = typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            "Body Large",
            style = typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Body Medium",
            style = typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Body Small",
            style = typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            "Label Large",
            style = typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Label Medium",
            style = typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Label Small",
            style = typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@WindowSizeClassPreviews
@Composable
fun TypographyShowcasePreview() {
    MaterialAppTheme {
        TypographyShowcase()
    }
}