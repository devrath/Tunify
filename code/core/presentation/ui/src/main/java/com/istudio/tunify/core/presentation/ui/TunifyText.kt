@file:OptIn(ExperimentalComposeUiApi::class)

package com.istudio.tunify.core.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TunifyText(
// Compulsory
    text: AnnotatedString,
    style: TextStyle,
    // Optional
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    onClick: ((Int) -> Unit)? = null,
    testTag: String = "tunify-text"
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable { onClick.invoke(0) } // You can pass a proper index if needed
    } else {
        Modifier
    }

    Text(
        text = text,
        style = style,
        color = color,
        textAlign = textAlign,
        softWrap = softWrap,
        overflow = overflow,
        minLines = minLines,
        maxLines = maxLines,
        onTextLayout = onTextLayout,
        modifier = modifier
            .then(clickableModifier)
            .semantics { testTagsAsResourceId = true }
            .testTag(testTag)
    )
}