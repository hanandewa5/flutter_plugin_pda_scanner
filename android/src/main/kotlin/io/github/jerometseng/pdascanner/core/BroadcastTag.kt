package io.github.jerometseng.pdascanner.core

import io.github.jerometseng.pdascanner.util.DataUtil

/**
 * Broadcast data label entity.
 * @author Zeng Xingshun
 */
class BroadcastTag(
    val label :String,
    val dataType: DataUtil.IntentDataType = DataUtil.IntentDataType.STRING
)