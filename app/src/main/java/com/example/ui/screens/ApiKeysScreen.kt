package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.EngineRoute
import com.example.data.model.ModelCatalog
import com.example.data.model.ProviderId
import com.example.data.preferences.StudioSettings
import com.example.data.security.ApiKeyCrypto
import com.example.ui.components.ProviderAvatarBadge
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOnPrimary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusOfflineBg
import com.example.ui.theme.StatusOfflineViolet
import com.example.ui.theme.StatusOnlineBg
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ApiKeysScreen(
    settings: StudioSettings,
    isNetworkConnected: Boolean,
    focusedProvider: ProviderId?,
    onToggleOffline: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSaveApiKey: (ProviderId, String) -> Unit,
    onSaveCustomUrl: (ProviderId, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = settings.language == AppLanguage.HINDI
    val connectedCount = remember(settings) {
        ModelCatalog.configurableProviders.count { settings.hasKeyFor(it) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isHi) "API Key और मोड" else "API Keys & Mode",
                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = SpaceGroteskFamily),
                    color = TextPrimary
                )
                Text(
                    text = if (isHi) {
                        "$connectedCount प्रोवाइडर की सक्रिय • ऑनलाइन + ऑफलाइन दोनों तैयार"
                    } else {
                        "$connectedCount provider keys connected • Online & Offline engines ready"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Mode & Language Control Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (settings.isOfflineModeForced) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                                contentDescription = "Mode",
                                tint = if (settings.isOfflineModeForced) StatusOfflineViolet else StatusOnlineGreen
                            )
                            Column {
                                Text(
                                    text = if (isHi) "ऑफलाइन मोड" else "Force Offline Mode",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isNetworkConnected) {
                                        if (isHi) "इंटरनेट चालू है — लोकल इंजन चुनने हेतु ऑन करें"
                                        else "Internet connected — toggle ON to render locally"
                                    } else {
                                        if (isHi) "इंटरनेट बंद है — ऑफलाइन इंजन सक्रिय"
                                        else "No internet detected — using local engine"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = settings.isOfflineModeForced,
                            onCheckedChange = onToggleOffline,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = StatusOfflineViolet,
                                checkedThumbColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("settings_offline_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = "Language", tint = AmberGold)
                            Text(
                                text = if (isHi) "भाषा" else "Language",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = settings.language == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = { Text(lang.displayName, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberGold.copy(alpha = 0.22f),
                                        selectedLabelColor = AmberGold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Built-in Engines Card (No API Key Needed!)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StatusOnlineBg.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, StatusOnlineGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Built-in active",
                            tint = StatusOnlineGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isHi) "बिल्ट-इन इंजन सक्रिय (कोई API Key नहीं चाहिए)"
                            else "Built-in Engines Active (No Key Needed)",
                            style = MaterialTheme.typography.titleSmall,
                            color = StatusOnlineGreen
                        )
                    }
                    Text(
                        text = if (isHi) {
                            "• Google Nano Banana 2.1 / Pro / Lite — Firebase AI Logic से सीधे चलता है\n• Kala Offline Painter, Editorial और Motion — बिना इंटरनेट के 100% लोकल चलता है"
                        } else {
                            "• Google Nano Banana 2.1 / Pro / Lite — built-in via Firebase AI Logic\n• Kala Offline Painter, Editorial & Motion — 100% local, zero internet required"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }

        // Security Info Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StatusOfflineBg.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, StatusOfflineViolet.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Rounded.Security,
                        contentDescription = "Security",
                        tint = StatusOfflineViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isHi) "एन्क्रिप्टेड लोकल स्टोरेज (Android Keystore)"
                            else "Encrypted Device Storage (AES-256-GCM)",
                            style = MaterialTheme.typography.titleSmall,
                            color = StatusOfflineViolet
                        )
                        Text(
                            text = if (isHi) {
                                "आपकी API keys आपके फ़ोन पर एन्क्रिप्ट होकर सुरक्षित रहती हैं और केवल चुने गए HTTPS प्रोवाइडर को भेजी जाती हैं।"
                            } else {
                                "Keys are encrypted on-device with Android Keystore and sent only over HTTPS to your chosen provider. Never share APKs containing embedded secrets."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Provider Key Cards
        items(ModelCatalog.configurableProviders, key = { it.name }) { provider ->
            val unlockedModels = remember(provider) {
                ModelCatalog.allModels.count {
                    it.providerId == provider ||
                        (provider == ProviderId.FAL_AI && it.route == EngineRoute.FAL_GATEWAY)
                }
            }
            ProviderKeyCard(
                provider = provider,
                savedKey = settings.getKeyFor(provider),
                savedUrl = settings.getCustomUrl(provider),
                unlockedCount = unlockedModels,
                initiallyExpanded = focusedProvider == provider || provider == ProviderId.FAL_AI || provider == ProviderId.OPENAI,
                isHi = isHi,
                onSaveKey = { onSaveApiKey(provider, it) },
                onSaveUrl = { onSaveCustomUrl(provider, it) }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ProviderKeyCard(
    provider: ProviderId,
    savedKey: String,
    savedUrl: String,
    unlockedCount: Int,
    initiallyExpanded: Boolean,
    isHi: Boolean,
    onSaveKey: (String) -> Unit,
    onSaveUrl: (String) -> Unit
) {
    var expanded by remember(initiallyExpanded) { mutableStateOf(initiallyExpanded) }
    var draftKey by remember(savedKey) { mutableStateOf(savedKey) }
    var draftUrl by remember(savedUrl) { mutableStateOf(savedUrl) }
    var showKey by remember { mutableStateOf(false) }
    val hasKey = savedKey.isNotBlank()

    Surface(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (hasKey) StatusOnlineGreen.copy(alpha = 0.45f) else StudioBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("provider_card_${provider.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProviderAvatarBadge(providerId = provider, size = 40.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = provider.companyName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasKey) {
                            ApiKeyCrypto.maskKey(savedKey)
                        } else if (isHi) {
                            "$unlockedCount मॉडल अनलॉक होंगे"
                        } else {
                            "Unlocks $unlockedCount model${if (unlockedCount == 1) "" else "s"}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasKey) StatusOnlineGreen else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadgePill(
                    label = if (hasKey) "ACTIVE" else if (provider == ProviderId.FAL_AI) "MULTI-MODEL" else "NOT SET",
                    tint = when {
                        hasKey -> StatusOnlineGreen
                        provider == ProviderId.FAL_AI -> StudioCyan
                        else -> StatusWarningAmber
                    }
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = draftKey,
                        onValueChange = { draftKey = it },
                        label = { Text(if (isHi) "API Key" else "API Key") },
                        placeholder = { Text(provider.keyHint, color = TextMuted) },
                        singleLine = true,
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = "Encrypted key", tint = AmberGold, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showKey) "Hide key" else "Show key",
                                    tint = TextSecondary
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AmberGold,
                            unfocusedBorderColor = StudioBorder,
                            focusedContainerColor = StudioSurface,
                            unfocusedContainerColor = StudioSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (provider.supportsCustomUrl) {
                        OutlinedTextField(
                            value = draftUrl,
                            onValueChange = { draftUrl = it },
                            label = { Text("HTTPS Base URL") },
                            placeholder = { Text("https://your-server.example.com", color = TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StudioCyan,
                                unfocusedBorderColor = StudioBorder,
                                focusedContainerColor = StudioSurface,
                                unfocusedContainerColor = StudioSurface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                onSaveKey(draftKey)
                                if (provider.supportsCustomUrl) onSaveUrl(draftUrl)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = AmberOnPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(if (isHi) "सेव करें" else "Save Encrypted", fontWeight = FontWeight.SemiBold)
                        }
                        if (hasKey) {
                            IconButton(
                                onClick = {
                                    draftKey = ""
                                    onSaveKey("")
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete key",
                                    tint = StatusErrorRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
