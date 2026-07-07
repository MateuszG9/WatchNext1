package com.example.playnext.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme( // przypisywanie palety kolorow z Color.kt do systemowych ról
    primary = StatusPlaying, // pomaranczowy jako glowny kolor akcentu
    background = PureBlack, // czarne tlo jako domyslne
    surface = DarkCardBg,  // ciemnoszary kolor kafelkow
    onBackground = androidx.compose.ui.graphics.Color.White, // bialy domyslny kolor dla tekstow i ikon bezposrednio na czarnym tle
    onSurface = androidx.compose.ui.graphics.Color.White // bialy domyslny kolor dla tekstow i ikon wewnatrz kafelkow i TopBar
)

@Composable
fun PlayNextTheme(content: @Composable () -> Unit) { // globalna funkcja motywu
    MaterialTheme(
        colorScheme = DarkColorScheme, // wstrzykniecie glownych kolorow podanych wyzej
        typography = Typography, // powiazanie konfigu czcionek i stylow z pliku Type.kt
        content = content // przekazanie i narysowanie ekranow wewnatrz motywu
    )
}