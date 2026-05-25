package com.autistasgourmet.pethub.ui.features.streetAnimals.report

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.autistasgourmet.pethub.ui.components.AppHighlightedText
import com.autistasgourmet.pethub.ui.components.AppPhotoSelector
import com.autistasgourmet.pethub.ui.components.AppSectionText
import com.autistasgourmet.pethub.ui.components.appButtons.AppClickableText
import com.autistasgourmet.pethub.ui.components.appButtons.AppPrimaryButton
import com.autistasgourmet.pethub.ui.components.appFields.AppTextArea
import com.google.android.gms.location.LocationServices
import java.util.Locale

@Composable
fun ReportStreetAnimalScreen(
    viewModel: ReportStreetAnimalViewModel = hiltViewModel(),
    onReportSuccess: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.saveSuccess.collect { if (it) onReportSuccess() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppSectionText(
            modifier = Modifier.padding(bottom = 16.dp),
            title = "Fotos del animal",
            textStyle = MaterialTheme.typography.titleMedium,
            content = {
                Spacer(modifier = Modifier.height(16.dp))
                AppPhotoSelector(
                    selectedPhotos = viewModel.selectedPhotoUris,
                    onPhotosSelected = viewModel::onPhotosSelected
                )
            }
        )

        AppTextArea(
            value = viewModel.description,
            onValueChange = viewModel::onDescriptionChange,
            label = "DESCRIPCIÓN",
            placeholder = "¿Qué animal encontraste? Cuéntanos cómo se ve y si necesita ayuda...",
            minLines = 5,
            isError = viewModel.descriptionError != null,
            errorMessage = viewModel.descriptionError,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LocationCard(
            address = viewModel.address,
            onUseCurrentLocation = viewModel::onUseCurrentLocation,
            addressError = viewModel.addressError
        )

        Spacer(modifier = Modifier.height(8.dp))

        AppPrimaryButton(
            modifier = Modifier.padding(vertical = 16.dp),
            text = if (viewModel.isLoading) "Publicando..." else "Publicar",
            onClick = viewModel::saveReport,
            enabled = !viewModel.isLoading
        )
    }
}

@Composable
private fun LocationCard(
    address: String,
    onUseCurrentLocation: (String) -> Unit,
    addressError: String?
) {
    val context = LocalContext.current
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }
    val geocoder = remember { Geocoder(context, Locale.getDefault()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            resolveCurrentAddress(fusedLocationClient, geocoder, onUseCurrentLocation)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (addressError != null) Modifier.border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error,
                    shape = RoundedCornerShape(16.dp)
                ) else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Ubicación",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            AppHighlightedText(
                normalText = "Pulsa ",
                highlightedText = "Usar mi ubicación actual",
                normalTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                highlightedTextColor = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = ", tu ubicación se detectará automáticamente.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (address.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ubicación: $address",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AppClickableText(
                text = "Usar mi ubicación actual",
                onClick = {
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                    if (hasPermission) {
                        resolveCurrentAddress(fusedLocationClient, geocoder, onUseCurrentLocation)
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                }
            )

            if (addressError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = addressError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Suppress("MissingPermission")
private fun resolveCurrentAddress(
    fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient,
    geocoder: Geocoder,
    onResolved: (String) -> Unit
) {
    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
        if (location != null) {
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            val resolved = addresses?.firstOrNull()?.getAddressLine(0) ?: ""
            onResolved(resolved)
        }
    }
}
