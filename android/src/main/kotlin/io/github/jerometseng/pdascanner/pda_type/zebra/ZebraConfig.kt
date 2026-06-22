package io.github.jerometseng.pdascanner.pda_type.zebra

import android.content.Context
import androidx.annotation.Keep
import com.symbol.emdk.EMDKManager
import com.symbol.emdk.EMDKResults
import com.symbol.emdk.barcode.BarcodeManager
import com.symbol.emdk.barcode.BarcodeManager.ConnectionState
import com.symbol.emdk.barcode.BarcodeManager.ScannerConnectionListener
import com.symbol.emdk.barcode.ScanDataCollection
import com.symbol.emdk.barcode.ScanDataCollection.ScanData
import com.symbol.emdk.barcode.Scanner
import com.symbol.emdk.barcode.ScannerException
import com.symbol.emdk.barcode.ScannerInfo
import com.symbol.emdk.barcode.ScannerResults
import com.symbol.emdk.barcode.StatusData
import io.flutter.plugin.common.MethodChannel
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager

/**
 * Keep this class during Gradle packaging/proguard shrinking.
 */
@Keep
class ZebraConfig (
    private val context: Context,
    private val methodChannel: MethodChannel
): CodeEmitterManager(methodChannel),
    EMDKManager.EMDKListener,
    Scanner.DataListener,
    Scanner.StatusListener,
    ScannerConnectionListener {


    private val logTag = "ZEBRA"

    // EMDK manager
    private var emdkManager: EMDKManager? = null

    // Barcode manager
    private var barcodeManager: BarcodeManager? = null

    // Scanner
    private var scanner: Scanner? = null

    // -- Overrides from CodeEmitterManager --
    override fun open() {
        try {
            val emdkResults = EMDKManager.getEMDKManager(context, this)
            if (emdkResults.statusCode == EMDKResults.STATUS_CODE.SUCCESS) {
                logInfo("${logTag}: EMDK instance acquired successfully")
            }else{
                logError("${logTag}: failed to acquire EMDK instance")
            }
        } catch (ex: Exception) {
            logError("${logTag}: error acquiring EMDK instance: $ex")
        }
    }

    // =======================

    // -- EMDK open callback --
    override fun onOpened(emdk: EMDKManager?) {
        try {
            this.emdkManager = emdk
            this.barcodeManager =
                emdkManager?.getInstance(EMDKManager.FEATURE_TYPE.BARCODE) as BarcodeManager
            if(this.barcodeManager != null){
                this.barcodeManager?.addConnectionListener(this)
                logInfo("ZEBRA: barcodeManager connection listener added (EMDK opened)")
                this.startScan()
            }
        } catch (ex: Exception) {
            logError("${logTag}：EMDKListener.onOpened: $ex")
        }

    }

    override fun detach() {
        this.close()
    }

    override fun reConnect() {
        this.open()
    }

    override fun close() {
        this.deInitScanner()
        this.barcodeManager?.removeConnectionListener(this)
        this.barcodeManager = null
        this.emdkManager?.release(EMDKManager.FEATURE_TYPE.BARCODE)
        log("info","$logTag: scan events stopped...")
    }


    override fun onClosed() {
        try {
            this.barcodeManager?.removeConnectionListener(this)
            this.barcodeManager = null
            this.emdkManager?.release(EMDKManager.FEATURE_TYPE.BARCODE)
            this.emdkManager = null
            logInfo("${logTag}: resources released")
        } catch (ex: Exception) {
            logError("${logTag}: error in onClosed: ${ex.message}")
        }
    }
    // =======================

    // -- Overrides from DataListener --
    @OptIn(DelicateCoroutinesApi::class)
    override fun onData(scanDataCollection: ScanDataCollection?) {
        try {
            GlobalScope.launch {
                withContext(Dispatchers.Main){
                    if (scanDataCollection != null && scanDataCollection.result == ScannerResults.SUCCESS) {
                        val scanData: MutableList<ScanData> = scanDataCollection.scanData
                        scanData.forEach {
                            methodChannel.invokeMethod(CODE_EMITTER_METHOD, it.data)
                        }
                    }
                }
            }
        } catch (ex: Exception) {
            logError("onDataError：$ex")
        }
    }

    // -- Overrides from StatusListener --
    override fun onStatus(statusData: StatusData?) {
        try {
            if (statusData != null) {
                when (statusData.state) {
                    StatusData.ScannerStates.IDLE -> {
                        Thread.sleep(100)
                        this.scanner?.read()
                    }
                    else -> {}
                }
            }
        } catch (ex: Exception) {
            logError("onStatusError：$ex")
        }
    }

    // -- Overrides from ScannerConnectionListener --
    override fun onConnectionChange(scannerInfo: ScannerInfo?, connectionState: ConnectionState?) {
        try {
            when(connectionState){
                ConnectionState.CONNECTED -> initScanner()
                ConnectionState.DISCONNECTED -> deInitScanner()
                else -> {}
            }
        } catch (ex: Exception) {
            logError("ScannerConnectionListener.onConnectionChange: $ex")
        }
    }

    // Deinitialize scanner
    private fun deInitScanner(){
        try {
            scanner?.cancelRead()
            scanner?.disable()
        }catch (e:Exception){
            logError("ZEBRA: deInitScanner 01: ${e.message}")
        }
        try{
            scanner?.removeDataListener(this)
            scanner?.removeStatusListener(this)
        }catch (e:Exception){
            logError("ZEBRA: deInitScanner 02: ${e.message}")
        }
        try{
            scanner?.release()
        }catch (e:Exception){
            logError("ZEBRA: deInitScanner 03: ${e.message}")
        }
        scanner = null
    }

    // Start scanning
    private fun startScan() {
        try{
            if (this.scanner == null) {
                initScanner()
            }
        }catch (e:Exception){
            logError("startScan: ${e}")
        }
    }

    // Initialize scanner
    private fun initScanner(){
        try {
            if(scanner == null){
                scanner = barcodeManager?.getDevice(BarcodeManager.DeviceIdentifier.DEFAULT)
                if(scanner == null){
                    logInfo("Failed to get scanner device")
                }else{
                    logInfo("Scanner device acquired")
                }
                if(scanner != null){
                    scanner?.addDataListener(this)
                    scanner?.addStatusListener(this)
                    try{
                        scanner?.enable()
                        logInfo("ZEBRA: data and status listeners added successfully")
                    }catch (e:ScannerException){
                        logError("ZEBRA: initScanner ${e.message}")
                    }
                }
            }
        }catch (e:Exception){
            logError("initScanner: $e")
        }
    }
}