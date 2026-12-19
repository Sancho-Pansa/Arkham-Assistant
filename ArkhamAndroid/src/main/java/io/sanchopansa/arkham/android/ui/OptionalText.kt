package io.sanchopansa.arkham.android.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun OptionalText(text: String?) {
    if (!text.isNullOrBlank()) {
        Text(text)
    }
}