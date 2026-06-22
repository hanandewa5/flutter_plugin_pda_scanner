package io.github.jerometseng.pdascanner.pda_type.common

import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.core.ActionContainer.Companion.broadCastActionAndDataLabelMap
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager

/**
 * Common broadcast configuration.
 * @author: Zeng Xingshun
 */
class CommonConfig(
    // Context
    private val context: Context,
    // Method channel for Flutter communication
    private val methodChannel: MethodChannel
) : CodeEmitterManager(methodChannel) {

    private val logTag = "COMMON"

    private var broadcastReceiver: BroadcastReceiver? = null

    override fun open() {
        try {
            if (this.broadcastReceiver == null) {
                val intentFilter = IntentFilter()
                broadCastActionAndDataLabelMap.keys.forEach {
                    intentFilter.addAction(it)
                }
                this.broadcastReceiver = CommonBroadcastReceiver(methodChannel)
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
                logInfo("${logTag}: common broadcasts loaded...")
            }
        } catch (ex: Exception) {
            logError("${logTag}: failed to initialize common broadcasts: ${ex}")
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
            logInfo("${logTag}: common broadcasts removed...")
        }
    }

}