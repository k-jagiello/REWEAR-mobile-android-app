package com.example.rewear.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.rewear.R
import com.example.rewear.data.local.entity.LocationEntity
import com.example.rewear.data.local.entity.OutfitEntity

// Kolory aplikacji REWEAR
private val Background = Color(0xFF242330)
private val CardColor = Color(0xFF302E3E)
private val CardBorder = Color(0xFF3F3C50)
private val LighterCardColor = Color(0xFF443A5D)
private val Accent = Color(0xFFBCB0D0)
private val TextWhite = Color(0xFFF5F1FA)
private val TextGrey = Color(0xFFB5B0C5)

private val MediaCardColor = Color(0xFF53506C)
private val ButtonColor = Color(0xFFC7B5F8)

@Composable
fun LocationCreatorScreen(
    userId: Long = 1L,
    initialName: String = "",
    latitude: Double? = null,
    longitude: Double? = null,
    availableOutfits: List<OutfitEntity> = emptyList(),
    onBackClick: () -> Unit = {},
    onMapClick: () -> Unit = {},
    onSaveLocationClick: (LocationEntity) -> Unit = {}
) {
    val context = LocalContext.current

    var locationName by remember {
        mutableStateOf(initialName)
    }

    var photos by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var videos by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var audio by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var selectedOutfit by remember {
        mutableStateOf<OutfitEntity?>(null)
    }

    var showOutfitDialog by remember {
        mutableStateOf(false)
    }

    val validCoordinates =
        latitude != null &&
                longitude != null &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0

    val canSave =
        locationName.isNotBlank() && validCoordinates

    // Wybieranie zdjęć z pamięci urządzenia
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Dostęp zależy od dostawcy pliku
            }
        }

        photos = (
                photos + uris.map { it.toString() }
                ).distinct()
    }

    // Wybieranie nagrań wideo
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
        }

        videos = (
                videos + uris.map { it.toString() }
                ).distinct()
    }

    // Wybieranie nagrań głosowych
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
        }

        audio = (
                audio + uris.map { it.toString() }
                ).distinct()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            CreatorHeader()

            Spacer(modifier = Modifier.height(12.dp))

            BackButton(
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            LocationNameCard(
                value = locationName,
                onValueChange = {
                    locationName = it
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            MapSelectionCard(
                latitude = latitude,
                longitude = longitude,
                onClick = onMapClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Multimedia",
                color = TextWhite,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            MultimediaCard(
                photos = photos,
                videos = videos,
                audio = audio,
                onAddPhotoClick = {
                    photoPicker.launch(arrayOf("image/*"))
                },
                onAddVideoClick = {
                    videoPicker.launch(arrayOf("video/*"))
                },
                onAddAudioClick = {
                    audioPicker.launch(arrayOf("audio/*"))
                },
                onRemovePhoto = { uri ->
                    photos = photos.filterNot { it == uri }
                },
                onRemoveVideo = { uri ->
                    videos = videos.filterNot { it == uri }
                },
                onRemoveAudio = { uri ->
                    audio = audio.filterNot { it == uri }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stylizacja",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = if (selectedOutfit == null)
                        "Wybierz +"
                    else
                        "Zmień",
                    color = Accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clickable {
                            showOutfitDialog = true
                        }
                        .padding(4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutfitSelectionCard(
                outfit = selectedOutfit,
                onSelectClick = {
                    showOutfitDialog = true
                },
                onRemoveClick = {
                    selectedOutfit = null
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            SaveLocationButton(
                enabled = canSave,
                onClick = {
                    val currentLatitude = latitude
                    val currentLongitude = longitude

                    if (
                        canSave &&
                        currentLatitude != null &&
                        currentLongitude != null
                    ) {
                        onSaveLocationClick(
                            LocationEntity(
                                user_id = userId,
                                name = locationName.trim(),
                                latitude = currentLatitude,
                                longitude = currentLongitude,
                                photos = ArrayList(photos),
                                video = ArrayList(videos),
                                audio = ArrayList(audio),
                                outfit_id = selectedOutfit?.id
                            )
                        )
                    }
                }
            )

            if (!canSave) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Uzupełnij nazwę i wybierz lokalizację na mapie.",
                    color = TextGrey,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        BottomNavigation()
    }

    if (showOutfitDialog) {
        OutfitSelectionDialog(
            outfits = availableOutfits.filter {
                it.user_id == userId
            },
            onDismiss = {
                showOutfitDialog = false
            },
            onOutfitSelected = {
                selectedOutfit = it
                showOutfitDialog = false
            }
        )
    }
}

@Composable
private fun CreatorHeader() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.rewear_logo),
            contentDescription = "Logo REWEAR",
            modifier = Modifier
                .size(65.dp)
                .align(Alignment.CenterStart)
        )

        Text(
            text = "Kreator lokalizacji",
            color = Accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(x = 18.dp)
        )
    }
}

@Composable
private fun BackButton(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ButtonColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Undo,
            contentDescription = "Powrót",
            tint = Background,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 36.dp)
                .size(26.dp)
        )

        Text(
            text = "Powrót",
            color = Background,
            fontSize = 22.sp
        )
    }
}

