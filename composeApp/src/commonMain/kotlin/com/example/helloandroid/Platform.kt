package com.example.helloandroid

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform