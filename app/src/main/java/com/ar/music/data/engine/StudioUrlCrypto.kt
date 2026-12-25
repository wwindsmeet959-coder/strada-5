package com.ar.music.data.engine

import android.util.Base64
import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

internal object StudioUrlCrypto {
    private const val KEY = "38346591"

    fun decrypt(value: String): String {
        val v = value.trim()
        if (v.isEmpty()) return ""
        if (v.startsWith("https://", ignoreCase = true)) return v
        if (v.startsWith("http://", ignoreCase = true)) return "https://" + v.removePrefix("http://")
        return runCatching {
            val key = SecretKeySpec(KEY.toByteArray(StandardCharsets.UTF_8), "DES")
            val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, key)
            val plain = cipher.doFinal(Base64.decode(v, Base64.DEFAULT))
            String(plain, StandardCharsets.UTF_8).trim().replaceFirst("http://", "https://")
        }.getOrDefault("")
    }
}
