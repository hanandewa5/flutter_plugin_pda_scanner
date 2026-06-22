package io.github.jerometseng.pdascanner.core

import io.github.jerometseng.pdascanner.util.DataUtil

/**
 * Broadcast container.
 * All broadcast definitions should be registered here.
 * @author Zeng Xingshun
 */
class ActionContainer {
    companion object {
        /**
         * Broadcast action and data-label mapping container.
         * If the device model does not match integrated implementations,
         * this fallback scanning config loads all broadcasts below.
         */
        val broadCastActionAndDataLabelMap = mapOf(
            // ChainWay broadcast
            "com.scanner.broadcast" to listOf(BroadcastTag("data")),
            // Hikvision broadcast
            "com.service.scanner.data" to listOf(BroadcastTag("ScanCode")),
            "android.intent.action.SCANNER_SERVICE" to listOf(
                BroadcastTag("barcode"),
                BroadcastTag("barcode_string"),
                BroadcastTag("data")
            ),
            "android.intent.ACTION_SCAN_OUTPUT" to listOf(
                BroadcastTag("barcode"),
                BroadcastTag("barcode_string"),
                BroadcastTag("data")
            ),
            // Invengo broadcast
            "com.rfid.SCAN" to listOf(
                BroadcastTag(
                    "data",
                    dataType = DataUtil.IntentDataType.BYTE_ARRAY
                )
            ),
            // SEUIC broadcast
            "com.android.scanner.service_settings" to listOf(BroadcastTag("scannerdata")),
            "com.android.server.scannerservice.broadcast" to listOf(BroadcastTag("scannerdata")),
            "barcode_broadcast" to listOf(BroadcastTag("scannerdata")),
            // UROVO broadcast
            "android.intent.ACTION_DECODE_DATA" to listOf(
                BroadcastTag("value"),
                BroadcastTag("barcode_string"),
                BroadcastTag("barcode"),
                BroadcastTag("scannerdata")
            ),
            "android.senraise.scan" to listOf(BroadcastTag("result")),
            // SUNMI broadcast
            "com.sunmi.scanner.ACTION_DATA_CODE_RECEIVED" to listOf(BroadcastTag("data")),
            // NewBland
            "nlscan.action.SCANNER_RESULT" to listOf(
                BroadcastTag("SCAN_BARCODE1"),
                BroadcastTag("android.intent.extra.SCAN_BROADCAST_DATA")
            ),
            // IDATA
            "android.intent.action.SCANRESULT" to listOf(BroadcastTag("value")),
            // MOBYDATA
            "com.android.decodewedge.decode_action" to listOf(BroadcastTag("com.android.decode.intentwedge.barcode_string")),
            // JOYREE
            "android.intent.action.BARCODEDATA" to listOf(BroadcastTag("barcode_result")),
            // N60
            "scan.rcv.message" to listOf(
                BroadcastTag("barcodeData"),
                BroadcastTag("barocode", dataType = DataUtil.IntentDataType.BYTE_ARRAY)
            ),
            // ALPS
            "android.intent.action.RECEIVE_SCANDATA_BROADCAST" to listOf(
                BroadcastTag("SCAN_BARCODE1"),
                BroadcastTag("android.intent.extra.SCAN_BROADCAST_DATA")
            ),
            "com.barcode.sendBroadcast" to listOf(BroadcastTag("BARCODE")),
            // SHINIOW
            "com.android.server.scannerservice.shinow" to listOf(BroadcastTag("scannerdata")),
            // EHSY
            "com.ehsy.warehouse.action.BARCODE_DATA" to listOf(BroadcastTag("data")),
            // Honeywell
            "com.honeywell.decode.intent.action.EDIT_DATA" to listOf(BroadcastTag("data")),
            "com.honeywell.scan.broadcast" to listOf(BroadcastTag("data")),
            // Kaili
            "com.android.receive_scan_action" to listOf(BroadcastTag("data")),
            // ZKC
            "com.zkc.scancode" to listOf(BroadcastTag("code")),
            // blue bird
            "kr.co.bluebird.android.bbapi.action.BARCODE_CALLBACK_DECODING_DATA" to listOf(BroadcastTag("EXTRA_BARCODE_DECODING_DATA", dataType = DataUtil.IntentDataType.BYTE_ARRAY))
        )
    }
}