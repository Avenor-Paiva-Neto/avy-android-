package io.avy.infra.firebase.firestore

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Raiz dos dados do produtor logado: users/{uid}. */
class FirestoreUser @Inject constructor(
    private val auth: FirebaseAuth,
    val db: FirebaseFirestore
) {
    fun root(): DocumentReference {
        val uid = checkNotNull(auth.currentUser?.uid) { "Sessão não encontrada" }
        return db.collection("users").document(uid)
    }
}

/** Ouve uma consulta em tempo real, inclusive sem internet (cache local). */
fun <T : Any> Query.observe(type: Class<T>): Flow<List<T>> = callbackFlow {
    val listener = addSnapshotListener { snapshot, error ->
        if (error != null) close(error)
        else trySend(snapshot?.documents?.mapNotNull { it.toObject(type) }.orEmpty())
    }
    awaitClose { listener.remove() }
}
