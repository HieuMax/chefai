package com.chefai.cooking.presentation.scanner

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.FormColumn
import com.chefai.cooking.base.presentation.component.IngredientChips
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.credits.CreditsBar
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import java.io.File

/** Ingredient Scanner (F10). The system camera and photo picker need no permissions. */
@Composable
fun IngredientScannerScreen(
    viewModel: IngredientScannerViewModel,
    onBack: () -> Unit,
    onUseIngredients: (List<String>) -> Unit,
    onUpgrade: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ScreenScaffold(title = stringResource(R.string.scanner_title), onBack = onBack) {
        FormColumn {
            Text(
                text = stringResource(R.string.scanner_description),
                style = MaterialTheme.typography.bodyMedium,
                color = ChefAiTheme.extendedColors.textSecondary,
            )
            CreditsBar(
                quotaExhausted = uiState.error == AppErrorKind.QUOTA_EXHAUSTED,
                onOfferDismissed = { viewModel.onEvent(IngredientScannerEvent.ErrorShown) },
                onUpgrade = onUpgrade,
            )
            PhotoPreview(uiState.imageUri)
            PhotoButtons(
                enabled = !uiState.isRecognizing,
                onPhoto = { viewModel.onEvent(IngredientScannerEvent.PhotoSelected(it.toString())) },
            )
            uiState.error?.takeIf { it != AppErrorKind.QUOTA_EXHAUSTED }?.let {
                ErrorText(stringResource(it.messageRes()))
            }
            val ingredients = uiState.ingredients
            if (ingredients == null) {
                PrimaryButton(
                    text = stringResource(R.string.scanner_identify),
                    onClick = { viewModel.onEvent(IngredientScannerEvent.Recognize) },
                    enabled = uiState.imageUri != null,
                    isLoading = uiState.isRecognizing,
                    loadingDescription = stringResource(R.string.scanner_identifying),
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Results(ingredients, uiState, viewModel::onEvent)
                PrimaryButton(
                    text = stringResource(R.string.scanner_use),
                    onClick = { onUseIngredients(ingredients) },
                    enabled = ingredients.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PhotoPreview(imageUri: String?) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(Dimensions.recipeImageAspectRatio)
            .clip(ChefAiShapes.illustration)
            .background(ChefAiTheme.extendedColors.accentContainer),
    ) {
        if (imageUri == null) {
            Icon(
                painter = painterResource(R.drawable.ic_ingredient_scanner),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimensions.illustrationIcon),
            )
        } else {
            AsyncImage(
                model = imageUri,
                contentDescription = stringResource(R.string.scanner_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun PhotoButtons(enabled: Boolean, onPhoto: (Uri) -> Unit) {
    val context = LocalContext.current
    // Saveable: the app may be killed while the camera is in front.
    var captureUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var cameraMissing by rememberSaveable { mutableStateOf(false) }
    val camera = rememberLauncherForActivityResult(TakePicture()) { saved -> if (saved) captureUri?.let(onPhoto) }
    val gallery = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> uri?.let(onPhoto) }

    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3)) {
        SecondaryButton(
            text = stringResource(R.string.scanner_camera),
            onClick = {
                val uri = context.newScanUri()
                captureUri = uri
                try {
                    camera.launch(uri)
                } catch (_: ActivityNotFoundException) {
                    cameraMissing = true
                }
            },
            enabled = enabled,
            modifier = Modifier.weight(1f),
        )
        SecondaryButton(
            text = stringResource(R.string.scanner_gallery),
            onClick = { gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            enabled = enabled,
            modifier = Modifier.weight(1f),
        )
    }
    if (cameraMissing) ErrorText(stringResource(R.string.scanner_no_camera))
}

/** Photos are temporary: each new one replaces those taken before. */
private fun Context.newScanUri(): Uri {
    val directory = File(cacheDir, "scans").apply {
        deleteRecursively()
        mkdirs()
    }
    // A new name each time, so image caches never show the previous photo.
    val file = File(directory, "scan_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(this, "$packageName.files", file)
}

@Composable
private fun Results(ingredients: List<String>, uiState: IngredientScannerState, onEvent: (IBaseEvent) -> Unit) {
    Text(
        text = stringResource(if (ingredients.isEmpty()) R.string.scanner_empty else R.string.scanner_results),
        style = MaterialTheme.typography.titleMedium,
    )
    IngredientChips(names = ingredients, onRemove = { onEvent(IngredientScannerEvent.RemoveIngredient(it)) })
    if (uiState.uncertain.isNotEmpty()) {
        Text(
            text = stringResource(R.string.scanner_uncertain, uiState.uncertain.joinToString()),
            style = MaterialTheme.typography.bodyMedium,
            color = ChefAiTheme.extendedColors.textSecondary,
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing2),
        modifier = Modifier.padding(vertical = Spacing.spacing1),
    ) {
        OutlinedTextField(
            value = uiState.manualInput,
            onValueChange = { onEvent(IngredientScannerEvent.ManualInputChanged(it)) },
            placeholder = { Text(stringResource(R.string.scanner_add_missing)) },
            singleLine = true,
            shape = ChefAiShapes.input,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onEvent(IngredientScannerEvent.AddManualInput) }),
            modifier = Modifier.weight(1f),
        )
        ChefAiTextButton(
            text = stringResource(R.string.action_add),
            onClick = { onEvent(IngredientScannerEvent.AddManualInput) },
            enabled = uiState.manualInput.isNotBlank(),
        )
    }
}
