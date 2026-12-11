package cl.aleyleo.ui.theme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
private val Colores = lightColorScheme(
 primary = Color(0xFF995638), onPrimary = Color.White,
 primaryContainer = Color(0xFFF8DFCD), onPrimaryContainer = Color(0xFF63341F),
 secondary = Color(0xFF4E6B56), onSecondary = Color.White,
 secondaryContainer = Color(0xFFE2ECDD), onSecondaryContainer = Color(0xFF294432),
 tertiary = Color(0xFFAA7B30), tertiaryContainer = Color(0xFFFFEBC4),
 background = Color(0xFFFCF8F3), surface = Color(0xFFFCF8F3),
 surfaceVariant = Color(0xFFF0E6DB), onSurface = Color(0xFF30281F),
 onSurfaceVariant = Color(0xFF75675D), outline = Color(0xFFAD9C8D),
 surfaceContainer = Color(0xFFF3EBE1), surfaceContainerLow = Color(0xFFFFFCF8),
 surfaceContainerHigh = Color(0xFFEDE1D3),
 surfaceContainerHighest = Color(0xFFEDE1D3), surfaceContainerLowest = Color.White
)
private val Tipografia = Typography(
 headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 40.sp),
 headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 34.sp),
 headlineSmall = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 30.sp),
 titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp)
)
@Composable
fun AleYLeoTheme(content: @Composable () -> Unit) {
 MaterialTheme(colorScheme = Colores, typography = Tipografia,
  shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp)), content = content)
}
