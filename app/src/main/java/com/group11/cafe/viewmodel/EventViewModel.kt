package com.group11.cafe.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import com.group11.cafe.data.model.Event
import com.group11.cafe.data.repository.EventRepository

class EventViewModel : ViewModel() {

    private val repository =
        EventRepository()

    fun createEvent(
        event: Event,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        repository.createEvent(
            event,
            onSuccess,
            onFailure
        )
    }

    fun getEventsPage(
        lastDocument: DocumentSnapshot?,
        onSuccess: (List<Event>, DocumentSnapshot?, Boolean) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        repository.getEventsPage(
            lastDocument,
            onSuccess,
            onFailure
        )
    }

    fun getEventById(
        eventId: String,
        onSuccess: (Event) -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        repository.getEventById(
            eventId,
            onSuccess,
            onFailure
        )
    }

    fun listenToEvent(
        eventId: String,
        onChange: (Event?) -> Unit,
        onFailure: (Exception) -> Unit
    ): ListenerRegistration {
        return repository.listenToEvent(
            eventId,
            onChange,
            onFailure
        )
    }

    fun updateEvent(
        event: Event,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        repository.updateEvent(
            event,
            onSuccess,
            onFailure
        )
    }

    fun deleteEvent(
        eventId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        repository.deleteEvent(eventId, onSuccess, onFailure)
    }
}
