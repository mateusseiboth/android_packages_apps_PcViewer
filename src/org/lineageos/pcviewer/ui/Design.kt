package org.lineageos.pcviewer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The look shared by the PC apps (Files, Network manager, Task Manager, Diagnostics), adapted to a viewer:
// the content sits on a dark canvas and the controls float over it on rounded tonal surfaces.

val CARD_SHAPE = RoundedCornerShape(24.dp)
val TILE_SHAPE = RoundedCornerShape(16.dp)
val ROW_SHAPE = RoundedCornerShape(16.dp)
val PILL_SHAPE = RoundedCornerShape(percent = 50)

/** Room the floating top bar takes, for content that must not slide under it. */
val TOP_INSET = 80.dp

/** Room the floating bottom bar takes. */
val BOTTOM_INSET = 88.dp

/** Digits of equal width, so numbers that change in place do not jitter. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/** The tonal role an icon or a state is drawn with. */
enum class Accent { PRIMARY, SECONDARY, TERTIARY, ERROR, NEUTRAL }

/** A tonal container and the color drawn on it. */
data class AccentColors(val container: Color, val onContainer: Color)

private val ACCENT_COLORS: Map<Accent, (ColorScheme) -> AccentColors> = mapOf(
    Accent.PRIMARY to { AccentColors(it.primaryContainer, it.onPrimaryContainer) },
    Accent.SECONDARY to { AccentColors(it.secondaryContainer, it.onSecondaryContainer) },
    Accent.TERTIARY to { AccentColors(it.tertiaryContainer, it.onTertiaryContainer) },
    Accent.ERROR to { AccentColors(it.errorContainer, it.onErrorContainer) },
    Accent.NEUTRAL to { AccentColors(it.surfaceContainerHighest, it.onSurfaceVariant) },
)

@Composable
fun Accent.colors(): AccentColors = ACCENT_COLORS.getValue(this)(MaterialTheme.colorScheme)

/** The dark backdrop of the content: near black, tinted with the wallpaper's accent. */
@Composable
fun canvasColor(): Color = lerp(Color(0xFF0E0F11), MaterialTheme.colorScheme.primary, 0.07f)

/** Text and icons drawn straight on the canvas. */
val ON_CANVAS = Color(0xFFE8E8EC)

/** The floating bars and buttons: the tonal surface, slightly see-through. */
@Composable
fun chromeColor(): Color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f)

/** Lets the bars tell the screen the pointer rests on them, so they do not fade under it. */
val LocalChromeHover = staticCompositionLocalOf { MutableInteractionSource() }

/** An icon on a tonal rounded square. */
@Composable
fun IconTile(icon: ImageVector, accent: Accent = Accent.PRIMARY, size: Dp = 48.dp, shape: Shape = TILE_SHAPE) {
    val colors = accent.colors()
    Box(Modifier.size(size).clip(shape).background(colors.container), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = colors.onContainer, modifier = Modifier.size(size * 0.5f))
    }
}

/** A floating rounded bar over the content, holding a row of controls. */
@Composable
fun ChromePill(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Surface(
        modifier.hoverable(LocalChromeHover.current),
        shape = PILL_SHAPE,
        color = chromeColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 8.dp,
    ) {
        Row(
            Modifier.defaultMinSize(minHeight = 56.dp).padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** A thin line between groups of controls in a [ChromePill]. */
@Composable
fun PillDivider() {
    Box(Modifier.padding(horizontal = 6.dp).size(width = 1.dp, height = 24.dp).background(MaterialTheme.colorScheme.outlineVariant))
}

/** A round floating button, for stepping through the folder. */
@Composable
fun ChromeCircle(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier.hoverable(LocalChromeHover.current).size(52.dp),
        shape = CircleShape,
        color = chromeColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 8.dp,
        content = content,
    )
}

/** A big rounded card centered on the canvas, for the states that replace the content. */
@Composable
fun StateCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Surface(
            Modifier.padding(24.dp).widthIn(max = 480.dp),
            shape = CARD_SHAPE,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 4.dp,
            content = content,
        )
    }
}

/** Nothing to show: a big icon on a tinted circle, a title, a line of help and an optional action. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    accent: Accent = Accent.PRIMARY,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = accent.colors()
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(colors.container), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = colors.onContainer, modifier = Modifier.size(43.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        body?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        action?.let {
            Spacer(Modifier.height(24.dp))
            it()
        }
    }
}

/** A small tonal pill with a short text. */
@Composable
fun TonalLabel(text: String, accent: Accent, modifier: Modifier = Modifier) {
    val colors = accent.colors()
    Text(
        text,
        modifier.clip(PILL_SHAPE).background(colors.container).padding(horizontal = 10.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelMedium.tabular(),
        color = colors.onContainer,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
