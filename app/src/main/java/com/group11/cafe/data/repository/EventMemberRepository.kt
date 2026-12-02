package com.group11.cafe.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.model.UserRole
import com.group11.cafe.utils.EventCodes

class EventMemberRepository {
    private val db = FirebaseFirestore.getInstance()
    private val members = db.collection("eventMembers")
    private val codes = db.collection("eventCodes")

    fun listenMine(uid: String, changed: (List<EventMember>) -> Unit, failed: (Exception) -> Unit) =
        listen(members.whereEqualTo("userId", uid), changed, failed)

    fun listenRoster(eventId: String, participantsOnly: Boolean,
                     changed: (List<EventMember>) -> Unit, failed: (Exception) -> Unit): ListenerRegistration {
        val query = members.whereEqualTo("eventId", eventId)
        return listen(if (participantsOnly) query.whereEqualTo("role", UserRole.PARTICIPANT) else query, changed, failed)
    }

    private fun listen(query: Query, changed: (List<EventMember>) -> Unit, failed: (Exception) -> Unit) =
        query.addSnapshotListener { docs, error ->
            if (error != null) failed(error)
            else if (docs != null) changed(docs.toObjects(EventMember::class.java))
        }

    fun listenCodes(eventId: String, changed: (Map<String, String>) -> Unit, failed: (Exception) -> Unit) =
        codes.whereEqualTo("eventId", eventId).addSnapshotListener { docs, error ->
            if (error != null) failed(error)
            else if (docs != null) changed(docs.associate { it.getString("role").orEmpty() to it.id })
        }

    fun joinWithCode(input: String, name: String, joined: (String) -> Unit, failed: (Exception) -> Unit) {
        val code = input.trim().uppercase()
        if (!EventCodes.valid(code)) {
            failed(Exception("Enter a valid six-character event code."))
            return
        }
        codes.document(code).get().addOnSuccessListener { doc ->
            val eventId = doc.getString("eventId")
            val role = doc.getString("role")
            if (eventId == null || role == null) failed(Exception("Event code not found."))
            else join(eventId, name, role, code, { joined(eventId) }, failed)
        }.addOnFailureListener(failed)
    }

    fun join(eventId: String, name: String, role: String, code: String,
             done: () -> Unit, failed: (Exception) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null || name.isBlank()) {
            failed(Exception("Enter your display name."))
            return
        }
        if (user.isAnonymous && role != UserRole.PARTICIPANT) {
            failed(Exception("Create an account to join as crew"))
            return
        }
        val member = EventMember(eventId, user.uid, name.trim(), role, code = code, joinedAt = System.currentTimeMillis())
        val ref = members.document("${eventId}_${user.uid}")
        db.runTransaction { tx ->
            val existing = tx.get(ref)
            val existingRole = existing.getString("role")
            if (!existing.exists()) {
                tx.set(ref, member)
            } else if (existingRole != role) {
                throw IllegalStateException("You already belong to this event as $existingRole.")
            }
        }.addOnSuccessListener { done() }.addOnFailureListener(failed)
    }

    fun updateRole(member: EventMember, role: String, failed: (Exception) -> Unit) {
        members.document("${member.eventId}_${member.userId}").update("role", role).addOnFailureListener {
            // The rules only let people with an account be crew or organizers.
            if (role != UserRole.PARTICIPANT) failed(Exception("Couldn't make ${member.name} $role. Guests need an account to be crew or an organizer."))
            else failed(it)
        }
    }

    fun updateTeam(member: EventMember, team: String, failed: (Exception) -> Unit) {
        members.document("${member.eventId}_${member.userId}").update("teamName", team.trim()).addOnFailureListener(failed)
    }

    fun remove(member: EventMember, done: () -> Unit, failed: (Exception) -> Unit) {
        members.document("${member.eventId}_${member.userId}").delete()
            .addOnSuccessListener { done() }.addOnFailureListener(failed)
    }
}
