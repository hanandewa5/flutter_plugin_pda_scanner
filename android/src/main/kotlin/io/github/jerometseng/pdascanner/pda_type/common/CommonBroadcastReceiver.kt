package io.github.jerometseng.pdascanner.pda_type.common

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.core.ActionContainer.Companion.broadCastActionAndDataLabelMap
import io.github.jerometseng.pdascanner.util.DataUtil

/**
 * Common broadcast receiver.
 * @author Zeng Xingshun
 */
class CommonBroadcastReceiver(
    private val methodChannel: MethodChannel
) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent != null) {
            // Send parsed data
            DataUtil.sendDataFromIntent(
                intent,
                broadCastActionAndDataLabelMap[intent.action],
                methodChannel
            )
        }
    }
}