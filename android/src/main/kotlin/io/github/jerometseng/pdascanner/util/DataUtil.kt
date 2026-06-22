package io.github.jerometseng.pdascanner.util

import android.content.Intent
import android.util.Log
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.core.BroadcastTag
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.LOG_TAG
import java.nio.charset.Charset

/**
 * Utility class for extracting scanner data.
 * @author Zeng Xingshun
 */
class DataUtil {
    companion object {

        // Lock object
        private val lock = Any()

        // Timestamp of the last emitted barcode
        @Volatile
        private var lastEmitTimeStamp: Long? = 0

        // Content of the last emitted barcode
        @Volatile
        private var lastEmitBarcode: String? = ""


        /**
         * Extract data from intent and send it to Flutter.
         * @author Zeng Xingshun
         */
        fun sendDataFromIntent(
            intent: Intent?,
            broadCastTag: List<BroadcastTag>?,
            methodChannel: MethodChannel
        ) {
            val action = intent?.action ?: "unknown broadcast"
            broadCastTag?.forEach {
                try {
                    var data = if (it.dataType == IntentDataType.BYTE_ARRAY) {
                        val dataByteArray = intent?.getByteArrayExtra(it.label)
                        if (dataByteArray != null && dataByteArray.isNotEmpty()) {
                            String(dataByteArray, Charset.forName("UTF8"))
                        } else ""
                    } else {
                        intent?.extras?.getString(it.label) ?: ""
                    }
                    data = data.trim()
                    if (data.isNotBlank() && isNotConflict(data)) {
                        Log.d(LOG_TAG, "Broadcast triggered: [$action]\tdata: $data")
                        methodChannel.invokeMethod(CodeEmitterManager.CODE_EMITTER_METHOD, data)
                    }
                } catch (ex: Throwable) {
                    Log.e(LOG_TAG, "Error reading data from broadcast [${action}]: $ex")
                }
            }
        }

        /**
         * Multiple actions may trigger at the same time.
         * If the gap between two events is below 200 ms and content is the same,
         * treat it as a duplicate and drop it.
         */
        private fun isNotConflict(data: String?): Boolean {
            synchronized(lock){
                val now = System.currentTimeMillis()
                return if (now - (lastEmitTimeStamp ?: 0) > 200 || (lastEmitBarcode ?: "") != data) {
                    lastEmitBarcode = data
                    lastEmitTimeStamp = now
                    true
                } else {
                    false
                }
            }
        }
    }

    /**
     * Data types supported in intent extras.
     * String and ByteArray.
     */
    enum class IntentDataType {
        STRING, BYTE_ARRAY
    }
}
