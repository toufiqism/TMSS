package com.banglatrac.tmss.domain.model

data class User(
    val id: String,
    val name: String,
    val designation: String,
    val email: String
)

data class Session(
    val token: String,
    val user: User
)
