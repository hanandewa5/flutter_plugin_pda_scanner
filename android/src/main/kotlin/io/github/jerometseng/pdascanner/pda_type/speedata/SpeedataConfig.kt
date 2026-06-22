package io.github.jerometseng.pdascanner.pda_type.speedata

import android.content.Context
import com.scandecode.ScanDecode
import com.scandecode.inf.ScanInterface.OnScanListener
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager

class SpeedataConfig(
    // Context
    private val context: Context,
    // Method channel for Flutter communication
    private val methodChannel: MethodChannel

) : CodeEmitterManager(methodChannel) {

    private val logTag = "SPEEDATA"

    // Whether scan callbacks are enabled
    var flag: Boolean = false

    // Speedata scanner
    private lateinit var scanCode: ScanDecode

    override fun open() {
        try {
            this.scanCode = ScanDecode(this.context)
            this.scanCode.initService("true")
            this.flag = true
            this.scanCode.getBarCode(object : OnScanListener {
                // Received scan callback
                override fun getBarcode(barcode: String?) {
                    try {
                        if (barcode != null && this@SpeedataConfig.flag) {
                            methodChannel.invokeMethod(CODE_EMITTER_METHOD, barcode)
                        }
                    } catch (ex: Exception) {
                        logError(ex.toString())
                    }
                }

                override fun getBarcodeByte(p0: ByteArray?) {
                }

            })
            logInfo("$logTag: scan listener added...")
        }catch (ex:Exception){
            logError("$logTag: failed to open scanner: $ex")
        }
    }

    override fun detach() {
        this.flag = false
    }

    override fun reConnect() {
        this.flag = true
    }

    override fun close() {
        this.scanCode.stopScan()
        log("info","$logTag: scan events stopped")
    }

}