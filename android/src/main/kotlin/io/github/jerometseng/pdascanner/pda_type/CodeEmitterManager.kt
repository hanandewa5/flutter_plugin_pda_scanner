package io.github.jerometseng.pdascanner.pda_type

import android.content.Context
import android.util.Log
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.pda_type.common.CommonConfig
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.jerometseng.pdascanner.pda_type.speedata.SpeedataConfig
import io.github.jerometseng.pdascanner.pda_type.zebra.ZebraConfig
import java.util.Date

/**
 * Scanner manager.
 * @author Zeng Xingshun  2024/01/16
 */
abstract class CodeEmitterManager(private val methodChannel: MethodChannel) {

    companion object {
        // Method channel for Flutter communication
        const val CODE_EMITTER_CHANNEL = "io.github.jerometseng/flutter_plugin_pda_scanner"

        // Flutter method: send scanned barcode data
        const val CODE_EMITTER_METHOD = "sendBarcodeToFlutter"

        // Flutter method: send logs
        const val CODE_LOG_METHOD = "sendLogToFlutter"

        // Check whether PDA supports scanning
        const val IS_PDA_SUPPORTED = "isPDASupported"

        // Get system version
        const val GET_PLATFORM_VERSION = "getPlatformVersion"

        // Get device model
        const val GET_PDA_MODEL = "getPDAModel"

        // Initialize scanner
        const val INIT_SCANNER = "initScanner"

        // Custom broadcast initialization
        const val INIT_SCANNER_CUSTOM = "initScannerCustom"

        // Manual close
        const val CLOSE_SCANNER = "closeScanner"

        // Navigate to system home without exiting app
        const val NAVIGATE_TO_SYSTEM_HOME = "navigateToSystemHome"

        // Error alert sound
        const val ERROR_SOUND = "errorSound"

        // Log tag
        const val LOG_TAG = "PDA_SCANNER#"

        /**
         * Initialize scanner manager.
         * If the model matches, load dedicated config; otherwise use common broadcast config.
         * @author Zeng Xingshun  2024/08/22
         */
        fun initCodeEmitterManager(
            context: Context,
            methodChannel: MethodChannel,
        ): CodeEmitterManager {
            // Initialize scanner
            return if (DeviceDetect.isSpeedataDevice()) {
                // Speedata scanner
                SpeedataConfig(context, methodChannel)
            } else if (DeviceDetect.isZebraDevice()) {
                // Zebra scanner
                ZebraConfig(context, methodChannel)
            }else {
                // Common scanner configuration
                CommonConfig(context,methodChannel)
            }
        }


        /**
         * Whether PDA scanning is supported.
         * @author Zeng Xingshun  2024/01/16
         */
        fun isPDASupported(): Boolean {
            return DeviceDetect.isThisDeviceSupported()
        }
    }

    // Open scanner (initial call)
    abstract fun open()

    // Temporarily close (e.g., app in background)
    abstract fun detach()

    // Re-open (e.g., app resumed)
    abstract fun reConnect()

    // Close scanner and release resources
    abstract fun close()

    fun logInfo(infoMessage: String) {
        log("info", infoMessage)
    }

    fun logError(infoMessage: String) {
        log("error", infoMessage)
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun log(logType: String, infoMessage: String) {
        GlobalScope.launch {
            withContext(Dispatchers.Main){
                sendLogMessage("${logType}###&&&***${Date().time}###&&&***$infoMessage")
            }
        }
        if(logType=="info"){
            Log.i(LOG_TAG,infoMessage)
        }else{
            Log.e(LOG_TAG,infoMessage)
        }
    }

    // Send initialization logs to Flutter
    private fun sendLogMessage(logDesc: String) {
        methodChannel.invokeMethod(CODE_LOG_METHOD, logDesc)
    }

}