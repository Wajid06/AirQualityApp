package com.example.airquality

import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class NoDataException : Exception("No AQI value in response")

// Turns a technical exception into a message a user can understand
fun Throwable.toUserMessage(): String = when (this) {
    is UnknownHostException, is ConnectException ->
        "No internet connection. Check your network and try again."
    is SocketTimeoutException ->
        "The request timed out. Please try again."
    is NoDataException ->
        "No air quality data is available for this location right now."
    else ->
        "Something went wrong loading air quality. Please try again."
}