package com.example.rippleeffect

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// a community the nonprofit pre-registered
data class Community(
    val id: String,
    val orgId: String,
    val orgName: String,
    val communityName: String,
    val country: String
)

// talks to Firestore about communities so screens never do directly.
//
// firestore layout:
//   communities/{orgcode_community-name_COUNTRY}   added by the nonprofit admin
//       orgId, orgName, communityName, country
//   users/{uid}                                    written when a login is connected (doc step 6)
//       orgId, communityId, communityName, country
object CommunityRepository {
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    // AVIwater + "Ndiwa Girls Secondary School" + KENYA -> aviwater_ndiwa-girls-secondary-school_KENYA
    fun communityId(companyCode: String, communityName: String, country: Country): String =
        "${slug(companyCode)}_${slug(communityName)}_${country.name}"

    // doc step 5: does this company code have this community in this country?
    // returns null when it doesn't
    suspend fun find(companyCode: String, communityName: String, country: Country): Result<Community?> = runCatching {
        val id = communityId(companyCode, communityName, country)
        val doc = db.collection("communities").document(id).get().await()
        if (!doc.exists()) null
        else Community(
            id = id,
            orgId = doc.getString("orgId") ?: "",
            orgName = doc.getString("orgName") ?: "",
            communityName = doc.getString("communityName") ?: communityName.trim(),
            country = doc.getString("country") ?: country.name
        )
    }

    // doc step 6: connect a signed-in account to its community and nonprofit
    suspend fun link(uid: String, community: Community): Result<Unit> = runCatching {
        db.collection("users").document(uid).set(
            mapOf(
                "orgId" to community.orgId,
                "communityId" to community.id,
                "communityName" to community.communityName,
                "country" to community.country,
                "joinedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // true if this account is already connected to a community
    suspend fun isLinked(uid: String): Result<Boolean> = runCatching {
        db.collection("users").document(uid).get().await().exists()
    }

    // lowercase, letters and numbers only, everything else becomes "-"
    private fun slug(text: String): String =
        text.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
}
