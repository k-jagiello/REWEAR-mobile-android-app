package com.example.rewear.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.rewear.R
import com.example.rewear.data.local.entity.ClothingEntity

private val Background = Color(0xFF242330)
private val CardColor = Color(0xFF302E3E)
private val CardBorder = Color(0xFF3F3C50)
private val LighterCardColor = Color(0xFF443A5D)
private val Accent = Color(0xFFBCB0D0)
private val TextWhite = Color(0xFFF5F1FA)
private val TextGrey = Color(0xFFB5B0C5)

private val ButtonColor = Color(0xFFC7B5F8)
private val SecondaryButtonColor = Color(0xFF3C394D)
private val GreenColor = Color(0xFFA8C9B9)

private val CollageBackground = Color(0xFFF3EFEA)
private val CollageEmptySlot = Color(0xFFD5CFC7)

@Composable
fun AssistantScreen(
    clothes: List<ClothingEntity> = defaultSampleOutfitItems(),
    generatedItems: List<ClothingEntity> = defaultSampleOutfitItems(),
    outfitName: String = "Na lekko",
    description: String = "Lniana koszula oddycha, a proste jeansy i trampki sprawdzą się na dłuższym spacerze.",
    onGenerateClick: (
        String,
        String,
        String,
        String,
        List<ClothingEntity>
    ) -> Unit = { _, _, _, _, _ -> },
    onSaveClick: (List<ClothingEntity>) -> Unit = {},
    onEditClick: (List<ClothingEntity>) -> Unit = {}
) {
    var mood by remember { mutableStateOf("Swobodnie") }
    var occasion by remember { mutableStateOf("Spacer") }
    var weather by remember {
        mutableStateOf("18°C, słońce, lekki wiatr")
    }

    var message by remember { mutableStateOf("") }

    var lastMessage by remember {
        mutableStateOf("Mam ochotę na coś lekkiego na spacer.")
    }

    val availableClothes = clothes.filter {
        it.is_clean && it.is_active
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
            Spacer(modifier = Modifier.height(16.dp))

            AssistantHeader()

            Spacer(modifier = Modifier.height(10.dp))

            // Wybór nastroju i okazji
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectionCard(
                    title = "Nastrój",
                    value = mood,
                    options = listOf(
                        "Swobodnie",
                        "Elegancko",
                        "Sportowo",
                        "Wygodnie",
                        "Romantycznie"
                    ),
                    onValueChange = { mood = it },
                    modifier = Modifier.weight(1f)
                )

                SelectionCard(
                    title = "Okazja",
                    value = occasion,
                    options = listOf(
                        "Spacer",
                        "Uczelnia",
                        "Praca",
                        "Spotkanie",
                        "Randka",
                        "Impreza"
                    ),
                    onValueChange = { occasion = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            WeatherCard(
                value = weather,
                onValueChange = { weather = it }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Wiadomość użytkownika
            UserMessage(message = lastMessage)

            Spacer(modifier = Modifier.height(14.dp))

            AssistantMessageHeader()

            Spacer(modifier = Modifier.height(12.dp))

            OutfitProposalCard(
                name = outfitName,
                items = generatedItems,
                description = description
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Przyciski pod propozycją stylizacji
            OutfitActionButtons(
                onSaveClick = {
                    onSaveClick(generatedItems)
                },
                onEditClick = {
                    onEditClick(generatedItems)
                },
                onGenerateClick = {
                    onGenerateClick(
                        mood,
                        occasion,
                        weather,
                        lastMessage,
                        availableClothes
                    )
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            MessageInput(
                value = message,
                onValueChange = { message = it },
                onSendClick = {
                    if (message.isNotBlank()) {
                        lastMessage = message.trim()

                        onGenerateClick(
                            mood,
                            occasion,
                            weather,
                            lastMessage,
                            availableClothes
                        )

                        message = ""
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        BottomNavigation()
    }
}

@Composable
private fun AssistantHeader() {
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
            text = "Asystent stylu",
            color = Accent,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(x = 12.dp)
        )
    }
}

@Composable
private fun SelectionCard(
    title: String,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardColor)
                .border(
                    1.dp,
                    CardBorder,
                    RoundedCornerShape(12.dp)
                )
                .clickable { expanded = true }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = TextGrey,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = value,
                    color = TextWhite,
                    fontSize = 14.sp
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Rozwiń",
                tint = TextGrey,
                modifier = Modifier.size(20.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CardColor)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = TextWhite,
                            fontSize = 14.sp
                        )
                    },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun WeatherCard(
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CardColor)
            .border(
                1.dp,
                CardBorder,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Pogoda · wpisana ręcznie",
                color = TextGrey,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = TextWhite,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(Accent),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Edytuj pogodę",
            tint = TextGrey,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun UserMessage(
    message: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 3.dp
                    )
                )
                .background(LighterCardColor)
                .padding(
                    horizontal = 14.dp,
                    vertical = 10.dp
                )
        ) {
            Text(
                text = message,
                color = TextWhite,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun AssistantMessageHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = ButtonColor,
            modifier = Modifier.size(17.dp)
        )

        Spacer(modifier = Modifier.width(7.dp))

        Text(
            text = "Asystent REWEAR · propozycja dla Ciebie",
            color = ButtonColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun OutfitProposalCard(
    name: String,
    items: List<ClothingEntity>,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardColor)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                color = TextWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "${items.size} rzeczy",
                color = TextGrey,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutfitCollage(items = items)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = description,
            color = TextGrey,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(7.dp))

        if (
            items.isNotEmpty() &&
            items.all { it.is_clean && it.is_active }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = GreenColor,
                    modifier = Modifier.size(14.dp)
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "Wyłącznie Twoje czyste, aktywne rzeczy",
                    color = GreenColor,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun OutfitCollage(
    items: List<ClothingEntity>
) {
    val firstItem = items.getOrNull(0)
    val secondItem = items.getOrNull(1)
    val thirdItem = items.getOrNull(2)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f)
            .clip(RoundedCornerShape(20.dp))
            .background(CollageBackground)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Lewy kafelek – koszula
        CollageItem(
            item = firstItem,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )

        // Prawa kolumna – spodnie i buty
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CollageItem(
                item = secondItem,
                modifier = Modifier
                    .weight(2f)
                    .fillMaxWidth()
            )

            CollageItem(
                item = thirdItem,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CollageItem(
    item: ClothingEntity?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CollageEmptySlot),
        contentAlignment = Alignment.Center
    ) {
        if (item != null) {
            AsyncImage(
                model = item.photo_uri,
                placeholder = painterResource(
                    id = R.drawable.no_image_clothing
                ),
                error = painterResource(
                    id = R.drawable.no_image_clothing
                ),
                fallback = painterResource(
                    id = R.drawable.no_image_clothing
                ),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(
                    id = R.drawable.no_image_clothing
                ),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(35.dp)
            )
        }
    }
}

@Composable
private fun OutfitActionButtons(
    onSaveClick: () -> Unit,
    onEditClick: () -> Unit,
    onGenerateClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ButtonColor)
                .clickable { onSaveClick() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.BookmarkBorder,
                contentDescription = null,
                tint = Background,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = "Zapisz",
                color = Background,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SecondaryButtonColor)
                .clickable { onEditClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Zmień",
                color = TextWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SecondaryButtonColor)
                .clickable { onGenerateClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Inna propozycja",
                color = TextWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MessageInput(
    value: String,
    onValueChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CardColor)
            .border(
                1.dp,
                CardBorder,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = TextWhite,
                fontSize = 12.sp
            ),
            cursorBrush = SolidColor(Accent),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = "Napisz wiadomość...",
                            color = TextGrey,
                            fontSize = 12.sp
                        )
                    }

                    innerTextField()
                }
            }
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(ButtonColor)
                .clickable { onSendClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowUpward,
                contentDescription = "Wyślij wiadomość",
                tint = Background,
                modifier = Modifier.size(19.dp)
            )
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
            selected = true
        )

        NavigationItem(
            icon = R.drawable.map,
            label = "Mapa",
            selected = false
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
                    if (selected) LighterCardColor
                    else Color.Transparent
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
private fun defaultSampleOutfitItems(): List<ClothingEntity> = listOf(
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
        photo_uri = "android.resource://com.example.rewear/${R.drawable.trampki}",
        category = "Buty",
        style = "Codzienne",
        main_color = "Beżowy",
        rating = 5
    )
)