@Composable
private fun LocationNameCard(
    value: String,
    onValueChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardColor)
            .border(
                1.dp,
                CardBorder,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Text(
            text = "Nazwa lokalizacji",
            color = TextGrey,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = TextWhite,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(Accent),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                text = "Wpisz nazwę lokalizacji",
                                color = TextGrey,
                                fontSize = 14.sp
                            )
                        }

                        innerTextField()
                    }
                }
            )

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MapSelectionCard(
    latitude: Double?,
    longitude: Double?,
    onClick: () -> Unit
) {
    val hasLocation =
        latitude != null && longitude != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardColor)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lokalizacja na mapie",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            if (hasLocation) {
                Text(
                    text = "Zmień",
                    color = Accent,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        onClick()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MediaCardColor)
                .clickable { onClick() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = ButtonColor,
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (hasLocation)
                    "Wybrana lokalizacja"
                else
                    "Wybierz miejsce na mapie",
                color = TextWhite,
                fontSize = 13.sp
            )

            if (hasLocation) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "%.5f, %.5f".format(
                        latitude,
                        longitude
                    ),
                    color = TextGrey,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun MultimediaCard(
    photos: List<String>,
    videos: List<String>,
    audio: List<String>,
    onAddPhotoClick: () -> Unit,
    onAddVideoClick: () -> Unit,
    onAddAudioClick: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onRemoveVideo: (String) -> Unit,
    onRemoveAudio: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MediaCardColor)
            .padding(14.dp)
    ) {
        MediaSectionHeader(
            title = "Zdjęcia",
            count = photos.size,
            onAddClick = onAddPhotoClick
        )

        Spacer(modifier = Modifier.height(10.dp))

        PhotosSection(
            photos = photos,
            onAddClick = onAddPhotoClick,
            onRemoveClick = onRemovePhoto
        )

        Spacer(modifier = Modifier.height(18.dp))

        MediaSectionHeader(
            title = "Wideo",
            count = videos.size,
            onAddClick = onAddVideoClick
        )

        Spacer(modifier = Modifier.height(10.dp))

        VideosSection(
            videos = videos,
            onAddClick = onAddVideoClick,
            onRemoveClick = onRemoveVideo
        )

        Spacer(modifier = Modifier.height(18.dp))

        MediaSectionHeader(
            title = "Nagrania głosowe",
            count = audio.size,
            onAddClick = onAddAudioClick
        )

        Spacer(modifier = Modifier.height(10.dp))

        AudioSection(
            audio = audio,
            onAddClick = onAddAudioClick,
            onRemoveClick = onRemoveAudio
        )
    }
}

@Composable
private fun MediaSectionHeader(
    title: String,
    count: Int,
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$title ($count)",
            color = TextWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = "Dodaj +",
            color = ButtonColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onAddClick() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun PhotosSection(
    photos: List<String>,
    onAddClick: () -> Unit,
    onRemoveClick: (String) -> Unit
) {
    if (photos.isEmpty()) {
        AddMediaCard(
            title = "Dodaj zdjęcie",
            icon = Icons.Outlined.Photo,
            onClick = onAddClick
        )
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            photos.forEach { uri ->
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(125.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardColor)
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Zdjęcie lokalizacji",
                        error = painterResource(
                            id = R.drawable.no_image_clothing
                        ),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    RemoveMediaButton(
                        onClick = {
                            onRemoveClick(uri)
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                    )
                }
            }

            AddMediaSlot(
                modifier = Modifier
                    .width(100.dp)
                    .height(125.dp),
                onClick = onAddClick
            )
        }
    }
}

@Composable
private fun VideosSection(
    videos: List<String>,
    onAddClick: () -> Unit,
    onRemoveClick: (String) -> Unit
) {
    if (videos.isEmpty()) {
        AddMediaCard(
            title = "Dodaj wideo",
            icon = Icons.Outlined.Videocam,
            onClick = onAddClick
        )
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            videos.forEachIndexed { index, uri ->
                Box(
                    modifier = Modifier
                        .width(130.dp)
                        .height(90.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardColor),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Accent,
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Wideo ${index + 1}",
                            color = TextGrey,
                            fontSize = 11.sp
                        )
                    }

                    RemoveMediaButton(
                        onClick = {
                            onRemoveClick(uri)
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                    )
                }
            }

            AddMediaSlot(
                modifier = Modifier
                    .width(90.dp)
                    .height(90.dp),
                onClick = onAddClick
            )
        }
    }
}

