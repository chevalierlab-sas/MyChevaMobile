package org.chevalierlab.my.forum.main.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.chevalierlab.my.core.network.utils.resolveStorageUrl
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.main.domain.models.UserOnly

@Serializable
data class UserItemWithDataOnly(

    @SerialName("id")
    val id: Int,

    @SerialName("username")
    val name: String,

    @SerialName("full_name")
    val fullName: String = "",

    @SerialName("email")
    val email: String = "",

    @SerialName("nim")
    val nim: String? = null,

    @SerialName("faculty")
    val faculty: String? = null,

    @SerialName("major")
    val major: String? = null,

    @SerialName("profile_url")
    val profileUrl: String? = null,

    @SerialName("role_id")
    val roleId: Int = 0,

    @SerialName("role_name")
    val roleName: String? = null,

    @SerialName("division_id")
    val divisionId: Int? = null,

    @SerialName("division_name")
    val divisionName: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,
)

fun UserItemWithDataOnly.toDomain(): UserOnly {
    return UserOnly(
        id = id,
        name = name,
        profileUrl = resolveStorageUrl(profileUrl),
        data = UserDataOnly(
            fullName = fullName.ifBlank { name },
            nim = nim ?: "",
            email = email,
            major = major ?: "",
            faculty = faculty ?: "",
            division = divisionId ?: 0,
            divisionName = divisionName.orEmpty(),
        )
    )
}
