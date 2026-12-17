package com.example.rewear.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rewear.data.local.entity.ClothingEntity
import com.example.rewear.data.local.entity.OutfitEntity
import com.example.rewear.data.local.entity.OutfitItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AssistantUiState(
    val outfitName: String = "",
    val generatedItems: List<ClothingEntity> = emptyList(),
    val description: String = "",
    val isGenerating: Boolean = false,
    val noMatchesMessage: String? = null,
    val errorMessage: String? = null,
    val saveStatus: SaveStatus = SaveStatus.Idle
)

class AssistantViewModel(
    private val currentUserId: Long,
    private val onPersistOutfit: suspend (OutfitEntity, List<OutfitItemEntity>) -> Boolean = { _, _ -> true }
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private var lastParamsKey: String? = null
    private var lastVariantIndex: Int = 0
    private var cachedVariants: List<ScoredVariant> = emptyList()

    private data class ScoredItem(
        val item: ClothingEntity,
        val score: Int,
        val reasons: List<String>
    )

    private data class ScoredVariant(
        val items: List<ScoredItem>,
        val avgScore: Double,
        val avgRating: Double,
        val sortedIds: List<Long>
    )

    fun generate(
        mood: String,
        occasion: String,
        weather: String,
        message: String,
        clothes: List<ClothingEntity>
    ) {
        _uiState.update { it.copy(isGenerating = true, noMatchesMessage = null, errorMessage = null, saveStatus = SaveStatus.Idle) }

        val candidates = clothes
            .distinctBy { it.id }
            .filter { it.user_id == currentUserId && it.is_clean && it.is_active }

        if (candidates.isEmpty()) {
            lastParamsKey = null
            cachedVariants = emptyList()
            _uiState.update {
                it.copy(
                    outfitName = "",
                    generatedItems = emptyList(),
                    description = "",
                    isGenerating = false,
                    noMatchesMessage = "Brakuje ubrań do złożenia zestawu"
                )
            }
            return
        }

        val paramsKey = "$mood|$occasion|$weather|${message.trim().lowercase()}|${candidates.map { it.id }.sorted()}"
        if (paramsKey == lastParamsKey && cachedVariants.isNotEmpty()) {
            lastVariantIndex = (lastVariantIndex + 1) % cachedVariants.size
            val chosen = cachedVariants[lastVariantIndex]
            val note = if (cachedVariants.size == 1) " (brak innych alternatyw)" else ""
            emitVariant(chosen, occasion, mood, note)
            return
        }

        val temp = extractTemperature(weather)
        val preferredSeason = when {
            temp == null -> null
            temp < 5 -> "zima"
            temp < 20 -> "wiosna_jesien"
            else -> "lato"
        }

        val occasionStyle = when (occasion.trim().lowercase()) {
            "spacer", "uczelnia" -> "codzienne"
            "praca" -> "do pracy"
            "spotkanie", "randka" -> "eleganckie"
            "impreza" -> "wieczorowe"
            else -> null
        }

        val moodStyle = when (mood.trim().lowercase()) {
            "swobodnie", "wygodnie" -> "codzienne"
            "elegancko" -> "eleganckie"
            "sportowo" -> "sportowe"
            "romantycznie" -> "wieczorowe"
            else -> null
        }

        val msgLower = message.lowercase()
        val scored = candidates.map { item ->
            var score = 0
            val reasons = mutableListOf<String>()

            if (occasionStyle != null && item.style.equals(occasionStyle, ignoreCase = true)) {
                score += 2
                reasons.add("pasuje do okazji ($occasion)")
            }
            if (moodStyle != null && item.style.equals(moodStyle, ignoreCase = true)) {
                score += 1
                reasons.add("pasuje do nastroju ($mood)")
            }
            val seasonMatch = when (preferredSeason) {
                "zima" -> item.winter
                "wiosna_jesien" -> item.spring || item.autumn
                "lato" -> item.summer
                else -> false
            }
            if (seasonMatch) {
                score += 1
                reasons.add("odpowiedni na pogodę")
            }

            if (msgLower.isNotBlank()) {
                val matchesMsg =
                    item.main_color.isNotBlank() && msgLower.contains(item.main_color.lowercase()) ||
                            item.colors.any { it.isNotBlank() && msgLower.contains(it.lowercase()) } ||
                            item.style.isNotBlank() && msgLower.contains(item.style.lowercase()) ||
                            item.category.isNotBlank() && msgLower.contains(item.category.lowercase())
                if (matchesMsg) {
                    score += 1
                    reasons.add("zgodny z opisem")
                }
            }
            ScoredItem(item, score, reasons)
        }.sortedWith(
            compareByDescending<ScoredItem> { it.score }
                .thenByDescending { it.item.rating }
                .thenBy { it.item.id }
        )

        val dresses = scored.filter { it.item.category.lowercase() in listOf("sukienka", "sukienki") }
        val tops = scored.filter { it.item.category.lowercase() in listOf("top", "topy", "t-shirt") }
        val bottoms = scored.filter { it.item.category.lowercase() in listOf("spodnie", "spódnica") }
        val shoes = scored.filter { it.item.category.lowercase() in listOf("buty", "obuwie") }
        val outerwear = scored.filter {
            it.item.category.lowercase() in listOf("okrycie wierzchnie", "kurtka", "płaszcz", "okrycie")
        }

        val variants = mutableListOf<ScoredVariant>()
        val needCoat = temp != null && temp < 5

        fun buildWithExtras(base: List<ScoredItem>) {
            val withShoes = if (shoes.isNotEmpty()) listOf(base + shoes.first()) else listOf(base)
            withShoes.forEach { combo ->
                val finalCombo = if (needCoat && outerwear.isNotEmpty()) {
                    (combo + outerwear.first()).distinctBy { it.item.id }
                } else {
                    combo.distinctBy { it.item.id }
                }
                variants.add(
                    ScoredVariant(
                        items = finalCombo,
                        avgScore = finalCombo.map { it.score }.average(),
                        avgRating = finalCombo.map { it.item.rating }.average(),
                        sortedIds = finalCombo.map { it.item.id }.sorted()
                    )
                )
            }
        }

        dresses.forEach { buildWithExtras(listOf(it)) }
        for (top in tops) {
            for (bottom in bottoms) {
                buildWithExtras(listOf(top, bottom))
            }
        }

        val uniqueSortedVariants = variants
            .distinctBy { it.sortedIds }
            .sortedWith(
                compareByDescending<ScoredVariant> { it.avgScore }
                    .thenByDescending { it.avgRating }
                    .thenBy { it.sortedIds.joinToString(",") }
            )

        if (uniqueSortedVariants.isEmpty()) {
            lastParamsKey = null
            cachedVariants = emptyList()
            _uiState.update {
                it.copy(
                    outfitName = "",
                    generatedItems = emptyList(),
                    description = "",
                    isGenerating = false,
                    noMatchesMessage = "Brakuje ubrań do złożenia zestawu"
                )
            }
            return
        }

        lastParamsKey = paramsKey
        lastVariantIndex = 0
        cachedVariants = uniqueSortedVariants
        emitVariant(uniqueSortedVariants.first(), occasion, mood, "")
    }

    private fun emitVariant(variant: ScoredVariant, occasion: String, mood: String, suffix: String) {
        val name = if (occasion.isNotBlank()) "Stylizacja: $occasion" else "Propozycja asystenta"
        val reasons = variant.items.flatMap { it.reasons }.distinct().joinToString(", ")
        val desc = if (reasons.isNotBlank()) "Dobrano ponieważ: $reasons.$suffix"
        else "Zestaw dobrany do nastroju ($mood).$suffix"

        _uiState.update {
            it.copy(
                outfitName = name,
                generatedItems = variant.items.map { si -> si.item },
                description = desc,
                isGenerating = false,
                noMatchesMessage = null
            )
        }
    }

    fun saveAcceptedOutfit() {
        val state = _uiState.value
        if (state.saveStatus is SaveStatus.Saving || state.generatedItems.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(saveStatus = SaveStatus.Saving) }
            try {
                val outfit = OutfitEntity(user_id = currentUserId, name = state.outfitName.ifBlank { "Zestaw asystenta" })
                val links = state.generatedItems.distinctBy { it.id }.map { OutfitItemEntity(outfit.id, it.id) }
                val ok = onPersistOutfit(outfit, links)
                _uiState.update {
                    it.copy(saveStatus = if (ok) SaveStatus.Success else SaveStatus.Error(ValidationMessages.GENERIC_SAVE_ERROR))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(saveStatus = SaveStatus.Error(ValidationMessages.GENERIC_SAVE_ERROR)) }
            }
        }
    }

    private fun extractTemperature(weather: String): Int? {
        val regex = Regex("""(-?\d+)\s*°?\s*C""", RegexOption.IGNORE_CASE)
        return regex.find(weather)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }
}