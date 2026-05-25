package com.autistasgourmet.pethub.ui.features.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.autistasgourmet.pethub.domain.repository.PetRepository
import com.autistasgourmet.pethub.ui.components.media.AppBase64Image
import com.autistasgourmet.pethub.ui.components.appCards.MatchUserCard
import com.autistasgourmet.pethub.ui.theme.PetHubTheme
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MatchesScreen(
    viewModel: MatchesViewModel = hiltViewModel(),
    petRepository: PetRepository,
    onNavigateToProfile: (String, String) -> Unit,
    onNavigateToChat: (String, String, String, String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    MatchesScreenContent(
        uiState = uiState,
        petRepository = petRepository,
        onTabSelected = viewModel::onTabSelected,
        onAcceptInterest = viewModel::onAcceptInterest,
        onRejectInterest = viewModel::onRejectInterest,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToChat = onNavigateToChat,
        isMessageMine = viewModel::isMessageMine
    )
}

@Composable
fun MatchesScreenContent(
    uiState: MatchesUiState,
    petRepository: PetRepository,
    onTabSelected: (Int) -> Unit,
    onAcceptInterest: (String, String) -> Unit,
    onRejectInterest: (String, String) -> Unit,
    onNavigateToProfile: (String, String) -> Unit,
    onNavigateToChat: (String, String, String, String) -> Unit,
    isMessageMine: (String) -> Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Matches",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        val subtitle = if (uiState.selectedTab == 0) 
            "Personas interesadas en tus mascotas" 
        else 
            "Tus conexiones de adopción"
            
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TabRow(
            selectedTabIndex = uiState.selectedTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            },
            divider = {}
        ) {
            Tab(
                selected = uiState.selectedTab == 0,
                onClick = { onTabSelected(0) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Solicitudes")
                        Spacer(modifier = Modifier.width(4.dp))
                        BadgeBox(count = uiState.requests.size)
                    }
                }
            )
            Tab(
                selected = uiState.selectedTab == 1,
                onClick = { onTabSelected(1) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Matches")
                        Spacer(modifier = Modifier.width(4.dp))
                        BadgeBox(count = uiState.confirmedMatches.size)
                    }
                }
            )
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val itemsToShow = if (uiState.selectedTab == 0) uiState.requests else uiState.confirmedMatches
            
            if (itemsToShow.isEmpty()) {
                val emptyMessage = if (uiState.selectedTab == 0)
                    "Aún no existen candidatos para tus publicaciones."
                else
                    "No tienes conexiones de adopción confirmadas aún."
                    
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (uiState.selectedTab == 0) {
                        items(uiState.requests) { request ->
                            MatchUserCard(
                                userName = request.fullName,
                                interestedInPetName = request.interestedInPetName,
                                location = request.location,
                                description = request.description,
                                petPhotoId = request.petPhotoId,
                                petRepository = petRepository,
                                onViewProfileClick = { onNavigateToProfile(request.userId, request.interestedInPetName) },
                                onAccept = { onAcceptInterest(request.petId, request.userId) },
                                onReject = { onRejectInterest(request.petId, request.userId) }
                            )
                        }
                    } else {
                        items(uiState.confirmedMatches) { match ->
                            ConfirmedMatchItem(
                                match = match,
                                petRepository = petRepository,
                                isMine = isMessageMine(match.lastSenderId),
                                onClick = { onNavigateToChat(match.matchId, match.fullName, match.interestedInPetName, match.petPhotoId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeBox(count: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE0C8FF))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF5A3194),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ConfirmedMatchItem(
    match: MatchItemUiState,
    petRepository: PetRepository,
    isMine: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0C8FF)),
                contentAlignment = Alignment.Center
            ) {
                if (match.petPhotoId.isNotEmpty()) {
                    AppBase64Image(
                        photoId = match.petPhotoId,
                        petRepository = petRepository,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF5A3194),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${match.fullName} · ${match.interestedInPetName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                val lastMsgText = if (match.lastMessage.isNotEmpty()) {
                    val prefix = when {
                        isMine -> "Tú: "
                        match.lastSenderId.isEmpty() -> ""
                        else -> "${match.fullName.split(" ").firstOrNull() ?: ""}: "
                    }
                    "$prefix${match.lastMessage}"
                } else {
                    "Ahora pueden enviarse mensajes..."
                }
                
                Text(
                    text = lastMsgText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            if (match.timestamp > 0) {
                Text(
                    text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(match.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