@Composable
private fun AudioSection(
    audio: List<String>,
    onAddClick: () -> Unit,
    onRemoveClick: (String) -> Unit
) {
    if (audio.isEmpty()) {
        AddMediaCard(
            title = "Dodaj nagranie",
            icon = Icons.Outlined.Mic,
            onClick = onAddClick
        )
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            audio.forEachIndexed { index, uri ->
                AudioItem(
                    title = "Nagranie ${index + 1}",
                    onRemoveClick = {
                        onRemoveClick(uri)
                    }
                )
            }

            AddMediaCard(
                title = "Dodaj kolejne nagranie",
                icon = Icons.Outlined.Mic,
                onClick = onAddClick
            )
        }
    }
}

@Composable
private fun AudioItem(
    title: String,
    onRemoveClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(LighterCardColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Mic,
                contentDescription = null,
                tint = ButtonColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Plik audio",
                color = TextGrey,
                fontSize = 10.sp
            )
        }

        RemoveMediaButton(
            onClick = onRemoveClick
        )
    }
}

@Composable
private fun AddMediaCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CardColor)
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(23.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = title,
            color = Accent,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun AddMediaSlot(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CardColor)
            .border(
                1.dp,
                Accent.copy(alpha = 0.4f),
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Dodaj",
            tint = Accent,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun RemoveMediaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(27.dp)
            .clip(CircleShape)
            .background(Background.copy(alpha = 0.85f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Usuń",
            tint = TextWhite,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun OutfitSelectionCard(
    outfit: OutfitEntity?,
    onSelectClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    if (outfit == null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardColor)
                .clickable { onSelectClick() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.kreator),
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Wybierz stylizację",
                color = Accent,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Opcjonalnie",
                color = TextGrey,
                fontSize = 10.sp
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardColor)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutfitThumbnail(
                outfit = outfit
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = outfit.name,
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Wybrana stylizacja",
                    color = TextGrey,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Zmień",
                    color = Accent,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        onSelectClick()
                    }
                )
            }

            RemoveMediaButton(
                onClick = onRemoveClick
            )
        }
    }
}

@Composable
private fun OutfitThumbnail(
    outfit: OutfitEntity
) {
    AsyncImage(
        model = outfit.collage_uri,
        contentDescription = outfit.name,
        placeholder = painterResource(
            id = R.drawable.no_image_clothing
        ),
        error = painterResource(
            id = R.drawable.no_image_clothing
        ),
        fallback = painterResource(
            id = R.drawable.no_image_clothing
        ),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(85.dp)
            .clip(RoundedCornerShape(12.dp))
    )
}

@Composable
private fun OutfitSelectionDialog(
    outfits: List<OutfitEntity>,
    onDismiss: () -> Unit,
    onOutfitSelected: (OutfitEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardColor,
        title = {
            Text(
                text = "Wybierz stylizację",
                color = Accent,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            if (outfits.isEmpty()) {
                Text(
                    text = "Nie masz jeszcze zapisanych stylizacji.",
                    color = TextGrey,
                    fontSize = 13.sp
                )
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 350.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    outfits.forEach { outfit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Background)
                                .clickable {
                                    onOutfitSelected(outfit)
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutfitThumbnail(
                                outfit = outfit
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = outfit.name,
                                color = TextWhite,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Anuluj",
                    color = Accent
                )
            }
        }
    )
}

@Composable
private fun SaveLocationButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (enabled)
                    ButtonColor
                else
                    ButtonColor.copy(alpha = 0.4f)
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.BookmarkBorder,
            contentDescription = null,
            tint = Background,
            modifier = Modifier.size(21.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "Zapisz lokalizację",
            color = Background,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun BottomNavigation() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .background(CardColor)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        NavigationItem(
            icon = R.drawable.garderoba,
            label = "Garderoba",
            selected = false
        )

        NavigationItem(
            icon = R.drawable.kreator,
            label = "Kreator",
            selected = false
        )

        NavigationItem(
            icon = R.drawable.asystant,
            label = "Asystent",
            selected = false
        )

        NavigationItem(
            icon = R.drawable.map,
            label = "Mapa",
            selected = true
        )

        NavigationItem(
            icon = R.drawable.konto,
            label = "Konto",
            selected = false
        )
    }
}

@Composable
private fun NavigationItem(
    icon: Int,
    label: String,
    selected: Boolean
) {
    Column(
        modifier = Modifier.width(62.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 43.dp, height = 29.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    if (selected)
                        LighterCardColor
                    else
                        Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = icon),
                contentDescription = label,
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = label,
            color = if (selected) Accent else TextGrey,
            fontSize = 9.sp
        )
    }
}