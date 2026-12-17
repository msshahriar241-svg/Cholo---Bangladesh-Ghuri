package com.example.cholo___bangladesh_ghuri.ui.planner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cholo___bangladesh_ghuri.data.DefaultDataRepository
import com.example.cholo___bangladesh_ghuri.ui.common.DestinationImageCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PopularDestination(
    val id: String,
    val name: String,
    val nameBn: String,
    val subtitle: String,
    val subtitleBn: String,
    val budget: Int,
    val imageUrl: String
)

data class PlannerState(
    val picked: String = "",
    val busy: Boolean = false,
    val popular: List<PopularDestination> = dests()
)

private fun d(id: String, n: String, nb: String, s: String, sb: String, b: Int) =
    PopularDestination(id, n, nb, s, sb, b, DestinationImageCatalog.imageUrlForDestination(n))

private fun dests() = listOf(
    d("sylhet", "Sylhet", "সিলেট", "Ratargul, Jaflong and tea hills", "রাতারগুল, জাফলং ও চা-বাগান", 14500),
    d("coxsbazar", "Cox's Bazar", "কক্সবাজার", "Longest sea beach and Marine Drive", "দীর্ঘতম সমুদ্রসৈকত ও মেরিন ড্রাইভ", 18000),
    d("sreemangal", "Sreemangal", "শ্রীমঙ্গল", "Tea capital and Lawachara forest", "চায়ের রাজধানী ও লাউয়াছড়া বন", 11500),
    d("bandarban", "Bandarban", "বান্দরবান", "Nilgiri clouds and hill trails", "নীলগিরির মেঘ ও পাহাড়ি পথ", 16500),
    d("sajek", "Sajek", "সাজেক", "Konglak cloud peak and valleys", "কংলাক মেঘের চূড়া ও উপত্যকা", 13500),
    d("kushtia", "Kushtia", "কুষ্টিয়া", "Lalon Shah and Kuthibari", "লালন শাহ ও কুঠিবাড়ি", 9500)
)

class TripPlannerViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = DefaultDataRepository(app)
    private val _s = MutableStateFlow(PlannerState())
    val s: StateFlow<PlannerState> = _s.asStateFlow()

    fun pick(name: String) = _s.update { it.copy(picked = name) }

    fun generate(dest: String, days: Int, budget: Int, styles: Set<String>, onDone: (Long) -> Unit) {
        if (_s.value.busy) return
        val clean = dest.trim()
        val en = _s.value.popular.firstOrNull { it.nameBn == clean }?.name ?: clean
        viewModelScope.launch {
            _s.update { it.copy(busy = true) }
            val r = runCatching { repo.generateAndSaveTrip(en.ifBlank { "Dhaka" }, days, budget, styles) }
            _s.update { it.copy(busy = false) }
            r.getOrNull()?.let { onDone(it.tripId) }
        }
    }
}