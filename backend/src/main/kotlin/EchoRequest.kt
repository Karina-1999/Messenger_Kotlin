package com.example

import kotlinx.serialization.Serializable

@Serializable
data class EchoRequest (
    val message: String
)