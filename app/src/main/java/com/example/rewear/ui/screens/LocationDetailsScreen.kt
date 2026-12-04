package com.example.rewear.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.rewear.R
import com.example.rewear.data.local.entity.ClothingEntity
import com.example.rewear.data.local.entity.LocationEntity
import com.example.rewear.data.local.entity.OutfitEntity

// Kolory aplikacji REWEAR
private val Background = Color(0xFF242330)
private val CardColor = Color(0xFF302E3E)
private val LighterCardColor = Color(0xFF443A5D)
private val Accent = Color(0xFFBCB0D0)
private val TextWhite = Color(0xFFF5F1FA)
private val TextGrey = Color(0xFFB5B0C5)

private val MediaCardColor = Color(0xFF53506C)
private val ButtonColor = Color(0xFFC7B5F8)

private val CollageBackground = Color(0xFFF3EFEA)
private val CollageEmptySlot = Color(0xFFD5CFC7)

@Composable
fun LocationDetailsScreen(
    location: LocationEntity = defaultSampleLocation(),
    outfit: OutfitEntity? = defaultSampleOutfit(),
    outfitItems: List<ClothingEntity> = defaultSampleOutfitItems(),
    playingAudioUri: String? = null,
    audioProgress: Map<String, Float> = emptyMap(),
    audioDuration: Map<String, String> = emptyMap(),
    videoThumbnails: Map<String, String> = emptyMap(),
    onBackClick: () -> Unit = {},
    onPhotoClick: (String) -> Unit = {},
    onVideoClick: (String) -> Unit = {},
    onAudioClick: (String) -> Unit = {},
    onOutfitClick: (OutfitEntity) -> Unit = {}
) {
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
                .padding(horizontal = 12.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            LocationHeader()

            Spacer(modifier = Modifier.height(12.dp))

            BackButton(
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            LocationNameCard(
                name = location.name
            )

            Spacer(modifier = Modifier.height(24.dp))

            LocationMediaCard(
                photos = location.photos,
                videos = location.video,
                audio = location.audio,
                playingAudioUri = playingAudioUri,
                audioProgress = audioProgress,
                audioDuration = audioDuration,
                videoThumbnails = videoThumbnails,
                onPhotoClick = onPhotoClick,
                onVideoClick = onVideoClick,
                onAudioClick = onAudioClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Stylizacja",
                color = TextWhite,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (
                outfit != null &&
                outfit.id == location.outfit_id
            ) {
                LocationOutfitCard(
                    outfit = outfit,
                    items = outfitItems,
                    onClick = {
                        onOutfitClick(outfit)
                    }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardColor)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Brak przypisanej stylizacji",
                        color = TextGrey,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        BottomNavigation()
    }
}

@Composable
private fun LocationHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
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
            text = "Twoja Mapa",
            color = Accent,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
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
            .padding(horizontal = 12.dp)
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
    name: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MediaCardColor)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = Accent,
            fontSize = 23.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LocationMediaCard(
    photos: List<String>,
    videos: List<String>,
    audio: List<String>,
    playingAudioUri: String?,
    audioProgress: Map<String, Float>,
    audioDuration: Map<String, String>,
    videoThumbnails: Map<String, String>,
    onPhotoClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    onAudioClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MediaCardColor)
            .padding(16.dp)
    ) {
        // Zdjęcia lokalizacji
        PhotosSection(
            photos = photos,
            onPhotoClick = onPhotoClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Nagrania wideo
        VideosSection(
            videos = videos,
            videoThumbnails = videoThumbnails,
            onVideoClick = onVideoClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Nagrania głosowe
        AudioSection(
            audio = audio,
            playingAudioUri = playingAudioUri,
            audioProgress = audioProgress,
            audioDuration = audioDuration,
            onAudioClick = onAudioClick
        )
    }
}

@Composable
private fun MediaSectionTitle(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = TextWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = count.toString(),
            color = Accent,
            fontSize = 12.sp
        )
    }

    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun PhotosSection(
    photos: List<String>,
    onPhotoClick: (String) -> Unit
) {
    MediaSectionTitle(
        title = "Zdjęcia",
        count = photos.size
    )

    if (photos.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardColor),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Photo,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(30.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Brak zdjęć",
                    color = TextGrey,
                    fontSize = 12.sp
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            photos.forEach { photoUri ->
                PhotoItem(
                    photoUri = photoUri,
                    onClick = {
                        onPhotoClick(photoUri)
                    }
                )
            }
        }
    }
}

@Composable
private fun PhotoItem(
    photoUri: String,
    onClick: () -> Unit
) {
    AsyncImage(
        model = photoUri,
        contentDescription = "Zdjęcie lokalizacji",
        placeholder = painterResource(
            id = R.drawable.no_image_clothing
        ),
        error = painterResource(
            id = R.drawable.no_image_clothing
        ),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .width(110.dp)
            .height(135.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CardColor)
            .clickable { onClick() }
    )
}

@Composable
private fun VideosSection(
    videos: List<String>,
    videoThumbnails: Map<String, String>,
    onVideoClick: (String) -> Unit
) {
    MediaSectionTitle(
        title = "Wideo",
        count = videos.size
    )

    if (videos.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardColor),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Videocam,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(30.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Brak nagrań wideo",
                    color = TextGrey,
                    fontSize = 12.sp
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            videos.forEachIndexed { index, videoUri ->
                VideoItem(
                    title = "Wideo ${index + 1}",
                    thumbnailUri = videoThumbnails[videoUri],
                    onClick = {
                        onVideoClick(videoUri)
                    }
                )
            }
        }
    }
}

