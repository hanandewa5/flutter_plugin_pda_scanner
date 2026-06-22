package io.github.jerometseng.pdascanner

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.util.Log
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodChannel
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.CLOSE_SCANNER
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.CODE_EMITTER_CHANNEL
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.ERROR_SOUND
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.GET_PDA_MODEL
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.GET_PLATFORM_VERSION
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.INIT_SCANNER
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.INIT_SCANNER_CUSTOM
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.IS_PDA_SUPPORTED
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.LOG_TAG
import io.github.jerometseng.pdascanner.pda_type.CodeEmitterManager.Companion.NAVIGATE_TO_SYSTEM_HOME
import io.github.jerometseng.pdascanner.pda_type.custom.CustomConfig
import io.github.jerometseng.pdascanner.util.DataUtil
import io.github.jerometseng.pdascanner.util.NotificationUtil


/**
 * PDA scanning plugin.
 * @author Zeng Xingshun
 */
class PdaScannerPlugin : FlutterPlugin, ActivityAware {

    private var methodChannel: MethodChannel? = null
    private var notificationUtil: NotificationUtil? = null

    // Scan emitter manager
    private var codeEmitterManager: CodeEmitterManager? = null
    private var binaryMessenger: BinaryMessenger? = null

    // Whether initialization has completed
    private var initFlag: Boolean = false

    // Activity
    private var activity: Activity? = null

    /**
     * Attached to the Flutter engine.
     * @author Zeng Xingshun  2024/01/17
     */
    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        try {
            binaryMessenger = flutterPluginBinding.binaryMessenger
            // Set up the method channel for Flutter UI communication
            methodChannel =
                MethodChannel(flutterPluginBinding.binaryMessenger, CODE_EMITTER_CHANNEL)
            methodChannel?.setMethodCallHandler { methodCall, result ->
                when (methodCall.method) {
                    // Whether the PDA supports scanning
                    IS_PDA_SUPPORTED -> result.success(CodeEmitterManager.isPDASupported())
                    // Get PDA model
                    GET_PDA_MODEL -> result.success(Build.MODEL)
                    // Get system version
                    GET_PLATFORM_VERSION -> result.success("Android ${Build.VERSION.RELEASE}")
                    // Auto-initialize PDA scanner
                    INIT_SCANNER -> result.success(initScanner())
                    // Initialize by broadcast action and label
                    INIT_SCANNER_CUSTOM -> {
                        val action = methodCall.argument<String>("action")
                        val label = methodCall.argument<String>("label")
                        val dataType = methodCall.argument<String>("dataType") ?: "STRING"
                        if (action.isNullOrBlank() && label.isNullOrBlank()) {
                            Log.e(LOG_TAG, "Please provide a valid action and label")
                        } else {
                            result.success(initScannerCustom(action!!, label!!, dataType))
                        }
                    }
                    // Close scanner
                    CLOSE_SCANNER -> this.codeEmitterManager?.close()
                    // Navigate to system home
                    NAVIGATE_TO_SYSTEM_HOME -> navigateToSystemHome()
                    // Dudu error alert sound
                    ERROR_SOUND -> notificationUtil?.errorSound()
                }
            }
        } catch (ex: Exception) {
            Log.e("pda_scanner", ex.toString())
        }

    }

    /**
     * Set activity instance after attaching to activity.
     * @author Zeng Xingshun  2024/01/16
     */
    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        try {
            activity = binding.activity as FlutterActivity
            notificationUtil = NotificationUtil()
            Log.i(LOG_TAG, "onAttachedToActivity")
        } catch (ex: Exception) {
            Log.e(LOG_TAG, "onAttachedToActivity: $ex")
        }
    }

    /**
     * Detached from engine.
     * @author Zeng Xingshun  2024/01/17
     */
    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        methodChannel?.setMethodCallHandler(null)
    }

    override fun onDetachedFromActivityForConfigChanges() {
        this.onDetachedFromActivity()
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        this.onAttachedToActivity(binding)
    }

    /**
     * Called when activity is detached.
     * @author Zeng Xingshun  2024/01/16
     */
    override fun onDetachedFromActivity() {
        try {
            // Close scanner manager
            codeEmitterManager?.close()
            Log.i(LOG_TAG, "onDetachedFromActivity: disconnected from Activity")
            activity = null
        } catch (ex: Exception) {
            Log.e(LOG_TAG, ex.toString())
        }
    }

    // Initialize scanner
    private fun initScanner(): Boolean {
        if (initFlag) {
            return true
        }
        if (activity?.applicationContext != null) {
            // Initialize scanner manager
            return try {
                codeEmitterManager = CodeEmitterManager.initCodeEmitterManager(
                    activity!!,
                    methodChannel!!
                )
                // Open scanner
                codeEmitterManager?.open()
                initFlag = true
                true
            } catch (ex: Throwable) {
                Log.e(LOG_TAG, "Failed to initialize scanner: $ex")
                false
            }
        } else {
            Log.e(LOG_TAG, "Activity instance is null")
            return false
        }
    }

    // Custom scanner initialization (broadcast)
    private fun initScannerCustom(action: String, label: String, dataTypeStr: String): Boolean {
        if (activity?.applicationContext != null) {
            // Initialize scanner manager
            return try {
                this.codeEmitterManager?.close()
                codeEmitterManager = CustomConfig(
                    action,
                    label,
                    activity!!,
                    methodChannel!!,
                    DataUtil.IntentDataType.valueOf(dataTypeStr)
                )
                // Open scanner
                codeEmitterManager?.open()
                initFlag = true
                true
            } catch (ex: Throwable) {
                Log.e(LOG_TAG, "initScannerCustom failed: $ex")
                false
            }
        } else {
            Log.e(LOG_TAG, "Activity instance is null")
            return false
        }
    }

    /**
     * Navigate to the system home screen without exiting the app.
     * @author Zeng Xingshun
     */
    private fun navigateToSystemHome() {
        // Create Intent
        val intent = Intent()
        // Set Intent action
        intent.setAction(Intent.ACTION_MAIN)
        // Set Intent category
        intent.addCategory(Intent.CATEGORY_HOME)
        // Add flag
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        activity?.startActivity(intent)
    }

}
