package echo.music.iad1tya.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun WelcomeDialog(onDismissRequest: () -> Unit) {
  LaunchedEffect(Unit) { onDismissRequest() }
}
