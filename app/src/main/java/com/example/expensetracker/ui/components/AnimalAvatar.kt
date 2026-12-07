package com.example.expensetracker.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.expensetracker.R

@Composable
fun AnimalAvatar(
    avatarId: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (avatarId.lowercase()) {
        "dog", "shiba" -> R.drawable.dog
        "cat" -> R.drawable.cat
        "fox" -> R.drawable.fox
        "pig" -> R.drawable.pig
        "panda" -> R.drawable.panda
        "red_panda", "redpanda" -> R.drawable.red_panda
        "skunk" -> R.drawable.skunk
        "squirrel" -> R.drawable.squirrel
        else -> R.drawable.dog
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = avatarId,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
