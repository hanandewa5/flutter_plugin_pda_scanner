package io.github.jerometseng.pdascanner.pda_type.custom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.core.BroadcastTag
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager
import io.github.jerometseng.pdascanner.util.DataUtil

/**
 * Custom scanner configuration (broadcast).
 * @author Zeng Xingshun
 */
class CustomConfig(
    // Broadcast action
    private val action: String,
    // Data label
    private val label: String,
    // Context
    private val context: Context,
    // Method channel for Flutter communication
    private val methodChannel: MethodChannel,
    // Data type
    private val dataType: DataUtil.IntentDataType = DataUtil.IntentDataType.STRING
) : CodeEmitterManager(methodChannel) {

    private val logTag = "CUSTOM"

    private var broadcastReceiver: BroadcastReceiver? = null

    override fun open() {
        try {
            this.close()
            val intentFilter = IntentFilter()
            intentFilter.addAction(action)
            this.broadcastReceiver =
                CustomBroadcastReceiver(listOf(BroadcastTag(label,dataType)), methodChannel)

            // Mark whether registration succeeds
            var registerSuccess = false
            // Register broadcast this way on Android 13+
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.registerReceiver(
                        this.broadcastReceiver, intentFilter,
                        Context.RECEIVER_EXPORTED
                    )
                    registerSuccess = true
                }
            } catch (ignored: Exception) {
            }
            // Fallback registration for Android 12 and below
            if(!registerSuccess){
                context.registerReceiver(
                    this.broadcastReceiver, intentFilter
                )
            }
            logInfo("${logTag}: scan broadcast registered: [$action]\tlabel: [$label]\ttype: ${dataType.name}")
        } catch (ex: Exception) {
            logError("${logTag}: device initialization failed: ${ex}")
        }
    }

    override fun detach() {
        this.close()
    }

    override fun reConnect() {
        this.open()
    }

    override fun close() {
        if (this.broadcastReceiver != null) {
            context.unregisterReceiver(this.broadcastReceiver)
            this.broadcastReceiver = null
            logInfo("${logTag}: broadcast removed...[$action]")
        }
    }
}