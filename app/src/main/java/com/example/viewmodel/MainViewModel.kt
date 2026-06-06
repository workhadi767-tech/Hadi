package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.Content
import com.example.api.GenerateContentRequest
import com.example.api.Part
import com.example.api.RetrofitClient
import com.example.utils.TimeUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

data class CosmicTimeState(
    val hours: String = "00",
    val minutes: String = "00",
    val seconds: String = "00",
    val milliseconds: String = "000",
    val formattedGregorianDate: String = "",
    val gregorianYear: Int = 2026,
    val weekOfYear: Int = 1,
    val dayOfWeek: String = "",
    val monthName: String = "",
    val hijriDay: Int = 1,
    val hijriMonthName: String = "",
    val hijriYear: Int = 1447,
    val hijriFormatted: String = ""
)

sealed interface PredictionState {
    object Idle : PredictionState
    object Loading : PredictionState
    data class Success(val predictionText: String) : PredictionState
    data class Error(val errorMessage: String) : PredictionState
}

data class BookmarkedPrediction(
    val id: Long,
    val year: Int,
    val category: String,
    val query: String,
    val response: String,
    val timestamp: Long
)

class MainViewModel : ViewModel() {

    private val _clockState = MutableStateFlow(CosmicTimeState())
    val clockState: StateFlow<CosmicTimeState> = _clockState.asStateFlow()

    private val _selectedFutureYear = MutableStateFlow(2030)
    val selectedFutureYear: StateFlow<Int> = _selectedFutureYear.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Space")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _customQuery = MutableStateFlow("")
    val customQuery: StateFlow<String> = _customQuery.asStateFlow()

    private val _predictionState = MutableStateFlow<PredictionState>(PredictionState.Idle)
    val predictionState: StateFlow<PredictionState> = _predictionState.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<BookmarkedPrediction>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkedPrediction>> = _bookmarks.asStateFlow()

    init {
        // High-precision clock tick loop
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _clockState.value = calculateClockState(now)
                delay(80) // Refreshes fast enough to capture live running of time & milliseconds fluently
            }
        }
    }

    private fun calculateClockState(rawMillis: Long): CosmicTimeState {
        val cal = Calendar.getInstance()
        cal.timeInMillis = rawMillis

        val hours = String.format("%02d", cal.get(Calendar.HOUR_OF_DAY))
        val minutes = String.format("%02d", cal.get(Calendar.MINUTE))
        val seconds = String.format("%02d", cal.get(Calendar.SECOND))
        val millis = String.format("%03d", rawMillis % 1000)

        val dayIndex = cal.get(Calendar.DAY_OF_WEEK) - 1
        val dayOfWeek = if (dayIndex in 0..6) TimeUtils.DAYS_OF_WEEK[dayIndex] else "Sunday"
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        
        val monthIndex = cal.get(Calendar.MONTH)
        val monthName = if (monthIndex in 0..11) TimeUtils.GREGORIAN_MONTHS[monthIndex] else "January"
        val year = cal.get(Calendar.YEAR)

        val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR)

        val hijri = TimeUtils.getHijriDate()

        return CosmicTimeState(
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            milliseconds = millis,
            formattedGregorianDate = "$dayOfWeek, $dayOfMonth $monthName $year",
            gregorianYear = year,
            weekOfYear = weekOfYear,
            dayOfWeek = dayOfWeek,
            monthName = monthName,
            hijriDay = hijri.day,
            hijriMonthName = hijri.monthName,
            hijriYear = hijri.year,
            hijriFormatted = hijri.formatted
        )
    }

    fun setFutureYear(year: Int) {
        _selectedFutureYear.value = year
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setCustomQuery(query: String) {
        _customQuery.value = query
    }

    fun clearCustomQuery() {
        _customQuery.value = ""
    }

    fun fetchFuturePrediction() {
        val year = _selectedFutureYear.value
        val category = _selectedCategory.value
        val query = _customQuery.value.trim()

        val prompt = if (query.isNotEmpty()) {
            "User asks about the future in the year $year: '$query'. " +
            "Predict this specific future scenario in detail. Describe what will happen, physical or social transformations, and scientific possibilities. " +
            "Include calculations or reference to dates/Hijri era around year ${TimeUtils.estimateHijriYearForGregorianYear(year)} AH if applicable. " +
            "Write the response in friendly, engaging Hinglish (Hindi written in English alphabet) with a warm tone, " +
            "using clear English markdown headings (#, ##) and bullet points for structured prediction."
        } else {
            "Predict in detail the state of humanity, science, and the world in the year $year, specializing heavily in the category: '$category'. " +
            "Also estimate the corresponding calculated Islamic Hijri Year, which would be approx ${TimeUtils.estimateHijriYearForGregorianYear(year)} AH. " +
            "Write the response in highly descriptive, scientifically-grounded, poetic yet clear Hinglish (Hindi in English script) " +
            "mixed with detailed bullet points in English. Use beautiful formatting."
        }

        viewModelScope.launch {
            _predictionState.value = PredictionState.Loading
            
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
                _predictionState.value = PredictionState.Error(
                    "API Key Missing! Please add your GEMINI_API_KEY inside the Secrets panel of Google AI Studio."
                )
                return@launch
            }

            try {
                val systemInstruction = Content(
                    parts = listOf(Part("You are KaalChakra AI, an ancient and highly advanced futuristic temporal oracle who sees past, present, and all possible future timelines, calendars, astronomical eclipses, and worlds of technology. You write beautiful, deep, and mind-boggling predictions in comfortable, natural Hinglish (Hindi words written in Latin alphabets) with crisp English bullet points where structure is required. Keep your tone respectful, inspiring, and scientifically aware (no supernatural fake predictions, only realistic scientific/astronomical forecasts)."))
                )

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(prompt)))),
                    systemInstruction = systemInstruction
                )

                val response = RetrofitClient.geminiService.generateContent(
                    model = "gemini-3.5-flash",
                    apiKey = apiKey,
                    request = request
                )

                val prediction = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (prediction != null) {
                    _predictionState.value = PredictionState.Success(prediction)
                } else {
                    _predictionState.value = PredictionState.Error("Dimensions are fluctuating! Got empty response from the temporal nexus.")
                }
            } catch (e: Exception) {
                _predictionState.value = PredictionState.Error("Chronological link failed: ${e.localizedMessage ?: "Unknown Time Space Rift"}")
            }
        }
    }

    fun bookmarkCurrentPrediction() {
        val state = _predictionState.value
        if (state is PredictionState.Success) {
            val label = if (_customQuery.value.trim().isNotEmpty()) _customQuery.value.trim() else "Forecast for ${_selectedCategory.value}"
            val newBookmark = BookmarkedPrediction(
                id = System.currentTimeMillis(),
                year = _selectedFutureYear.value,
                category = _selectedCategory.value,
                query = label,
                response = state.predictionText,
                timestamp = System.currentTimeMillis()
            )
            _bookmarks.value = listOf(newBookmark) + _bookmarks.value
        }
    }

    fun deleteBookmark(bookmarkId: Long) {
        _bookmarks.value = _bookmarks.value.filter { it.id != bookmarkId }
    }
}
