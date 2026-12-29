package com.example.cubiclegends.ui.screens.mainmenu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Placeholder about screen. */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Программист, художник, звукорежиссер, тестер:",
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 40.dp)
        )
        Text(
            text = "Иван Максимов",
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 40.dp)
        )
        Button(
            onClick = onBack,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Text("Назад")
        }
    }
}
