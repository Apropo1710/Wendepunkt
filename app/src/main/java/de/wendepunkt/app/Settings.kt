package de.wendepunkt.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(HeaderBrush).statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Zurück", tint = Ink)
        }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

@Composable
fun SettingsScreen(app: AppState) {
    val ctx = LocalContext.current
    var syncOn by remember { mutableStateOf(Sync.enabled(ctx)) }
    var url by remember { mutableStateOf(Sync.url(ctx)) }
    var ioUser by remember { mutableStateOf(IoBrokerLogin.username) }
    var ioPassword by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }
    var startTemp by remember { mutableStateOf(app.catalog.startTemp.toString()) }
    var limit by remember { mutableStateOf(app.catalog.thickLimit.toString()) }

    Column(Modifier.fillMaxSize().background(Bg)) {
        TopBar("Einstellungen") { app.screen = "home" }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {

            Section("Lebensmittel und Garzeiten") {
                Panel {
                    Text("${app.catalog.foods.size} Lebensmittel in ${app.catalog.cats.size} Kategorien. Namen, Garpunkte, Temperaturen, Zeitkorrekturen und feste Zeiten lassen sich ändern, neue lassen sich anlegen.",
                        fontSize = 13.sp, color = Mute)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallBtn("Bearbeiten", Modifier.weight(1f), primary = true) { app.screen = "editor" }
                        SmallBtn("Werkseinstellungen", Modifier.weight(1f)) { confirmReset = true }
                    }
                }
            }

            Section("Synchronisation über ioBroker") {
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Mit anderen Handys abgleichen", fontSize = 14.sp, color = Ink, modifier = Modifier.weight(1f))
                        Switch(syncOn, { v -> syncOn = v; Store.putBool(ctx, "sync_on", v); app.startSync() }, colors = blueSwitchColors())
                    }
                    Text("Lebensmittel, Zeiten und der laufende Timer werden über den ioBroker-WebSocket-Adapter (ws.0) geteilt, Datenpunkte unter ${Sync.ROOT}.",
                        fontSize = 12.sp, color = Mute)
                    Field("ioBroker-Adresse (z. B. 192.168.178.54:8084)", url) { url = it }
                    Field("ioBroker-Benutzer (leer = ohne Anmeldung)", ioUser) { ioUser = it }
                    Field(if (IoBrokerLogin.username.isBlank()) "ioBroker-Passwort" else "ioBroker-Passwort (leer = unverändert)", ioPassword, password = true) { ioPassword = it }
                    if (loginError.isNotEmpty()) Text(loginError, fontSize = 12.sp, color = Ember)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Sync.status, fontSize = 12.sp, color = if (Sync.connected) Gold else Mute, modifier = Modifier.weight(1f))
                        SmallBtn("Speichern & verbinden", primary = true) {
                            val n = Sync.normalize(url); url = n
                            Store.putString(ctx, "iobroker_url", n)
                            // Leeres Passwort bei unverändertem Benutzer heißt: gespeicherte Anmeldung behalten.
                            val keep = ioPassword.isEmpty() && ioUser.trim() == IoBrokerLogin.username
                            loginError = when {
                                keep -> ""
                                ioUser.isNotBlank() && ioPassword.isEmpty() -> "Bitte auch das ioBroker-Passwort eingeben."
                                ioUser.isBlank() && ioPassword.isNotEmpty() -> "Bitte auch den ioBroker-Benutzer eingeben."
                                !IoBrokerLogin.save(ioUser, ioPassword) -> "Die Zugangsdaten konnten nicht sicher gespeichert werden."
                                else -> { ioPassword = ""; "" }
                            }
                            IoBrokerLogin.retryNow()
                            syncOn = true; Store.putBool(ctx, "sync_on", true); app.startSync()
                        }
                    }
                }
            }

            Section("Messen") {
                Panel {
                    Text(if (app.ppmOverride > 0f) "Kalibriert: %.2f Pixel/mm, Abstand Displayunterkante %.1f mm".format(app.ppmOverride, app.offsetMm)
                        else "Nutzt die Displaydaten des Handys (%.2f Pixel/mm), Abstand Displayunterkante %.1f mm".format(app.ppm(), app.offsetMm), fontSize = 13.sp, color = Mute)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallBtn("Kalibrieren", Modifier.weight(1f), primary = true) { app.screen = "calib" }
                        SmallBtn("Zurücksetzen", Modifier.weight(1f)) {
                            app.ppmOverride = 0f; app.offsetMm = 3f; Store.remove(ctx, "cal_ppm"); Store.remove(ctx, "cal_off")
                        }
                    }
                }
            }

            Section("Garen allgemein") {
                Panel {
                    Field("Starttemperatur des Garguts in °C (Kühlschrank 6, Zimmer 20)", startTemp, number = true) { startTemp = it }
                    Field("Ab dieser Dicke (mm) automatisch mehrmals wenden", limit, number = true) { limit = it }
                    SmallBtn("Übernehmen", primary = true) {
                        val s = startTemp.toIntOrNull()?.coerceIn(0, 25) ?: app.catalog.startTemp
                        val l = limit.toIntOrNull()?.coerceIn(10, 100) ?: app.catalog.thickLimit
                        app.updateCatalog(app.catalog.copy(startTemp = s, thickLimit = l))
                    }
                }
            }

            Section("Updates") { GithubUpdateCard(BuildConfig.VERSION_NAME) }

            Section("Neu in dieser Version") {
                Panel { Text(Changelog.latest(ctx), fontSize = 13.sp, color = Mute) }
            }
            VSpace(30)
        }
    }

    if (confirmReset) {
        WpDialog(
            onDismiss = { confirmReset = false },
            title = "Werkseinstellungen?",
            text = "Alle eigenen Lebensmittel und Änderungen an Zeiten werden durch die mitgelieferte Liste ersetzt, auch auf den synchronisierten Handys.",
            confirm = { TextButton(onClick = { app.updateCatalog(Defaults.catalog()); confirmReset = false }) { Text("Zurücksetzen", color = Ember) } },
            dismiss = { TextButton(onClick = { confirmReset = false }) { Text("Abbrechen", color = Mute) } }
        )
    }
}

object Changelog {
    fun latest(c: android.content.Context): String = runCatching {
        val text = c.assets.open("changelog.md").bufferedReader().use { it.readText() }
        text.split("\n## ").drop(1).take(2).joinToString("\n\n") { "Version " + it.trim() }
    }.getOrDefault("")
}
