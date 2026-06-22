package io.github.jerometseng.pdascanner.pda_type.zebra

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.annotation.Keep
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager
import io.github.jerometseng.pdascanner.util.DataUtil

/**
 * Zebra scanner configuration backed by DataWedge.
 */
@Keep
class ZebraConfig(
    private val context: Context,
    private val methodChannel: MethodChannel
): CodeEmitterManager(methodChannel) {

    companion object {
        private const val DATAWEDGE_SEND_ACTION = "com.symbol.datawedge.api.ACTION"
        private const val DATAWEDGE_RETURN_ACTION = "com.symbol.datawedge.api.RESULT_ACTION"
        private const val DATAWEDGE_RETURN_CATEGORY = "android.intent.category.DEFAULT"
        private const val DATAWEDGE_EXTRA_SEND_RESULT = "SEND_RESULT"
        private const val DATAWEDGE_SCAN_EXTRA_DATA_STRING = "com.symbol.datawedge.data_string"
        private const val DATAWEDGE_SEND_CREATE_PROFILE = "com.symbol.datawedge.api.CREATE_PROFILE"
        private const val DATAWEDGE_SEND_SET_CONFIG = "com.symbol.datawedge.api.SET_CONFIG"
        private const val PROFILE_INTENT_ACTION_SUFFIX = ".SCAN"
        private const val PROFILE_INTENT_BROADCAST = "2"
    }

    private val logTag = "ZEBRA"
    private val profileIntentAction = "${context.packageName}$PROFILE_INTENT_ACTION_SUFFIX"

    private var dataWedgeReceiver: BroadcastReceiver? = null

    override fun open() {
        try {
            createDataWedgeProfile(resolveProfileName())
            registerDataWedgeReceiver()
            logInfo("$logTag: DataWedge profile loaded")
        } catch (ex: Exception) {
            logError("$logTag: failed to initialize DataWedge: $ex")
        }
    }

    override fun detach() {
        this.close()
    }

    override fun reConnect() {
        this.open()
    }

    override fun close() {
        unregisterDataWedgeReceiver()
        log("info", "$logTag: DataWedge scanner stopped")
    }

    private fun registerDataWedgeReceiver() {
        if (dataWedgeReceiver != null) {
            return
        }
        dataWedgeReceiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (intent?.action == profileIntentAction) {
                    val barcode = intent.getStringExtra(DATAWEDGE_SCAN_EXTRA_DATA_STRING)
                    if (!barcode.isNullOrBlank()) {
                        methodChannel.invokeMethod(CODE_EMITTER_METHOD, barcode)
                    }
                }
            }
        }

        val intentFilter = IntentFilter().apply {
            addAction(profileIntentAction)
            addAction(DATAWEDGE_RETURN_ACTION)
            addCategory(DATAWEDGE_RETURN_CATEGORY)
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(dataWedgeReceiver, intentFilter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(dataWedgeReceiver, intentFilter)
        }
    }

    private fun unregisterDataWedgeReceiver() {
        val receiver = dataWedgeReceiver ?: return
        try {
            context.unregisterReceiver(receiver)
        } catch (_: Exception) {
        } finally {
            dataWedgeReceiver = null
        }
    }

    private fun createDataWedgeProfile(profileName: String) {
        sendCommandString(DATAWEDGE_SEND_CREATE_PROFILE, profileName)

        fun baseProfileConfig(): android.os.Bundle = android.os.Bundle().apply {
            putString("PROFILE_NAME", profileName)
            putString("PROFILE_ENABLED", "true")
            putString("CONFIG_MODE", "UPDATE")
            putParcelableArray(
                "APP_LIST",
                arrayOf(
                    android.os.Bundle().apply {
                        putString("PACKAGE_NAME", context.packageName)
                        putStringArray("ACTIVITY_LIST", arrayOf("*"))
                    }
                )
            )
        }

        val barcodeProfileConfig = baseProfileConfig().apply {
            val barcodeConfig = android.os.Bundle().apply {
                putString("PLUGIN_NAME", "BARCODE")
                putString("RESET_CONFIG", "true")
                putBundle("PARAM_LIST", android.os.Bundle())
            }

            putBundle("PLUGIN_CONFIG", barcodeConfig)
        }
        sendCommandBundle(DATAWEDGE_SEND_SET_CONFIG, barcodeProfileConfig)

        val keystrokeProfileConfig = baseProfileConfig().apply {
            val keystrokeConfig = android.os.Bundle().apply {
                putString("PLUGIN_NAME", "KEYSTROKE")
                putString("RESET_CONFIG", "true")
                putBundle(
                    "PARAM_LIST",
                    android.os.Bundle().apply {
                        putString("keystroke_output_enabled", "false")
                    }
                )
            }

            putBundle("PLUGIN_CONFIG", keystrokeConfig)
        }
        sendCommandBundle(DATAWEDGE_SEND_SET_CONFIG, keystrokeProfileConfig)

        val intentProfileConfig = baseProfileConfig().apply {
            val intentConfig = android.os.Bundle().apply {
                putString("PLUGIN_NAME", "INTENT")
                putString("RESET_CONFIG", "true")
                putBundle(
                    "PARAM_LIST",
                    android.os.Bundle().apply {
                        putString("intent_output_enabled", "true")
                        putString("intent_action", profileIntentAction)
                        putString("intent_delivery", PROFILE_INTENT_BROADCAST)
                    }
                )
            }

            putBundle("PLUGIN_CONFIG", intentConfig)
        }
        sendCommandBundle(DATAWEDGE_SEND_SET_CONFIG, intentProfileConfig)
    }

    private fun sendCommandString(command: String, parameter: String, sendResult: Boolean = false) {
        val dwIntent = Intent().apply {
            action = DATAWEDGE_SEND_ACTION
            putExtra(command, parameter)
            if (sendResult) {
                putExtra(DATAWEDGE_EXTRA_SEND_RESULT, "true")
            }
        }
        context.sendBroadcast(dwIntent)
    }

    private fun sendCommandBundle(command: String, parameter: android.os.Bundle) {
        val dwIntent = Intent().apply {
            action = DATAWEDGE_SEND_ACTION
            putExtra(command, parameter)
        }
        context.sendBroadcast(dwIntent)
    }

    private fun resolveProfileName(): String {
        val appName = context.applicationInfo.loadLabel(context.packageManager)?.toString()?.trim()
        return if (appName.isNullOrBlank()) {
            context.packageName
        } else {
            appName
        }
    }
}