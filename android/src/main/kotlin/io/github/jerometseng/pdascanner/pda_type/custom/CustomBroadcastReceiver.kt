package io.github.jerometseng.pdascanner.pda_type.custom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.core.BroadcastTag
import io.github.jerometseng.pdascanner.util.DataUtil

/**
 * Custom broadcast receiver.
 * @author Zeng Xingshun
 */
class CustomBroadcastReceiver(
    private val tags: List<BroadcastTag>,
    private val methodChannel: MethodChannel,
) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        // Read and forward data
        DataUtil.sendDataFromIntent(intent, tags,methodChannel)
    }

}