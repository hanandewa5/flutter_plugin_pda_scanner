import 'dart:developer';
import 'dart:io';

import 'package:audioplayers/audioplayers.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

// Barcode scan callback signature
typedef Callback = void Function(String barcode);

/// PDA utility class
abstract class PdaUtils {
  // Method channel
  static const _methodChannel =
      MethodChannel("io.github.jerometseng/flutter_plugin_pda_scanner");

  // Audio player for scan success prompt
  static final AudioPlayer _scanSuccessAudioPlayer = AudioPlayer();

  // Audio player for scan failure prompt
  static final AudioPlayer _scanFailureAudioPlayer = AudioPlayer();

  // Whether PDA scanner has been initialized
  static bool _initFlag = false;

  // Log tag
  static const String logTag = "PDA_SCANNER#";

  // Registered barcode callbacks
  static final Map<String, Callback> _callback = {};

  // Initialization log list
  static final List<InitLogModel> _logList = [];

  /// Initialize PDA scanner
  static Future<void> init() async {
    WidgetsFlutterBinding.ensureInitialized();
    if (!Platform.isAndroid) {
      throw Exception(['This plugin supports Android devices only.']);
    }
    if (_initFlag) {
      log('PdaUtils is already initialized.', name: logTag);
      return;
    }
    // Set method channel callback
    _setMethodCallback();
    // Call Android init method and mark initialization status
    bool? initSuccess = await _methodChannel.invokeMethod<bool>('initScanner');
    if (initSuccess ?? false) {
      _initFlag = true;
      log('PDA scanner initialized.', name: logTag);
    }
    // Load prompt audio resources
    _loadScanAudioPlayer();
  }

  /// Initialize scanner with custom broadcast config
  /// action: broadcast action
  /// label: data label key
  static Future<void> initByCustom(
    String action,
    String label, {
    PdaDataType dataType = PdaDataType.string,
  }) async {
    WidgetsFlutterBinding.ensureInitialized();
    if (!Platform.isAndroid) {
      throw Exception(['This plugin supports Android devices only.']);
    }
    // Set method channel callback
    _setMethodCallback();
    // Call Android init method and mark initialization status
    bool? initSuccess = await _methodChannel.invokeMethod<bool>(
      'initScannerCustom',
      {
        'action': action,
        'label': label,
        'dataType': _getPdaDataTypeStr(dataType)
      },
    );
    if (initSuccess ?? false) {
      _initFlag = true;
      log('PDA scanner initialized.', name: logTag);
    }
    // Load prompt audio resources
    _loadScanAudioPlayer();
  }

  /// Set method channel callback
  static void _setMethodCallback() {
    _methodChannel.setMethodCallHandler((call) async {
      switch (call.method) {
        case 'sendBarcodeToFlutter':
          // Get scanned barcode content
          String? barcodeContent = call.arguments;
          if (barcodeContent != null) {
            // Print scanned barcode in debug mode
            if (kDebugMode) {
              log("Received barcode: $barcodeContent\ttime: ${DateTime.now()}",
                  name: logTag);
            }
            // Invoke all registered callbacks
            _callback.forEach((tag, callback) {
              callback.call(barcodeContent);
            });
          }
          break;
        case 'sendLogToFlutter':
          // Add log entry
          List<String> logs = (call.arguments as String).split('###&&&***');
          if (logs.length == 3) {
            _logList.add(InitLogModel(
              type: logs[0],
              time: int.tryParse(logs[1]),
              content: logs[2],
            ));
          }
          break;
      }
      return null;
    });
  }

  /// Check whether initialization has already been called
  static void _checkIsInit() {
    if (!_initFlag) {
      throw Exception([
        'Initialize flutter_plugin_pda_scanner first:\nPdaUtils.init()\nor\nPdaUtils.initByCustom(action,label).'
      ]);
    }
  }

