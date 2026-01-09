package com.charmaser.matterdcldemo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform