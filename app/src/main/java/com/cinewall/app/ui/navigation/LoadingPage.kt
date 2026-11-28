package com.cinewall.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.cinewall.app.ui.components.CineWallLogo
import com.cinewall.app.ui.theme.ThemePalette
import com.cinewall.app.ui.theme.rememberThemeColorScheme

data class PageColor(
    val bgColor: Color,
    val markColor: Color,
    val progressColor: Color,
)


val color1 = PageColor(Color(0xFF111E30), Color(0xFF9aa4b0), Color(0xFFC36f8B))

@Preview(showBackground = true)
@Composable
fun LoadingPage() {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CineWallLogo()
            LinearProgressIndicator(modifier = Modifier.height(4.dp),
            )
        }
    }

}