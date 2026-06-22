package io.github.jerometseng.pdascanner.pda_type.chainway

import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import com.rscja.scanner.utility.ScannerUtility
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager

class ChainwayConfig(
    // Context
    private val context: Context,
    // Method channel for Flutter communication
    private val methodChannel: MethodChannel
) : CodeEmitterManager(methodChannel) {
    private val TAG = "CHAINWAY"


    private var scannerUtility: ScannerUtility? = null
    private var barcodeDataReceiver: BroadcastReceiver? = null

    override fun open() {
        try {
            if (this.scannerUtility == null) {
                this.scannerUtility = ScannerUtility.getScannerInerface()
                this.scannerUtility?.setOutputMode(context, 2)
                this.scannerUtility?.setScanResultBroadcast(
                    context,
                    "com.scanner.broadcast",
                    "data"
                )
                this.scannerUtility?.setReleaseScan(context, false)
                this.scannerUtility?.setScanFailureBroadcast(context, true)
                this.scannerUtility?.setScanKey(context, 3, intArrayOf(139, 280))
                this.scannerUtility?.setContinuousScanRFID(context, false)
                this.scannerUtility?.setContinuousScanIntervalTimeRFID(context, 500)
                this.scannerUtility?.enablePlayFailureSound(context, false)
                this.scannerUtility?.enableEnter(context, false)
                this.scannerUtility?.setBarcodeEncodingFormat(context, 1)
                this.scannerUtility?.disableFunction(context, 11)
                this.scannerUtility?.enableFunction(context, 101)
                this.scannerUtility?.open(context)
                val intentFilter = IntentFilter("com.scanner.broadcast")

                this.barcodeDataReceiver = ChainwayBroadcastReceiver(methodChannel)
                // Mark whether registration succeeds
                var registerSuccess = false
                // Register broadcast this way on Android 13+
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.registerReceiver(
                            this.barcodeDataReceiver, intentFilter,
                            Context.RECEIVER_EXPORTED
                        )
                        registerSuccess = true
                    }
                } catch (ignored: Exception) {
                }
                // Fallback registration for Android 12 and below
                if(!registerSuccess){
                    context.registerReceiver(
                        this.barcodeDataReceiver, intentFilter
                    )
                }
                logInfo("${TAG}: scan event broadcast registered...[com.scanner.broadcast]")
            }
        } catch (ex: Exception) {
            logError("${TAG}: error in open, ${ex.message}")
        }
    }

    override fun detach() {
        this.close()
    }

    override fun reConnect() {
        this.open()
    }

    override fun close() {
        this.scannerUtility?.close(context)
        this.scannerUtility = null
        context.unregisterReceiver(barcodeDataReceiver)
        log("info","$TAG: broadcast removed")
    }

}