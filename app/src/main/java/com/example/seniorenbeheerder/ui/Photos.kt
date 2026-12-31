package com.example.seniorenbeheerder.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.example.seniorenbeheerder.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/** A small copy of a picture, ready to be shown or sent. */
class SmallPhoto(val file: File, val width: Int, val height: Int)

object Photos {
    /** Seniors' photos: named after the moment they were chosen. */
    fun newSeniorPhoto(c: Context) = File(File(c.noBackupFilesDir, "photos").apply { mkdirs() }, "${System.currentTimeMillis()}.jpg")
    /** On its way to the senior's phone. */
    fun toSend(c: Context) = File(File(c.cacheDir, "to_send").apply { listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 3_600_000 }?.forEach { it.delete() }; mkdirs() }, "${System.currentTimeMillis()}.jpg")

    /** The right way up, at most [longest] pixels. Null when it isn't a picture. */
    fun shrink(c: Context, from: Uri, to: File, longest: Int): SmallPhoto? = try {
        val big = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) ImageDecoder.decodeBitmap(ImageDecoder.createSource(c.contentResolver, from)) { d, info, _ ->
            d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val scale = longest.toFloat() / max(info.size.width, info.size.height)
            if (scale < 1) d.setTargetSize((info.size.width * scale).roundToInt().coerceAtLeast(1), (info.size.height * scale).roundToInt().coerceAtLeast(1))
        } else c.contentResolver.openInputStream(from)!!.use { BitmapFactory.decodeStream(it) }!!
        val scale = longest.toFloat() / max(big.width, big.height)
        val small = if (scale < 1) Bitmap.createScaledBitmap(big, (big.width * scale).roundToInt().coerceAtLeast(1), (big.height * scale).roundToInt().coerceAtLeast(1), true) else big
        to.outputStream().use { small.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        SmallPhoto(to, small.width, small.height)
    } catch (e: Exception) { Log.w("Photos", "not a picture", e); null }
}

/** Opens Android's own photo picker (it needs no permission) and gives a small copy. */
@Composable
fun rememberPhotoPicker(longest: Int, file: (Context) -> File, onPicked: (SmallPhoto) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val photo = withContext(Dispatchers.IO) { Photos.shrink(context, uri, file(context), longest) }
            if (photo != null) onPicked(photo) else Toast.makeText(context, R.string.photo_not_read, Toast.LENGTH_LONG).show()
        }
    }
    return { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
}

/** The photo in a circle, or the first letter of the name. */
@Composable
fun PersonPhoto(name: String, photo: String?, size: Dp) {
    val picture by produceState<ImageBitmap?>(null, photo) {
        value = photo?.let { withContext(Dispatchers.IO) { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
    }
    Box(Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
        val shown = picture
        if (shown != null) Image(shown, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else {
            // As large as the circle asks for, not as the text size does.
            val letter = with(LocalDensity.current) { (size * 0.5f).toSp() }
            Text(name.firstOrNull { it.isLetter() }?.uppercase() ?: "?", color = MaterialTheme.colorScheme.onPrimary, fontSize = letter, lineHeight = letter, fontWeight = FontWeight.Bold)
        }
    }
}
