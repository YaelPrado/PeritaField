package com.personal.peritafield.features.cases.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.peritafield.core.permissions.AppPermission
import com.personal.peritafield.features.cases.presentation.viewmodels.CreateCaseViewModel
import com.personal.peritafield.ui.components.PFCard
import com.personal.peritafield.ui.components.PFNotice
import com.personal.peritafield.ui.components.PFOutlinedButton
import com.personal.peritafield.ui.components.PFPrimaryButton
import com.personal.peritafield.ui.components.PFTextField
import com.personal.peritafield.ui.components.PFTone
import com.personal.peritafield.ui.components.PFTopBar
import com.personal.peritafield.ui.theme.PFMono
import java.util.Locale

@Composable
fun CreateCaseScreen(
    onBack: () -> Unit,
    onCreated: (caseId: String) -> Unit,
    viewModel: CreateCaseViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Al crearse, la navegación abre el detalle y aquí se consume el evento.
    LaunchedEffect(state.createdCaseId) {
        state.createdCaseId?.let {
            onCreated(it)
            viewModel.consumeCreated()
        }
    }

    // El permiso se pide solo cuando el usuario toca "Usar mi ubicación".
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (AppPermission.Location.isGranted(context)) viewModel.captureLocation()
    }
    val requestLocation = {
        if (AppPermission.Location.isGranted(context)) viewModel.captureLocation()
        else permissionLauncher.launch(AppPermission.Location.requested.toTypedArray())
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PFTopBar(title = "Nuevo expediente", onBack = onBack) },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PFOutlinedButton("Cancelar", onClick = onBack, enabled = !state.isSaving, modifier = Modifier.weight(1f))
                PFPrimaryButton("Guardar", onClick = viewModel::save, loading = state.isSaving, modifier = Modifier.weight(1f))
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PFTextField(
                label = "Folio (opcional)",
                value = state.folio,
                onValueChange = viewModel::onFolioChange,
                placeholder = "Se genera automáticamente",
                error = state.fieldErrors["folio"],
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            )
            PFTextField(
                label = "Título del expediente *",
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                placeholder = "Ej. Inspección a domicilio",
                error = state.fieldErrors["title"],
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
            PFTextField(
                label = "Descripción",
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                placeholder = "Resumen breve del hecho o servicio",
                error = state.fieldErrors["description"],
                singleLine = false,
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            // ---- Ubicación del lugar ----
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ubicación del lugar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                val location = state.location
                if (location != null) {
                    PFCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude),
                                    fontFamily = PFMono,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                location.accuracy?.let {
                                    Text(
                                        "Precisión ±${it.toInt()} m",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            TextButton(onClick = viewModel::clearLocation) { Text("Quitar") }
                        }
                    }
                } else {
                    PFOutlinedButton(
                        text = if (state.isLocating) "Obteniendo ubicación…" else "Usar mi ubicación",
                        onClick = requestLocation,
                        enabled = !state.isLocating,
                        icon = Icons.Filled.MyLocation,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            state.error?.let { PFNotice(text = it, tone = PFTone.Danger) }
        }
    }
}