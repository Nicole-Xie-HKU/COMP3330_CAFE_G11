package com.group11.cafe.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.group11.cafe.data.model.Event
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.model.UserRole
import com.group11.cafe.utils.EventDeleteSteps
import com.group11.cafe.utils.EventCodes

class EventRepository {

    private val firestore =
        FirebaseFirestore.getInstance()

    fun createEvent(
        event: Event,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        UserRepository().getCurrentUser({ user ->
            val member = EventMember(event.id, user.id, user.name, UserRole.ORGANIZER, joinedAt = event.createdAt)
            val crewCode = EventCodes.generate()
            var participantCode = EventCodes.generate()
            while (participantCode == crewCode) participantCode = EventCodes.generate()

            val batch = firestore.batch()
            batch.set(firestore.collection("events").document(event.id), event.copy(hostName = user.name))
            batch.set(firestore.collection("eventMembers").document("${event.id}_${user.id}"), member)
            val codes = firestore.collection("eventCodes")
            batch.set(codes.document(crewCode), mapOf("eventId" to event.id, "role" to UserRole.CREW))
            batch.set(codes.document(participantCode), mapOf("eventId" to event.id, "role" to UserRole.PARTICIPANT))
            batch.commit().addOnSuccessListener { onSuccess() }.addOnFailureListener(onFailure)
        }, onFailure)
    }

    fun getEventsPage(
        lastDocument: DocumentSnapshot?,
        onSuccess: (List<Event>, DocumentSnapshot?, Boolean) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        var query = firestore
            .collection("events")
            .orderBy("name", Query.Direction.ASCENDING)
            .limit(10)

        if (lastDocument != null) {
            query = query.startAfter(lastDocument)
        }

        query
            .get()
            .addOnSuccessListener { documents ->
                onSuccess(
                    documents.toObjects(Event::class.java),
                    documents.lastOrNull(),
                    documents.size() == 10
                )
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }

    fun updateEvent(
        event: Event,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore
            .collection("events")
            .document(event.id)
            .set(event)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }

    fun deleteEvent(
        eventId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            onFailure(Exception("Please sign in again."))
            return
        }
        val ownerId = "${eventId}_$uid"
        val collections = listOf("eventCodes", "sessions", "tasks", "announcements", "helpRequests", "attendance", "eventMembers")
        val steps = collections.map { collection ->
            { done: () -> Unit, failed: (Exception) -> Unit ->
                deleteChildren(collection, eventId, ownerId, done, failed)
            }
        }
        EventDeleteSteps.run(steps, {
            val batch = firestore.batch()
            batch.delete(firestore.collection("eventMembers").document(ownerId))
            batch.delete(firestore.collection("events").document(eventId))
            batch.commit().addOnSuccessListener { onSuccess() }.addOnFailureListener(onFailure)
        }, onFailure)
    }

    private fun deleteChildren(collection: String, eventId: String, ownerId: String,
                               done: () -> Unit, failed: (Exception) -> Unit) {
        firestore.collection(collection).whereEqualTo("eventId", eventId).limit(100)
            .get(Source.SERVER).addOnSuccessListener { page ->
                val children = page.filterNot { collection == "eventMembers" && it.id == ownerId }
                if (children.isEmpty()) {
                    done()
                } else {
                    val batch = firestore.batch()
                    children.forEach { batch.delete(it.reference) }
                    batch.commit().addOnSuccessListener {
                        deleteChildren(collection, eventId, ownerId, done, failed)
                    }.addOnFailureListener(failed)
                }
            }.addOnFailureListener(failed)
    }

    fun listenToEvent(
        eventId: String,
        onChange: (Event?) -> Unit,
        onFailure: (Exception) -> Unit
    ): ListenerRegistration {
        return firestore
            .collection("events")
            .document(eventId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onFailure(error)
                } else if (snapshot == null || !snapshot.exists()) {
                    onChange(null)
                } else {
                    onChange(snapshot.toObject(Event::class.java))
                }
            }
    }

    fun getEventById(
        eventId: String,
        onSuccess: (Event) -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        firestore
            .collection("events")
            .document(eventId)
            .get()
            .addOnSuccessListener {

                val event =
                    it.toObject(Event::class.java)

                if (event != null) {
                    onSuccess(event)
                } else {
                    onFailure(Exception("Event not found."))
                }
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }

}