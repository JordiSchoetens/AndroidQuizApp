package com.example.project_app_dev

import com.squareup.moshi.Json

data class ApiResponse(
    @Json(name="response_code") val errorCode: Int,
    val results: List<Question>
)
