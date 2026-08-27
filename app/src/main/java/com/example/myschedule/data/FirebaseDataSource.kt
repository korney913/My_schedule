package com.example.myschedule.data

import android.util.Log
import com.example.myschedule.data.local.entity.EventEntity
import com.example.myschedule.data.local.entity.TemplateEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "FirebaseDataSource"
private const val USERS_COLLECTION = "users"
private const val EVENTS_COLLECTION = "events"
private const val TEMPLATES_COLLECTION = "templates"

@Singleton
class FirebaseDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val currentUserId: String?
        get() = auth.currentUser?.uid

    private fun userEventsCollection(uid: String) =
        firestore.collection(USERS_COLLECTION).document(uid).collection(EVENTS_COLLECTION)

    private fun userTemplatesCollection(uid: String) =
        firestore.collection(USERS_COLLECTION).document(uid).collection(TEMPLATES_COLLECTION)

    suspend fun saveEvent(entity: EventEntity) {
        val uid = currentUserId ?: return
        userEventsCollection(uid)
            .document(entity.id)
            .set(entity.toFirebaseMap())
            .await()
    }

    suspend fun deleteEvent(eventId: String) {
        val uid = currentUserId ?: return
        userEventsCollection(uid)
            .document(eventId)
            .delete()
            .await()
    }

    suspend fun getFutureEvents(fromDate: LocalDate): List<EventEntity> {
        val uid = currentUserId ?: return emptyList()

        val snapshot = userEventsCollection(uid)
            .where(
                Filter.or(
                    Filter.greaterThanOrEqualTo("date", fromDate.toString()),
                    Filter.equalTo("date", null)
                )
            )
            .get()
            .await()

        return snapshot.documents.map { it.toEventEntity() }
    }

    suspend fun saveTemplate(entity: TemplateEntity) {
        val uid = currentUserId ?: return
        userTemplatesCollection(uid)
            .document(entity.id)
            .set(entity.toFirebaseMap())
            .await()
    }

    suspend fun deleteTemplate(templateId: String) {
        val uid = currentUserId ?: return
        userTemplatesCollection(uid)
            .document(templateId)
            .delete()
            .await()
    }

    suspend fun getTemplates(): List<TemplateEntity> {
        val uid = currentUserId ?: return emptyList()
        val snapshot = userTemplatesCollection(uid)
            .get()
            .await()

        return snapshot.documents.map { doc -> doc.toTemplateEntity() }
    }
}