package com.example.mpipcomunication.call.data

import android.util.Log
import com.example.mpipcomunication.call.CallPeer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import org.webrtc.IceCandidate

enum class CallStatus(val value: String) {
    Ringing("ringing"),
    Accepted("accepted"),
    Declined("declined"),
    Busy("busy"),
    Ended("ended"),
}

/** Документ `calls/{id}`. Ревизијата расте при секое повторно поврзување (ICE restart). */
data class CallDocument(
    val id: String,
    val caller: CallPeer,
    val status: CallStatus,
    val createdAtMillis: Long?,
    val offer: String,
    val offerRevision: Long,
    val answer: String?,
    val answerRevision: Long,
    val callerVideo: Boolean,
    val calleeVideo: Boolean,
)

data class RemoteCandidate(val candidate: IceCandidate, val revision: Long)

/** Размена на SDP, ICE кандидати и статус на повикот преку Cloud Firestore. */
class CallSignaling(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {
    private val calls get() = firestore.collection("calls")

    val userId: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    fun newCallId(): String = calls.document().id

    suspend fun createCall(callId: String, callee: CallPeer, offer: String) {
        val myId = checkNotNull(auth.currentUser?.uid) { "Not signed in" }
        val me = firestore.collection("users").document(myId).get().await()
        calls.document(callId).set(
            mapOf(
                "callerId" to myId,
                "callerName" to checkNotNull(me.getString("name")) { "users/$myId has no name" },
                "callerRole" to checkNotNull(me.getString("role")) { "users/$myId has no role" },
                "calleeId" to callee.id,
                "status" to CallStatus.Ringing.value,
                "createdAt" to FieldValue.serverTimestamp(),
                "offer" to offer,
                "offerRevision" to 1L,
                "answer" to null,
                "answerRevision" to 0L,
                "callerVideo" to false,
                "calleeVideo" to false,
            ),
        ).await()
    }

    /** Повици што моментално ми ѕвонат. */
    fun observeIncoming(myId: String): Flow<List<CallDocument>> = callbackFlow {
        val registration = calls
            .whereEqualTo("calleeId", myId)
            .whereEqualTo("status", CallStatus.Ringing.value)
            .addSnapshotListener { snapshot, error ->
                when {
                    error != null -> close(error)
                    // Во кешот може да има стар повик што одамна завршил.
                    snapshot == null || snapshot.metadata.isFromCache -> Unit
                    else -> trySend(snapshot.documents.mapNotNull { it.toCall() })
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeCall(callId: String): Flow<CallDocument> = callbackFlow {
        val registration = calls.document(callId).addSnapshotListener { snapshot, error ->
            if (error != null) close(error) else snapshot?.toCall()?.let { trySend(it) }
        }
        awaitClose { registration.remove() }
    }

    fun observeRemoteCandidates(callId: String, iAmCaller: Boolean): Flow<RemoteCandidate> = callbackFlow {
        val registration = candidates(callId, ofCaller = !iAmCaller).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            snapshot?.documentChanges.orEmpty()
                .filter { it.type == DocumentChange.Type.ADDED }
                .forEach { change ->
                    val doc = change.document
                    trySend(
                        RemoteCandidate(
                            candidate = IceCandidate(
                                doc.getString("sdpMid").orEmpty(),
                                doc.getLong("sdpMLineIndex")?.toInt() ?: 0,
                                doc.getString("candidate").orEmpty(),
                            ),
                            revision = doc.getLong("revision") ?: 1L,
                        ),
                    )
                }
        }
        awaitClose { registration.remove() }
    }

    // Записите подолу намерно не се чекаат: без интернет Firestore ги чува и ги праќа подоцна.

    fun sendCandidate(callId: String, iAmCaller: Boolean, candidate: IceCandidate, revision: Long) {
        candidates(callId, ofCaller = iAmCaller).add(
            mapOf(
                "sdpMid" to candidate.sdpMid.orEmpty(),
                "sdpMLineIndex" to candidate.sdpMLineIndex.toLong(),
                "candidate" to candidate.sdp,
                "revision" to revision,
            ),
        ).addOnFailureListener { Log.w(TAG, "Candidate not sent", it) }
    }

    fun sendOffer(callId: String, sdp: String, revision: Long) =
        update(callId, mapOf("offer" to sdp, "offerRevision" to revision))

    /** Првиот одговор воедно го прифаќа повикот. */
    fun sendAnswer(callId: String, sdp: String, revision: Long) = update(
        callId,
        mapOf(
            "status" to CallStatus.Accepted.value,
            "answer" to sdp,
            "answerRevision" to revision,
        ),
    )

    fun setStatus(callId: String, status: CallStatus) = update(callId, mapOf("status" to status.value))

    fun setVideo(callId: String, iAmCaller: Boolean, on: Boolean) =
        update(callId, mapOf((if (iAmCaller) "callerVideo" else "calleeVideo") to on))

    private fun update(callId: String, fields: Map<String, Any>) {
        calls.document(callId).update(fields)
            .addOnFailureListener { Log.w(TAG, "Call $callId not updated: ${fields.keys}", it) }
    }

    private fun candidates(callId: String, ofCaller: Boolean) =
        calls.document(callId).collection(if (ofCaller) "callerCandidates" else "calleeCandidates")

    private fun DocumentSnapshot.toCall(): CallDocument? {
        return CallDocument(
            id = id,
            caller = CallPeer(
                id = getString("callerId") ?: return null,
                name = getString("callerName") ?: return null,
                role = getString("callerRole").orEmpty(),
            ),
            status = CallStatus.entries.find { it.value == getString("status") } ?: return null,
            createdAtMillis = getTimestamp("createdAt")?.toDate()?.time,
            offer = getString("offer") ?: return null,
            offerRevision = getLong("offerRevision") ?: return null,
            answer = getString("answer"),
            answerRevision = getLong("answerRevision") ?: 0L,
            callerVideo = getBoolean("callerVideo") == true,
            calleeVideo = getBoolean("calleeVideo") == true,
        )
    }

    private companion object {
        const val TAG = "CallSignaling"
    }
}
