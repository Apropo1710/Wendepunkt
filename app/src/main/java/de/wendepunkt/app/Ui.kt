package de.wendepunkt.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF15100E)
val Surface1 = Color(0xFF221916)
val Surface2 = Color(0xFF2E221E)
val Line = Color(0xFF3F302A)
val Ink = Color(0xFFF8EEE9)
val Mute = Color(0xFFB9A69D)
val Ember = Color(0xFFFF5A1F)
val Ember2 = Color(0xFFD62B1E)
val Gold = Color(0xFFFFB547)
val EmberBrush = Brush.linearGradient(listOf(Color(0xFFFF6A2A), Color(0xFFD62B1E), Color(0xFF8E1712)))
val HeaderBrush = Brush.verticalGradient(listOf(Color(0xFF3A1A12), Bg))

/** Farbe je Garpunkt: von roh (rot) bis durch (braun). */
fun donenessColor(core: Int): Color = when {
    core <= 0 -> Gold
    core < 48 -> Color(0xFFE0394B)
    core < 53 -> Color(0xFFE5525A)
    core < 56 -> Color(0xFFE77B6B)
    core < 60 -> Color(0xFFD9967B)
    core < 66 -> Color(0xFFB98263)
    else -> Color(0xFF8D5B3F)
}

@Composable
fun WendepunktTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Ember, onPrimary = Color.White, secondary = Gold, background = Bg, surface = Surface1,
            onSurface = Ink, onBackground = Ink, surfaceVariant = Surface2, onSurfaceVariant = Mute, outline = Line
        ),
        content = content
    )
}

@Composable
internal fun blueSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White, checkedTrackColor = Ember,
    uncheckedThumbColor = Mute, uncheckedTrackColor = Surface2, uncheckedBorderColor = Line
)

@Composable
fun Pill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dot: Color? = null,
    sub: String? = null,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .clip(shape)
            .then(if (selected) Modifier.background(EmberBrush) else Modifier.background(Surface1).border(1.dp, Line, shape))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(6.dp))
        }
        Column {
            Text(text, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (!enabled) Mute.copy(alpha = 0.4f) else if (selected) Color.White else Ink, maxLines = 1)
            if (sub != null) Text(sub, fontSize = 11.sp, color = if (selected) Color.White.copy(alpha = 0.85f) else Mute, maxLines = 1)
        }
    }
}

@Composable
fun SmallBtn(text: String, modifier: Modifier = Modifier, primary: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .clip(shape)
            .then(if (primary) Modifier.background(EmberBrush) else Modifier.background(Surface2))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (enabled) (if (primary) Color.White else Ink) else Mute.copy(alpha = 0.5f), maxLines = 1)
    }
}

@Composable
fun RoundBtn(text: String, onClick: () -> Unit) {
    Box(
        Modifier.size(36.dp).clip(CircleShape).background(Surface2).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 20.sp, color = Ink, fontWeight = FontWeight.Medium) }
}

@Composable
fun Section(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().padding(top = 18.dp)) {
        Text(title, fontSize = 12.sp, color = Mute, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
        content()
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Surface1).border(1.dp, Line, RoundedCornerShape(18.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) { content() }
}

@Composable
fun Field(label: String, value: String, modifier: Modifier = Modifier, number: Boolean = false, password: Boolean = false, multiline: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label, fontSize = 12.sp) }, singleLine = !multiline, maxLines = if (multiline) 6 else 1,
        modifier = modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Decimal else if (password) KeyboardType.Password else KeyboardType.Text),
        visualTransformation = if (password) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ember, unfocusedBorderColor = Line, focusedLabelColor = Ember, cursorColor = Ember),
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = Ink)
    )
}

@Composable
fun WpDialog(onDismiss: () -> Unit, title: String, text: String, confirm: @Composable () -> Unit, dismiss: (@Composable () -> Unit)? = null) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Ink) },
        text = { Text(text, color = Mute) },
        confirmButton = confirm,
        dismissButton = dismiss,
        containerColor = Surface1
    )
}

@Composable
fun VSpace(h: Int) = Spacer(Modifier.height(h.dp))