@Composable
private fun VideoItem(
    title: String,
    thumbnailUri: String?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(140.dp)
            .height(100.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CardColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (thumbnailUri != null) {
            AsyncImage(
                model = thumbnailUri,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Background.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Odtwórz wideo",
                tint = TextWhite,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = title,
            color = TextWhite,
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Background.copy(alpha = 0.75f))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun AudioSection(
    audio: List<String>,
    playingAudioUri: String?,
    audioProgress: Map<String, Float>,
    audioDuration: Map<String, String>,
    onAudioClick: (String) -> Unit
) {
    MediaSectionTitle(
        title = "Nagrania głosowe",
        count = audio.size
    )

    if (audio.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardColor),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Brak nagrań głosowych",
                    color = TextGrey,
                    fontSize = 12.sp
                )
            }
        }
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            audio.forEachIndexed { index, audioUri ->
                AudioItem(
                    title = "Nagranie ${index + 1}",
                    duration = audioDuration[audioUri] ?: "--:--",
                    progress = audioProgress[audioUri] ?: 0f,
                    isPlaying = playingAudioUri == audioUri,
                    onClick = {
                        onAudioClick(audioUri)
                    }
                )
            }
        }
    }
}

@Composable
private fun AudioItem(
    title: String,
    duration: String,
    progress: Float,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Przycisk odtwarzania
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ButtonColor)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying)
                    Icons.Default.Pause
                else
                    Icons.Default.PlayArrow,
                contentDescription = if (isPlaying)
                    "Wstrzymaj nagranie"
                else
                    "Odtwórz nagranie",
                tint = Background,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = TextWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            AudioProgressBar(
                progress = progress
            )

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isPlaying)
                        "Odtwarzanie"
                    else
                        "Audio",
                    color = TextGrey,
                    fontSize = 10.sp
                )

                Text(
                    text = duration,
                    color = TextGrey,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun AudioProgressBar(
    progress: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(50))
            .background(LighterCardColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(ButtonColor)
        )
    }
}

@Composable
private fun LocationOutfitCard(
    outfit: OutfitEntity,
    items: List<ClothingEntity>,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(0.48f)
            .clip(RoundedCornerShape(20.dp))
            .background(CardColor)
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        if (!outfit.collage_uri.isNullOrBlank()) {
            AsyncImage(
                model = outfit.collage_uri,
                contentDescription = outfit.name,
                error = painterResource(
                    id = R.drawable.no_image_clothing
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
            )
        } else {
            OutfitCollage(items = items)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = outfit.name,
            color = TextWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = when {
                items.size == 1 -> "1 rzecz"
                items.size % 10 in 2..4 &&
                        items.size % 100 !in 12..14 ->
                    "${items.size} rzeczy"
                else -> "${items.size} rzeczy"
            },
            color = TextGrey,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun OutfitCollage(
    items: List<ClothingEntity>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(CollageBackground)
            .padding(9.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (items.size <= 1) {
            CollageItem(
                item = items.firstOrNull(),
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CollageItem(
                item = items.getOrNull(0),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CollageItem(
                    item = items.getOrNull(1),
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxWidth()
                )

                if (items.size >= 3) {
                    CollageItem(
                        item = items.getOrNull(2),
                        extraCount = (items.size - 3)
                            .coerceAtLeast(0),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CollageItem(
    item: ClothingEntity?,
    modifier: Modifier = Modifier,
    extraCount: Int = 0
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CollageEmptySlot),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = item?.photo_uri,
            fallback = painterResource(
                id = R.drawable.no_image_clothing
            ),
            error = painterResource(
                id = R.drawable.no_image_clothing
            ),
            contentDescription = item?.name ?: "Brak ubrania",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (extraCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Background.copy(alpha = 0.85f))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "+$extraCount",
                    color = TextWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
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

// Tymczasowe dane startowe do podglądu i testów ekranu
private fun defaultSampleLocation(): LocationEntity =
    LocationEntity(
        id = 1,
        user_id = 1,
        name = "Park 1 maja",
        latitude = 0.0,
        longitude = 0.0,
        photos = arrayListOf(),
        video = arrayListOf(
            "sample_video"
        ),
        audio = arrayListOf(
            "sample_audio_1",
            "sample_audio_2"
        ),
        outfit_id = 1
    )

private fun defaultSampleOutfit(): OutfitEntity =
    OutfitEntity(
        id = 1,
        user_id = 1,
        name = "Na lekko"
    )

private fun defaultSampleOutfitItems(): List<ClothingEntity> =
    listOf(
        ClothingEntity(
            id = 1,
            user_id = 1,
            name = "Koszula lniana",
            photo_uri = "android.resource://com.example.rewear/${R.drawable.koszula}",
            category = "Top",
            style = "Codzienne",
            main_color = "Biały",
            rating = 4
        ),

        ClothingEntity(
            id = 2,
            user_id = 1,
            name = "Jeansy proste",
            photo_uri = "android.resource://com.example.rewear/${R.drawable.jeansy}",
            category = "Spodnie",
            style = "Codzienne",
            main_color = "Niebieski",
            rating = 5
        ),

        ClothingEntity(
            id = 3,
            user_id = 1,
            name = "Trampki",
            photo_uri = "android.resource://com.example.rewear/drawable/trampki",
            category = "Buty",
            style = "Codzienne",
            main_color = "Beżowy",
            rating = 5
        )
    )