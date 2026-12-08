package com.example.svecs.view

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.svecs.R
import kotlin.io.encoding.Base64

@Composable
fun Base64ImageViewer(
    modifier : Modifier = Modifier,
    imageBytes : String?,
    colorFilter : ColorFilter? = null,
    contentScale: ContentScale = ContentScale.Fit
) {
    // Declares and initialises local variable(s)
    var imageBytesArray : ByteArray?
    var imageBitmap : ImageBitmap? = remember {null}    // Sometimes need assignments >:-(

    // Defines local variables
    var rendering by remember { mutableStateOf(false) }

    // Errors
    var failed : Boolean by remember { mutableStateOf(false) }

    /*
    * Note:
    * - Dispatchers.Default -> For parsing JSON
    * - Dispatchers.IO -> For Network and disk operations
    * - Dispatchers.Main -> Calling suspend functions
    * */

    // Defines the following asynchronous function(s)
    // Renders images at the background to avoid lagging at the UI threads.
    //suspend fun loadImage() {
    //fun loadImage() {
    if(imageBytes != null) {
        rendering = true
        //withContext(Dispatchers.Default) {
        // Decodes the image that is encoded in Base64 format, to bytes array.
        try {
            imageBytesArray = Base64.decode(imageBytes)
            // Gets the product's image by decoding the image's byte array
            imageBitmap =
                BitmapFactory.decodeByteArray(imageBytesArray, 0, imageBytesArray.size)
                    .asImageBitmap()
        } catch (e: Exception) {
            // if the imageBitmap cannot be decoded from the byte array
            failed = true
        }
        //}
        rendering = false
    }
    //}

    // Checks whether there is a photo for the product
    when {
        rendering -> Box(
            modifier = modifier
                //.padding(64.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
        imageBitmap != null ->
            Image(
                modifier = modifier,
                bitmap = imageBitmap,
                contentDescription = "Promotions",
                colorFilter = colorFilter,
                contentScale = contentScale
            )
        else ->
            // Displays a fallback image if the image cannot be decoded
            // Displays the generic image
            Image(
                modifier = modifier,
                painter = if(failed) painterResource(R.drawable.corrupted_photo) else painterResource(R.drawable.no_photo),
                contentDescription = "Promotions",
                colorFilter = colorFilter,
                contentScale = contentScale
            )
    }

    // Renders the image for the first time
    //LaunchedEffect(Unit) {
        //loadImage()
    //}
}