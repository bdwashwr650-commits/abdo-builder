package com.example.ringtonesapp

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class RingtoneEntry(
    val id: Int,
    val title: String,
    val category: String,
    val rawResId: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CompleteRingtonesApp()
                }
            }
        }
    }
}

private fun sampleRingtonesList(): List<RingtoneEntry> = listOf(
    RingtoneEntry(1, "نغمة الكلاسيك الذهبية", "مكالمات", R.raw.ringtone_classic),
    RingtoneEntry(2, "نغمة الصفاء الهادئة", "مكالمات وتنبيهات", R.raw.ringtone_calm),
    RingtoneEntry(3, "نبضة سريعة واضحة", "منبهات", R.raw.ringtone_pulse)
)

private fun hasWriteSettingsPermission(context: Context): Boolean =
    Settings.System.canWrite(context)

private fun requestWriteSettingsPermission(context: Context) {
    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

private fun saveRawAudioToMediaStore(
    context: Context,
    rawResId: Int,
    fileName: String,
    title: String,
    ringtoneType: Int
): Uri? {
    val resolver = context.contentResolver
    val collectionUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    } else {
        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    }

    val values = ContentValues().apply {
        put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Audio.Media.TITLE, title)
        put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg")
        put(MediaStore.Audio.Media.IS_RINGTONE, ringtoneType == RingtoneManager.TYPE_RINGTONE)
        put(MediaStore.Audio.Media.IS_NOTIFICATION, ringtoneType == RingtoneManager.TYPE_NOTIFICATION)
        put(MediaStore.Audio.Media.IS_ALARM, ringtoneType == RingtoneManager.TYPE_ALARM)
        put(MediaStore.Audio.Media.IS_MUSIC, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Audio.Media.RELATIVE_PATH, "Ringtones/")
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }
    }

    val insertedUri = resolver.insert(collectionUri, values) ?: return null

    return try {
        resolver.openOutputStream(insertedUri)?.use { outputStream ->
            context.resources.openRawResource(rawResId).use { inputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val doneValues = ContentValues().apply {
                put(MediaStore.Audio.Media.IS_PENDING, 0)
            }
            resolver.update(insertedUri, doneValues, null, null)
        }
        insertedUri
    } catch (e: Exception) {
        resolver.delete(insertedUri, null, null)
        throw e
    }
}

private fun applySoundAsSystemTone(
    context: Context,
    item: RingtoneEntry,
    ringtoneType: Int,
    typeLabel: String
): Result<String> {
    if (!hasWriteSettingsPermission(context)) {
        return Result.failure(SecurityException("يجب السماح بتعديل إعدادات النظام أولاً"))
    }

    return try {
        val safeFileName = "tone_${item.id}_$ringtoneType.mp3"
        val audioUri = saveRawAudioToMediaStore(
            context = context,
            rawResId = item.rawResId,
            fileName = safeFileName,
            title = item.title,
            ringtoneType = ringtoneType
        ) ?: return Result.failure(IllegalStateException("تعذر حفظ النغمة على الجهاز"))

        RingtoneManager.setActualDefaultRingtoneUri(context, ringtoneType, audioUri)
        Result.success("تم تعيين \"${item.title}\" كـ $typeLabel بنجاح")
    } catch (e: Exception) {
        Result.failure(e)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteRingtonesApp() {
    val context = LocalContext.current
    val itemsList = remember { sampleRingtonesList() }
    var activePlayingId by remember { mutableStateOf<Int?>(null) }
    var playerInstance by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopAudio() {
        playerInstance?.run {
            try {
                if (isPlaying) stop()
            } catch (_: IllegalStateException) {
            }
            release()
        }
        playerInstance = null
        activePlayingId = null
    }

    fun toggleAudio(item: RingtoneEntry) {
        if (activePlayingId == item.id) {
            stopAudio()
            return
        }
        stopAudio()
        val resUri = Uri.parse("android.resource://${context.packageName}/${item.rawResId}")
        val newPlayer = MediaPlayer().apply {
            setDataSource(context, resUri)
            setOnCompletionListener { stopAudio() }
            prepare()
            start()
        }
        playerInstance = newPlayer
        activePlayingId = item.id
    }

    fun assignTone(item: RingtoneEntry, ringtoneType: Int, typeLabel: String) {
        if (!hasWriteSettingsPermission(context)) {
            Toast.makeText(
                context,
                "فعّل صلاحية تعديل إعدادات النظام ثم أعد المحاولة",
                Toast.LENGTH_LONG
            ).show()
            requestWriteSettingsPermission(context)
            return
        }

        applySoundAsSystemTone(context, item, ringtoneType, typeLabel)
            .onSuccess { msg ->
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
            .onFailure { err ->
                Toast.makeText(
                    context,
                    err.message ?: "فشل تعيين النغمة",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    DisposableEffect(Unit) {
        onDispose { stopAudio() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "استوديو النغمات",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(itemsList, key = { it.id }) { item ->
                val isPlayingNow = activePlayingId == item.id
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "التصنيف: ${item.category}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { toggleAudio(item) }) {
                                Text(if (isPlayingNow) "إيقاف" else "تشغيل")
                            }
                            Button(
                                onClick = {
                                    assignTone(
                                        item = item,
                                        ringtoneType = RingtoneManager.TYPE_RINGTONE,
                                        typeLabel = "نغمة رنين"
                                    )
                                }
                            ) {
                                Text("رنين")
                            }
                            OutlinedButton(
                                onClick = {
                                    assignTone(
                                        item = item,
                                        ringtoneType = RingtoneManager.TYPE_NOTIFICATION,
                                        typeLabel = "إشعار"
                                    )
                                }
                            ) {
                                Text("إشعار")
                            }
                            Spacer(modifier = Modifier.weight(1f, fill = false))
                            OutlinedButton(
                                onClick = {
                                    assignTone(
                                        item = item,
                                        ringtoneType = RingtoneManager.TYPE_ALARM,
                                        typeLabel = "منبه"
                                    )
                                }
                            ) {
                                Text("منبه")
                            }
                        }
                    }
                }
            }
        }
    }
}
