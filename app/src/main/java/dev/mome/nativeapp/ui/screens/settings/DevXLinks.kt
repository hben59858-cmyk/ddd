package dev.mome.nativeapp.ui.screens.settings

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler

@Composable
internal fun DevXLinks() {
        val uri = LocalUriHandler.current
        Text("દેવ એક્સ સિનેમા — From Dev Studio")
        Text("માત્ર અધિકૃત અને ઓપન-લાઇસન્સ કન્ટેન્ટ માટે.")
        TextButton(onClick = { uri.openUri("https://makawanadivyanshun-arch.github.io/FromDevstudiowebsite/") }) { Text("Website") }
        TextButton(onClick = { uri.openUri("https://youtube.com/@fromdevstudio?si=NkSv5BJ7vMk9rzYK") }) { Text("YouTube") }
        TextButton(onClick = { uri.openUri("https://www.instagram.com/fromdevstudio?gwpx=MWU0Z3pweHZobHlzNA==") }) { Text("Instagram") }
        TextButton(onClick = { uri.openUri("https://www.facebook.com/share/19on3ZC8Xh/") }) { Text("Facebook") }
        TextButton(onClick = { uri.openUri("https://t.me/FromDevstudio") }) { Text("Telegram") }
        TextButton(onClick = { uri.openUri("https://github.com/makawanadivyanshun-arch") }) { Text("GitHub") }
        dev.mome.nativeapp.devx.DevXSettings()
}
