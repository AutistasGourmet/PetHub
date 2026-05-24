package com.autistasgourmet.pethub.ui.features.streetAnimals.report

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.domain.repository.AuthRepository
import com.autistasgourmet.pethub.domain.repository.StreetAnimalRepository
import com.autistasgourmet.pethub.domain.usecase.SaveReportError
import com.autistasgourmet.pethub.domain.usecase.SaveStreetAnimalReportUseCase
import com.autistasgourmet.pethub.ui.util.ImageUtils
import com.autistasgourmet.pethub.ui.util.SnackbarManager
import com.google.firebase.FirebaseNetworkException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ReportStreetAnimalViewModel @Inject constructor(
    application: Application,
    private val saveReportUseCase: SaveStreetAnimalReportUseCase,
    private val authRepository: AuthRepository,
    private val streetAnimalRepository: StreetAnimalRepository
) : AndroidViewModel(application) {

    var description by mutableStateOf("")
        private set
    var address by mutableStateOf("")
        private set
    var selectedPhotoUris by mutableStateOf<List<Uri>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var descriptionError by mutableStateOf<String?>(null)
        private set
    var addressError by mutableStateOf<String?>(null)
        private set

    private val _saveSuccess = MutableSharedFlow<Boolean>()
    val saveSuccess = _saveSuccess.asSharedFlow()

    fun onDescriptionChange(value: String) { description = value; descriptionError = null }
    fun onAddressChange(value: String) { address = value; addressError = null }
    fun onPhotosSelected(uris: List<Uri>) { selectedPhotoUris = uris }

    fun onUseCurrentLocation(resolvedAddress: String) {
        address = resolvedAddress
        addressError = null
    }

    fun saveReport() {
        viewModelScope.launch {
            isLoading = true
            descriptionError = null
            addressError = null

            val currentUser = authRepository.currentUser.first()
            if (currentUser == null) {
                SnackbarManager.showMessage("Inicia sesión primero")
                isLoading = false
                return@launch
            }

            if (selectedPhotoUris.isEmpty()) {
                SnackbarManager.showMessage("Debes subir al menos una foto")
                isLoading = false
                return@launch
            }

            try {
                val photoIds = mutableListOf<String>()
                selectedPhotoUris.forEach { uri ->
                    val base64 = ImageUtils.uriToBase64(getApplication(), uri)
                    if (base64 != null) {
                        streetAnimalRepository.saveReportPhoto(currentUser.uid, base64)
                            .onSuccess { id -> photoIds.add(id) }
                            .onFailure { throw it }
                    }
                }

                val report = StreetAnimalReport(
                    id = UUID.randomUUID().toString(),
                    reporterEmail = currentUser.email,
                    reporterName = currentUser.name,
                    description = description,
                    address = address,
                    photos = photoIds,
                    timestamp = System.currentTimeMillis()
                )

                saveReportUseCase(report)
                    .onSuccess { _saveSuccess.emit(true) }
                    .onFailure { handleError(it) }
            } catch (e: Exception) {
                SnackbarManager.showMessage("Error al procesar imágenes: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun handleError(e: Throwable) {
        when (e) {
            is SaveReportError.InvalidFields -> {
                e.errors.forEach { error ->
                    when (error) {
                        is SaveReportError.EmptyDescription -> descriptionError = "Describe el animal que encontraste"
                        is SaveReportError.EmptyAddress -> addressError = "Indica la ubicación del animal"
                        is SaveReportError.NoPhotos -> SnackbarManager.showMessage("Debes subir al menos una foto")
                        else -> {}
                    }
                }
            }
            is FirebaseNetworkException -> SnackbarManager.showMessage("Error de red. Revisa tu conexión.")
            else -> SnackbarManager.showMessage(e.message ?: "Ocurrió un error inesperado")
        }
    }
}
