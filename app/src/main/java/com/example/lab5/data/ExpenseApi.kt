package com.example.lab5.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ExpenseApi {
    @GET("expenses")
    suspend fun getExpenses(): List<ExpenseDto>

    @GET("expenses/{id}")
    suspend fun getExpense(@Path("id") id: String): ExpenseDto

    @POST("expenses")
    suspend fun createExpense(@Body expense: ExpenseDto): ExpenseDto

    @PUT("expenses/{id}")
    suspend fun updateExpense(@Path("id") id: String, @Body expense: ExpenseDto): ExpenseDto

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: String): Response<Unit>
}
