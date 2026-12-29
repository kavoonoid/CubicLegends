package com.example.cubiclegends.ui.screens.dungeon

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.example.cubiclegends.R
import com.example.cubiclegends.domain.model.PathChoice
import com.example.cubiclegends.ui.components.GameInfoBar

@Composable
fun DungeonMapScreen(
    viewModel: DungeonViewModel,
    onPathChosen: () -> Unit,
    onBoss: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onBackToMenu: () -> Unit = {}
) {
    val progress by viewModel.progress.collectAsState()
    val run = progress ?: return

    // Protects against choosing twice with a fast double tap
    var chosen by remember { mutableStateOf(false) }

    fun choose(path: PathChoice) {
        if (chosen) return
        chosen = true
        viewModel.choosePath(path)
        onPathChosen()
    }

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.dungeon_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(Modifier.fillMaxSize()) {
            GameInfoBar(hero = run.hero, depth = run.depth, onOpenSettings = onOpenSettings)

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .displayCutoutPadding()
                    .padding(16.dp)
            ) {
                if (run.isBossFloor) {
                    Text(
                        "К боссу",
                        style = outlined(MaterialTheme.typography.headlineLarge),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (!chosen) {
                                    chosen = true
                                    onBoss()
                                }
                            }
                            .padding(24.dp)
                    )
                } else {
                    PathButton(
                        text = "Налево",
                        mirrored = true,
                        onClick = { choose(PathChoice.LEFT) },
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                    PathButton(
                        text = "Направо",
                        mirrored = false,
                        onClick = { choose(PathChoice.RIGHT) },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                Button(onClick = onBackToMenu, modifier = Modifier.align(Alignment.BottomCenter)) {
                    Text("В главное меню")
                }
            }
        }
    }
}

/** Path label with an arrow below it; the whole block is clickable. */
@Composable
private fun PathButton(
    text: String,
    mirrored: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text, style = outlined(MaterialTheme.typography.headlineLarge))
        Image(
            painter = painterResource(R.drawable.arrow),
            contentDescription = null,
            modifier = Modifier
                .size(110.dp)
                // the source arrow points right
                .scale(scaleX = if (mirrored) -1f else 1f, scaleY = 1f)
        )
    }
}

/** Keeps the theme font and adds white text with a dark shadow. */
private fun outlined(base: TextStyle): TextStyle =
    base.copy(color = Color.White, shadow = Shadow(Color.Black, Offset(3f, 3f), 6f))
