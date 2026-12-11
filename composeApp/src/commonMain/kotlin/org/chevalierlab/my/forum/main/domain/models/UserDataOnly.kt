package org.chevalierlab.my.forum.main.domain.models

data class UserDataOnly(
    val fullName: String,
    val nim: String,
    val email: String,
    val major: String,
    val faculty: String,
    val division: Int,
    val divisionName: String = "",
)