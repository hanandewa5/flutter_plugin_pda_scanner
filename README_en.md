<div align=center><img src="https://github.com/JeromeTseng/flutter_plugin_pda_scanner/blob/master/photos/LOGO.png?raw=true" alt="flutter_plugin_pda_scanner" style="zoom: 67%;" /></div>

<h2 align="center" style="font-weight: bold;margin-top:-20px">flutter_plugin_pda_scanner v3.0.5</h2>

<h4 align="center" style="margin-top: -5px;">A Flutter Plugin for PDA Barcode Scanning</h4>

<p align="center">
	<a href="https://gitee.com/zengxingshun/flutter_plugin_pda_scanner"><img src="https://img.shields.io/badge/pda_scanner-v3.0.5-brightgreen.svg" alt=""></a>
	<a href="https://gitee.com/zengxingshun/flutter_plugin_pda_scanner/blob/master/LICENSE"><img src="https://img.shields.io/github/license/mashape/apistatus.svg" alt=""></a>
    <a href=""><img src="https://img.shields.io/badge/WeChat-1340756449-blue.svg" alt=""></a>
    <a href="https://gitee.com/zengxingshun"><img src="https://img.shields.io/badge/author-Jerome-08979c" alt=""></a>
    <a href="https://gitee.com/zengxingshun/flutter_plugin_pda_scanner/blob/master/LICENSE"><img src="https://img.shields.io/badge/language-dart%20/%20kotlin-red.svg" alt=""></a>
</p>

#### [Chinese Documentation](https://gitee.com/zengxingshun/flutter_plugin_pda_scanner/blob/master/README.md)

# Introduction ✨

This plugin provides PDA barcode scanning for Flutter, with support for multiple device brands and models, including Zebra, Hikvision, Invengo, Speedata, and Seuic. It supports both automatic and manual initialization to fit different integration needs.

### 🔹Features:

- **Multi-device support**: Tested with popular PDA devices.
- **Broadcast listening**: Supports manual broadcast registration for scan events.
- **Event listening**: Supports multiple simultaneous listeners using tags.
- **Comprehensive API**: Includes initialization, event handling, and scanner control.
- **Audio prompts**: Includes success and failure prompts.

### 🔹Usage:

1. **Install**: Add the dependency in `pubspec.yaml`.
2. **Import**: Import the `flutter_plugin_pda_scanner` package in your Flutter project.
3. **Initialize**: Initialize in `main` and use `await` for completion.
4. **Listen**: Register listeners with `on`, using tags as identifiers.
5. **Unlisten**: Use `off` for one tag or `offAll` for all listeners.

### Supported Models:

```text
Zebra: MC3300x
Hikvision: DS-MDT201
Invengo: Not specified
Speedata: T60
Seuic: CRUISE2 5G
...
Manual broadcast listener registration is also supported.
```

