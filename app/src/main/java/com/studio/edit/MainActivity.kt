package com.studio.edit

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.webkit.*
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var wv: WebView
    private var cb: ValueCallback<Array<Uri>>? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        wv = WebView(this); setContentView(wv)
        wv.settings.apply {
            javaScriptEnabled = true; domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false; allowFileAccess = true
        }
        wv.addJavascriptInterface(object {
            @JavascriptInterface
            fun save(name: String, mime: String, b64: String) {
                val video = mime.startsWith("video")
                val v = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, if (video) "Movies/StudioEdit" else "Pictures/StudioEdit")
                }
                val col = if (video) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                val u = contentResolver.insert(col, v)
                u?.let { contentResolver.openOutputStream(it)?.use { o -> o.write(Base64.decode(b64, Base64.DEFAULT)) } }
                runOnUiThread { Toast.makeText(this@MainActivity, "Tersimpan di galeri", Toast.LENGTH_SHORT).show() }
            }
        }, "AndroidSave")
        wv.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(w: WebView, c: ValueCallback<Array<Uri>>, p: FileChooserParams): Boolean {
                cb?.onReceiveValue(null); cb = c
                startActivityForResult(p.createIntent(), 1); return true
            }
        }
        wv.loadUrl("file:///android_asset/index.html")
    }

    override fun onActivityResult(r: Int, c: Int, d: Intent?) {
        if (r == 1) { cb?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c, d)); cb = null }
    }
}
