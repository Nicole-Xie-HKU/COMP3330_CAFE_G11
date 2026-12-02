package com.group11.cafe.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.group11.cafe.data.model.AttendanceRecord
import com.group11.cafe.utils.AttendanceRecordId

class AttendanceRepository {

    private val firestore = FirebaseFirestore.getInstance()

    fun checkIn(
        eventId: String,
        sessionId: String,
        participantId: String,
        checkedInBy: String = "",
        onSuccess: (String, Boolean) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val recordId = AttendanceRecordId.create(
            eventId,
            sessionId,
            participantId
        )

        val attendanceRef = firestore
            .collection("attendance")
            .document(recordId)

        firestore.runTransaction { transaction ->

            val member = transaction.get(firestore.collection("eventMembers").document("${eventId}_${participantId}"))
            val participantName = member.getString("name") ?: throw IllegalStateException("Not registered for this event")
            val existingRecord = transaction.get(attendanceRef)

            if (existingRecord.exists()) {
                participantName to false
            } else {
                val attendance = hashMapOf(
                    "id" to recordId,
                    "eventId" to eventId,
                    "sessionId" to sessionId,
                    "participantId" to participantId,
                    "participantName" to participantName,
                    "checkedInBy" to checkedInBy,
                    "checkedInAt" to FieldValue.serverTimestamp()
                )

                transaction.set(attendanceRef, attendance)
                participantName to true
            }

        }.addOnSuccessListener { (name, isNew) ->
            onSuccess(name, isNew)
        }.addOnFailureListener { exception ->
            onFailure(exception)
        }
    }

    fun listenForSession(
        eventId: String,
        sessionId: String,
        onChange: (List<AttendanceRecord>) -> Unit,
        onFailure: (Exception) -> Unit
    ): ListenerRegistration {
        return firestore
            .collection("attendance")
            .whereEqualTo("eventId", eventId)
            .whereEqualTo("sessionId", sessionId)
            .addSnapshotListener { documents, error ->
                if (error != null) {
                    onFailure(error)
                } else if (documents != null) {
                    onChange(
                        documents.toObjects(AttendanceRecord::class.java)
                    )
                }
            }
    }

    fun getAttendanceForSession(
        eventId: String,
        sessionId: String,
        onSuccess: (List<AttendanceRecord>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore.collection("attendance")
            .whereEqualTo("eventId", eventId)
            .whereEqualTo("sessionId", sessionId)
            .get()
            .addOnSuccessListener { documents ->
                onSuccess(
                    documents.toObjects(AttendanceRecord::class.java)
                )
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    fun deleteForEvent(
        eventId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore
            .collection("attendance")
            .whereEqualTo("eventId", eventId)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    onSuccess()
                    return@addOnSuccessListener
                }

                val batch = firestore.batch()

                documents.forEach { document ->
                    batch.delete(document.reference)
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { onFailure(it) }
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun getAttendanceForEvent(
        eventId: String,
        onSuccess: (List<AttendanceRecord>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore.collection("attendance")
            .whereEqualTo("eventId", eventId)
            .get()
            .addOnSuccessListener { documents ->
                onSuccess(
                    documents.toObjects(AttendanceRecord::class.java)
                )
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
}
