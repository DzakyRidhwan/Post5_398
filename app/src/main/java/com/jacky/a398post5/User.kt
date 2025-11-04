package com.jacky.a398post5

import androidx.annotation.ColorRes

data class User(
    val name: String,
    @ColorRes
    val avatarColorResId: Int
)