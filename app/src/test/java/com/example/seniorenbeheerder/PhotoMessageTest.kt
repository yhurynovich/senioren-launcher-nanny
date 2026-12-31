package com.example.seniorenbeheerder

import com.example.seniorenbeheerder.telegram.NannyTelegram
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PhotoMessageTest {
    /** inputMessagePhoto photo:inputPhoto; inputPhoto photo:InputFile. Anything else: "InputFile is not specified". */
    @Test fun aPhotoIsSentAsTdlibWantsIt() {
        val message = NannyTelegram.photoMessage("/a.jpg", 1024, 768, "#CONTACT_FOTO 12")
        val photo = message.getJSONObject("photo")
        assertEquals("inputPhoto", photo.getString("@type"))
        assertEquals(1024, photo.getInt("width"))
        assertEquals("inputFileLocal", photo.getJSONObject("photo").getString("@type"))
        assertEquals("/a.jpg", photo.getJSONObject("photo").getString("path"))
        assertEquals("#CONTACT_FOTO 12", message.getJSONObject("caption").getString("text"))
    }
}