  /// Load audio resources
  static void _loadScanAudioPlayer() async {
    // Set success audio resource
    var scanSuccessAudioResource = await rootBundle.load(
        'packages/flutter_plugin_pda_scanner/assets/audio/scan_success.wav');
    _scanSuccessAudioPlayer.setReleaseMode(ReleaseMode.stop);
    _scanSuccessAudioPlayer
        .setSource(BytesSource(scanSuccessAudioResource.buffer.asUint8List()));
    // Set failure audio resource
    var scanFailureAudioResource = await rootBundle.load(
        'packages/flutter_plugin_pda_scanner/assets/audio/scan_failure.wav');
    _scanFailureAudioPlayer.setReleaseMode(ReleaseMode.stop);
    _scanFailureAudioPlayer
        .setSource(BytesSource(scanFailureAudioResource.buffer.asUint8List()));
    log('Scan audio resources loaded successfully.', name: logTag);
  }

  /// Check whether this PDA supports scanning
  static Future<bool> isThisPDASupported() async {
    _checkIsInit();
    return await _methodChannel.invokeMethod('isPDASupported') ?? false;
  }

  /// Get PDA device model
  static Future<String> getPDAModel() async {
    _checkIsInit();
    return await _methodChannel.invokeMethod('getPDAModel') ?? 'Unknown';
  }

  /// Get Android system version
  static Future<String> getPlatformVersion() async {
    _checkIsInit();
    return await _methodChannel.invokeMethod<String>('getPlatformVersion') ??
        'Unknown system version';
  }

  /// Subscribe to scan events
  static void on(String tag, Callback emitterCallback) {
    _checkIsInit();
    _callback[tag] = emitterCallback;
  }

  /// Cancel scan subscription by tag
  static void off(String tag) {
    _checkIsInit();
    _callback.remove(tag);
    log("Canceled listener for tag: $tag", name: logTag);
  }

  /// Cancel all scan subscriptions
  static void offAll() {
    _checkIsInit();
    _callback.clear();
    log('Canceled all tag listeners.', name: logTag);
  }

  /// Dudu error alert sound
  static void errorSoundDudu() {
    _checkIsInit();
    _methodChannel.invokeMethod('errorSound');
  }

  /// Voice prompt for a successful scan
  /// High-frequency scanning can overlap audio playback.
  /// We avoid waiting for previous completion by using a dedicated player resource.
  static void successSoundHumanVoice() async {
    _checkIsInit();
    await _scanSuccessAudioPlayer.resume();
  }

  /// Voice prompt for a failed scan
  /// High-frequency scanning can overlap audio playback.
  /// We avoid waiting for previous completion by using a dedicated player resource.
  static void errorSoundHumanVoice({bool playErrorSoundDudu = true}) async {
    _checkIsInit();
    await _scanFailureAudioPlayer.resume();
    if (playErrorSoundDudu) {
      errorSoundDudu();
    }
  }

  /// Get subscribed tag list
  static List<String> getOnTagList() {
    _checkIsInit();
    return _callback.keys.toList();
  }

  /// Get initialization logs
  static List<InitLogModel> getInitLogList() {
    _checkIsInit();
    if (_logList.isEmpty) {
      log('Log list is empty.', name: logTag);
    }
    return _logList;
  }

  /// Navigate to system home
  static void navigateToSystemHome() {
    _checkIsInit();
    _methodChannel.invokeMethod('navigateToSystemHome');
  }

  /// Close scanner
  static void closeScanner() {
    _methodChannel.invokeMethod('closeScanner');
  }

  /// Convert enum to scanner data type string
  static String _getPdaDataTypeStr(PdaDataType dataType) {
    switch (dataType) {
      case PdaDataType.string:
        return 'STRING';
      case PdaDataType.byteArray:
        return 'BYTE_ARRAY';
    }
  }
}

/// Initialization log model
class InitLogModel {
  InitLogModel({
    String? type,
    int? time,
    String? content,
  }) {
    _type = type;
    _time = time;
    _content = content;
  }

  String? _type;
  int? _time;
  String? _content;

  @override
  String toString() {
    return '\nType: $_type\nContent: $_content\nTime: ${DateTime.fromMillisecondsSinceEpoch(_time ?? 0)}';
  }
}

enum PdaDataType { string, byteArray }
