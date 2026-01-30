package com.example.mywishlistapp

import android.content.Context
import android.service.notification.Condition.newId
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mywishlistapp.data.Wish
import com.example.mywishlistapp.data.WishRepository
import com.example.mywishlistapp.location.GeofenceHelper
import com.example.mywishlistapp.location.GeofenceManager
import com.example.mywishlistapp.model.SmartSuggestion
import com.example.mywishlistapp.model.SuggestionAction
import com.example.mywishlistapp.model.SuggestionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import com.example.mywishlistapp.model.ProductivityInsight
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted




class WishViewModel(
    private val wishRepository: WishRepository = Graph.wishRepository

) : ViewModel() {
    private val dismissedSuggestionIds = MutableStateFlow<Set<String>>(emptySet())
    private val snoozedUntilMap = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val notifiedSuggestionIds = MutableStateFlow<Set<String>>(emptySet())


    var wishTitleState by mutableStateOf("")
    var wishDescriptionState by mutableStateOf("")
    var wishCategoryState by mutableStateOf("")
    var wishPriorityState by mutableStateOf("Medium")
    var wishDateState by mutableStateOf<Long?>(null)
    var isLocationReminderState by mutableStateOf(false)
    var latitudeState by mutableStateOf<Double?>(null)
    var longitudeState by mutableStateOf<Double?>(null)
    var radiusState by mutableStateOf<Float?>(200f)




    val getAllWishes: Flow<List<Wish>> =
        wishRepository.getWishes()

    val futureWishes: Flow<List<Wish>> =
        getAllWishes.map { list ->
            list.filter {
                it.dueDate > System.currentTimeMillis() && !it.isCompleted
            }
        }

    val overdueWishes: Flow<List<Wish>> =
        getAllWishes.map { list ->
            list.filter {
                it.dueDate <= System.currentTimeMillis() && !it.isCompleted
            }
        }

    val completedWishes: Flow<List<Wish>> =
        getAllWishes.map { list ->
            list.filter { it.isCompleted }
        }

    val productivityInsights: StateFlow<List<ProductivityInsight>> =
        getAllWishes.map { wishes ->

            val insights = mutableListOf<ProductivityInsight>()
            val now = System.currentTimeMillis()

            val completed = wishes.count { it.isCompleted }
            val overdue = wishes.count { it.dueDate <= now && !it.isCompleted }
            val highPriority = wishes.count { it.priority == "High" && !it.isCompleted }
            val total = wishes.size

            if (completed >= 5) {
                insights.add(
                    ProductivityInsight(
                        id = "consistent_user",
                        message = "🔥 You are completing wishes consistently. Great discipline!"
                    )
                )
            }

            if (overdue >= 3) {
                insights.add(
                    ProductivityInsight(
                        id = "procrastination",
                        message = "⏳ You have several overdue wishes. Try breaking tasks into smaller goals."
                    )
                )
            }

            if (highPriority > 3) {
                insights.add(
                    ProductivityInsight(
                        id = "priority_overload",
                        message = "⚠️ Too many high-priority wishes. Consider re-prioritizing."
                    )
                )
            }

            if (total > 0 && completed * 100 / total >= 70) {
                insights.add(
                    ProductivityInsight(
                        id = "high_success_rate",
                        message = "🏆 You complete most of your wishes. Productivity level: HIGH!"
                    )
                )
            }

            insights
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val smartSuggestions: StateFlow<List<SmartSuggestion>> =
        getAllWishes.map { wishes ->

            val list = mutableListOf<SmartSuggestion>()
            val now = System.currentTimeMillis()

            val dueSoonCount = wishes.count {
                it.dueDate in (now + 1)..(now + 24 * 60 * 60 * 1000) &&
                        !it.isCompleted
            }

            if (dueSoonCount > 0) {
                list.add(
                    SmartSuggestion(
                        id = "due_soon",
                        message = "⏰ $dueSoonCount wish due in next 24 hours",
                        type = SuggestionType.INFO,
                        action = SuggestionAction.OPEN_UPCOMING,
                        shouldNotify = true
                    )
                )

            }

            val overdueCount = wishes.count {
                it.dueDate in 1 until now && !it.isCompleted
            }

            if (overdueCount > 0) {
                list.add(
                    SmartSuggestion(
                        id = "overdue",
                        message = "⚠️ $overdueCount wishes are overdue",
                        type = SuggestionType.WARNING,
                        action = SuggestionAction.OPEN_OVERDUE,
                        shouldNotify = true
                    )
                )

            }

            list
        }
            .combine(dismissedSuggestionIds) { list, dismissed ->
                list.filterNot { dismissed.contains(it.id) }
            }
            .combine(snoozedUntilMap) { list, snoozedMap ->
                val now = System.currentTimeMillis()
                list.filter { suggestion ->
                    snoozedMap[suggestion.id]?.let { until ->
                        now >= until
                    } ?: true
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )
    fun addWish(wish: Wish) {
        viewModelScope.launch(Dispatchers.IO) {
            wishRepository.addAWish(wish)
        }
    }
    fun updateWish(wish: Wish) {
        viewModelScope.launch(Dispatchers.IO) {
            wishRepository.updateAWish(wish)
        }
    }
    fun deleteWish(wish: Wish, context: Context) {
        viewModelScope.launch {
            if (wish.isLocationReminder) {
                GeofenceManager(context).removeGeofence(wish.id.toString())

            }
            wishRepository.deleteAWish(wish)
        }
    }


    fun markAsDone(wish: Wish) {
        viewModelScope.launch(Dispatchers.IO) {
            wishRepository.updateAWish(
                wish.copy(isCompleted = true)
            )
        }
    }
    fun dismissSuggestion(id: String) {
        dismissedSuggestionIds.value =
            dismissedSuggestionIds.value + id
    }

    fun snoozeSuggestion(id: String, minutes: Int = 10) {
        snoozedUntilMap.value =
            snoozedUntilMap.value + (id to (System.currentTimeMillis() + minutes * 60_000))
    }

    fun markSuggestionNotified(id: String) {
        notifiedSuggestionIds.value =
            notifiedSuggestionIds.value + id
    }

    fun hasNotified(id: String): Boolean {
        return notifiedSuggestionIds.value.contains(id)
    }


    fun getWishById(id: Long): Flow<Wish> =
        wishRepository.getWishById(id)

    fun onWishTitleChange(newValue: String) {
        wishTitleState = newValue
    }

    fun onWishDescriptionChange(newValue: String) {
        wishDescriptionState = newValue
    }

    fun onWishCategoryChange(newValue: String) {
        wishCategoryState = newValue
    }

    fun onWishPriorityChange(newValue: String) {
        wishPriorityState = newValue
    }

    fun onWishDateChange(date: Long) {
        wishDateState = date
    }
    fun onLocationToggleChange(enabled: Boolean) {
        isLocationReminderState = enabled
    }
    fun setLocation(
        lat: Double,
        lng: Double,
        radius: Float = 200f
    ) {
        latitudeState = lat
        longitudeState = lng
        radiusState = radius
    }
    fun resetStates() {
        wishTitleState = ""
        wishDescriptionState = ""
        wishCategoryState = ""
        wishPriorityState = "Medium"
        wishDateState = null

        isLocationReminderState = false
        latitudeState = null
        longitudeState = null
        radiusState = null
    }
    fun addWishWithReminder(wish: Wish, context: Context) {
        viewModelScope.launch {

            val newId = wishRepository.addAWishAndReturnId(wish)

            if (wish.isLocationReminder) {

                val lat = wish.latitude
                val lng = wish.longitude

                if (lat == null || lng == null) return@launch

                GeofenceManager(context).addGeofence(
                    id = newId.toString(),
                    lat = lat,
                    lng = lng,
                    radius = wish.radius ?: 100f
                )

            } else {
                AlarmScheduler.schedule(
                    context = context,
                    wishId = newId,
                    timeInMillis = wish.dueDate,
                    title = wish.title,
                    description = wish.description
                )
            }
        }
    }
    fun loadWish(wish: Wish) {
        wishTitleState = wish.title
        wishDescriptionState = wish.description
        wishCategoryState = wish.category
        wishPriorityState = wish.priority
        wishDateState = wish.dueDate
        isLocationReminderState = wish.isLocationReminder
        latitudeState = wish.latitude
        longitudeState = wish.longitude
        radiusState = wish.radius
    }



    fun updateWishWithReminder(wish: Wish, context: Context) {
        viewModelScope.launch {

            AlarmScheduler.cancel(context, wish.id)
            GeofenceManager(context).removeGeofence(wish.id.toString())

            wishRepository.updateAWish(wish)

            if (wish.isLocationReminder) {

                val lat = wish.latitude
                val lng = wish.longitude

                if (lat == null || lng == null) return@launch

                GeofenceManager(context).addGeofence(
                    id = wish.id.toString(),
                    lat = lat,
                    lng = lng,
                    radius = wish.radius ?: 100f
                )

            } else {
                AlarmScheduler.schedule(
                    context = context,
                    wishId = wish.id,
                    timeInMillis = wish.dueDate,
                    title = wish.title,
                    description = wish.description
                )
            }
        }
    }




}