**You can [download](https://github.com/JeromeTseng/flutter_plugin_pda_scanner/releases/download/V3.0.5/pda_scanner-V3.0.5.apk) the sample app for testing. For native PDA scanning integration questions, contact via WeChat. Forks and PRs are welcome.**

| <img src="https://github.com/JeromeTseng/flutter_plugin_pda_scanner/blob/master/photos/home.jpg?raw=true" style="zoom: 67%;" /> | <img src="https://github.com/JeromeTseng/flutter_plugin_pda_scanner/blob/master/photos/model_page.jpg?raw=true" style="zoom: 67%;" /> | <img src="https://github.com/JeromeTseng/flutter_plugin_pda_scanner/blob/master/photos/set_broadcast.jpg?raw=true" style="zoom: 67%;" /> |
|:--------------------------------------------------:|:--------------------------------------------------------:|:-----------------------------------------------------------:|

➡ **For Bluetooth/USB scanner integration, see: [liyufengrex/flutter_scan_gun](https://github.com/liyufengrex/flutter_scan_gun).**

# Setup 📔

## 1. Installation

Add this to `pubspec.yaml`:

```yaml
dependencies:
  flutter_plugin_pda_scanner: ^3.0.5
```

## 2. Import

```dart
import 'package:flutter_plugin_pda_scanner/pda_utils.dart';
```

## 3. Initialization

* ### Automatic Initialization

```dart
// Initialize before the runApp call in the main function
void main() async {
  await PdaUtils.init();
  runApp(const MyApp());
}

// Register listener(s), distinguished by tag
PdaUtils.on("tag", (barcode) {
// Handle scanned barcode
});

// Remove listener by tag
PdaUtils.off("tag");
```

* ### Manual Initialization

```dart
// Pass broadcast action and data label
await PdaUtils.initByCustom("com.action.scannersrvice...","data");

// Register listener(s), distinguished by tag
PdaUtils.on("tag", (barcode) {
// Handle scanned barcode
});

// Remove listener by tag
PdaUtils.off("tag");
```

🔷 **Tags act as unique listener IDs. Use one unique tag per screen and remove it on dispose to avoid memory leaks.**

🔷 **Barcode content is trimmed at the start and end (newline/tab/space). Internal whitespace is preserved.**

## 4. API Details

| API                    | **Description**                                              | **Example**                                |
| ---------------------- | ------------------------------------------------------------ | ------------------------------------------ |
| init                   | <div style="width:220px">Initialize the PDA plugin. Call before `runApp`. This method performs async work, so use `await`.</div> | await PdaUtils.init();                     |
| initByCustom           | <div style="width:220px">Manual initialization<br>action: broadcast action<br>label: data label key</div> | await PdaUtils.initByCustom(action,label); |
| getInitLogList         | Get initialization logs                                      | PdaUtils.getInitLogList();                 |
| isThisPDASupported     | Whether this PDA device supports barcode scanning            | PdaUtils.isThisPDASupported();             |
| getPDAModel            | Get the device model name                                    | PdaUtils.getPDAModel();                    |
| getPlatformVersion     | Get the Android system version                               | PdaUtils.getPlatformVersion();             |
| on                     | <div style="width:220px">Subscribe to scan events. Use `tag` as an independent listener ID.</div> | PdaUtils.on('tag',(barcode){...});         |
| getOnTagList           | Get the list of subscribed tag identifiers                   | PdaUtils.getOnTagList();                   |
| off                    | Cancel listening on the tag                                  | PdaUtils.off('tag');                       |
| offAll                 | Cancel all listening events                                  | PdaUtils.offAll();                         |
| errorSoundDudu         | Dudu warning sound                                           | PdaUtils.errorSoundDudu();                 |
| successSoundHumanVoice | Human voice prompt for successful scanning                   | PdaUtils.successSoundHumanVoice();         |
| errorSoundHumanVoice   | <div style="width:220px">Play failed-scan voice prompt. Optional `playErrorSoundDudu` controls whether the dudu beep also plays (default: true).</div> | PdaUtils.errorSoundHumanVoice();           |
| navigateToSystemHome   | <div style="width:220px">Go to system Home without killing the app process, helping avoid restart behavior in some devices.</div> | PdaUtils.navigateToSystemHome();           |
| closeScanner           | Manually close the scanner                                   | PdaUtils.closeScanner();                   |

## 5. PDA Scanning Example

```dart
import 'package:flutter/material.dart';
import 'package:flutter_plugin_pda_scanner/pda_utils.dart';

void main() async {
  // Initialize PDA scanning and await completion
  await PdaUtils.init();
  runApp(MaterialApp(
    title: 'PDA Scanning Example',
    theme: ThemeData(
      colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
      useMaterial3: true,
    ),
    home: const MyHomePage(title: 'PDA Scanning Example'),
  ));
}

class MyHomePage extends StatefulWidget {
  const MyHomePage({super.key, required this.title});

  final String title;

  @override
  State<MyHomePage> createState() => _MyHomePageState();
}

class _MyHomePageState extends State<MyHomePage> {
  bool _dialogShow = false;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Theme
            .of(context)
            .colorScheme
            .inversePrimary,
        title: Text(widget.title),
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: <Widget>[
            ElevatedButton(
              onPressed: () {
                // Register listener(s), distinguished by tag
                PdaUtils.on("tag", (barcode) {
                  showDialogFunction(context, barcode);
                });
              },
              child: const Text("Listen"),
            ),
            ElevatedButton(
              onPressed: () {
                // Remove listener
                PdaUtils.off("tag");
              },
              child: const Text("Stop Listening"),
            )
          ],
        ),
      ),
    );
  }

  /// Show barcode dialog
  showDialogFunction(BuildContext context, String barcode) async {
    if (_dialogShow) {
      _dialogShow = false;
      Navigator.of(context).pop();
    }
    _dialogShow = true;
    await showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          title: const Text("Barcode Content"),
          content: Text(barcode),
        );
      },
    );
    _dialogShow = false;
  }
}
```

# Zebra Notes ⚡

**If Zebra PDA devices crash or behave unexpectedly, apply the extra Android setup below in <span style="color:red;font-weight:bold">AndroidManifest.xml</span>.**

### 1. Add under `manifest`

```xml
<uses-permission android:name="com.symbol.emdk.permission.EMDK" />
<queries>
	<package android:name="com.symbol.emdk.emdkservice" />
</queries>
```

### 2. Add under `application`

```xml
<uses-library android:name="com.symbol.emdk" android:required="false" />
<uses-library android:name="com.rscja.scanner" android:required="false" />
```

### 3. Create `libs` under `android/app`

Place `emdk-11.0.129.jar` in that folder. You can download it from Zebra or use the provided assets.

Add this under `dependencies` in your app-level `build.gradle`:

```groovy
// ZEBRA PDA
compileOnly files('libs/emdk-11.0.129.jar')
```

Related Zebra references:

[android - How to use Zebra EMDK in release build? - Stack Overflow](https://stackoverflow.com/questions/70899282/how-to-use-zebra-emdk-in-release-build)

[Zebra EMDK Setup - TechDocs](https://techdocs.zebra.com/emdk-for-android/latest/guide/setup/)

[Basic Scanning with Barcode API - TechDocs (zebra.com)](https://techdocs.zebra.com/emdk-for-android/11-0/tutorial/tutbasicscanningapi/)

# Build Exception Instructions 💥

**If you encounter the following exception when running`flutter build apk`**

```text
ERROR: Missing classes detected while running R8. Please add the missing classes or apply additional keep rules that are generated in [your_flutter_project]\build\app\outputs\mapping\release\missing_rules.txt.
ERROR: R8: Missing class com.symbol.emdk.EMDKBase (referenced from: void io.github.jerometseng.pdascanner.pda_type.zebra.ZebraConfig.onOpened(com.symbol.emdk.EMDKManager))
Missing class com.symbol.emdk.EMDKManager$EMDKListener (referenced from: void io.github.jerometseng.pdascanner.pda_type.zebra.ZebraConfig.open() and 1 other context)
Missing class com.symbol.emdk.EMDKManager$FEATURE_TYPE (referenced from: void io.github.jerometseng.pdascanner.pda_type.zebra.ZebraConfig.close() and 2 other contexts)
Missing class com.symbol.emdk.EMDKManager (referenced from: com.symbol.emdk.EMDKManager io.github.jerometseng.pdascanner.pda_type.zebra.ZebraConfig.emdkManager and 4 other contexts)
Missing class com.symbol.emdk.EMDKResults$STATUS_CODE (referenced from: void io.github.jerometseng.pdascanner.pda_type.zebra.ZebraConfig.open())
Missing class com.symbol.emdk.EMDKResults (referenced from: void io.github.jerometseng.pdascanner.pda_type.zebra.ZebraConfig.open())
......

FAILURE: Build failed with an exception.
```

**Please add the following content to the` [your_flutter_project]\android\app\proguard-rules.pro  ` file**

```
-dontwarn com.symbol.emdk.**
```

As shown in the figure：

<img src="https://github.com/JeromeTseng/flutter_plugin_pda_scanner/blob/master/photos/r8mix.png?raw=true" style="zoom: 80%;"  alt=""/>
