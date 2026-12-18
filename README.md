# Budget Watcher

**Android application · Java · SMS processing**

Budget Watcher is a university coursework application that extracts transactions from supported SMS message formats, categorises them with tags, and displays transaction lists and spending summaries.

The project explores Android development, regular expressions, structured data models, and the flow from incoming messages to a useful interface. It is an **academic prototype**, with the current limitations documented below.

## Features

- Load financial messages from the device's SMS inbox after granting permission.
- Process incoming SMS messages and refresh the transaction list.
- Extract the issuer, account label, transaction type, date, description, amount and optional available balance from matching messages.
- Apply tags such as `food`, `groceries`, `restaurant`, `transport`, `income` and `expense` using keyword rules and amount signs.
- Browse transactions in a list and open individual transaction details.
- View totals and transaction counts grouped by tag, with optional date and tag filters.
- Open the transactions associated with a selected summary.
- Add custom **tagging** rules during the current app session.

## Technologies

| Area | Implementation |
| --- | --- |
| Application language | Java, with source/target compatibility set to Java 11 |
| User interface | Android XML layouts, AppCompat, Material components and RecyclerView |
| SMS integration | Android SMS content provider and broadcast receiver |
| Message processing | Regular expressions, Java collections and streams |
| Money representation | `BigDecimal` |
| Data storage | In-memory Java collections |
| Build configuration | Gradle 8.9, Android Gradle plugin 8.7.3, Kotlin DSL |
| Android configuration | Compile/target SDK 35; declared minimum SDK 26 |

Kotlin DSL is used for the build files; the application itself is written in Java. This version has no database or cloud backend.

## How the application works

`SmsRepository` reads inbox messages. `BankParser` turns matching message bodies into `Transaction` objects, and `Tagger` adds categories. `DataStore` holds these objects while the process is running. The Android activities display transaction details and use `Aggregator` to calculate filtered summaries. `SmsReceiver` handles newly received messages and notifies the transaction screen.

### Source guide

All Java paths below are relative to `app/src/main/java/`.

| Location | Responsibility |
| --- | --- |
| `com/example/budgetwatcher/` | Activities, list adapters, inbox helper and SMS receiver |
| `Model/` | Transaction, transaction type and summary models |
| `Processing/` | Parsing, tagging, filtering and aggregation |
| `Rules/` | Rule definitions |
| `SMSAndData/` | Inbox access and the in-memory store |
| `../res/layout/` | Screen layouts and list rows |

Useful starting points are [BankParser.java](app/src/main/java/Processing/BankParser.java), [Tagger.java](app/src/main/java/Processing/Tagger.java), [Aggregator.java](app/src/main/java/Processing/Aggregator.java) and [MainActivity.java](app/src/main/java/com/example/budgetwatcher/MainActivity.java).

## Open and run

### Requirements

- Android Studio with support for Android Gradle plugin 8.7.3.
- **JDK 17** for the Gradle runtime. The application's Java 11 source setting is separate from the JDK used to run Gradle; see the [official Android Gradle plugin compatibility table](https://developer.android.com/build/releases/agp-8-7-0-release-notes#compatibility).
- Android SDK Platform 35 and an Android emulator. Use an **API 35 emulator** for the initial walkthrough.
- An internet connection for the first Gradle sync and dependency downloads.

### Android Studio

1. Clone this repository or download and extract its source.
2. Open Android Studio, select **Open**, and choose the folder containing `settings.gradle.kts`.
3. Allow Gradle to sync. If prompted, install the required Android SDK components and select JDK 17 as the Gradle JDK.
4. Start an API 35 emulator, select the `app` run configuration, and click **Run**.
5. Grant the requested SMS permissions inside the emulator.

The Gradle wrapper is included. There is no need to install a separate copy of Gradle. Android Studio creates `local.properties` for your computer; that file is intentionally excluded from version control.

### Optional command-line build

From the repository root, with JDK 17 and the Android SDK configured:

**Windows PowerShell**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux**

```bash
bash ./gradlew assembleDebug
```

If the build succeeds, the debug APK is created under `app/build/outputs/apk/debug/`. Generated APKs and build folders are excluded from this repository.

## Demonstrate with synthetic messages

Use an emulator with invented messages. The examples below are demonstration inputs, not real bank records. The separate SMS Generator coursework application is not required for this walkthrough.

With one Android emulator running and `adb` available, send this simulated SMS:

```text
adb emu sms send 5551234 "FNB: Demo Account, Pur, 18/12/26 Checkers, R-49.99, Available R950.01."
```

Android documents the `adb emu` shortcut and SMS simulation in its [emulator console guide](https://developer.android.com/studio/run/emulator-console). More synthetic message bodies are included in [examples/demo-sms.txt](examples/demo-sms.txt).

Then, in Budget Watcher:

1. Tap **Load/Refresh Messages**.
2. Tap **View Transactions** and select the demonstration transaction.
3. Return to the main screen and tap **View Aggregations**.
4. Optionally enter `18/12/26` in both date fields and `food` in the tag field.
5. Tap **Aggregate by tag**, then select a result to view its transactions.

The input format and walkthrough are based on the source implementation. A device run has not been verified as part of this repository preparation.

## Current limitations

- **Message formats:** the parser uses a fixed pattern and recognises a fixed set of issuer names. This does not establish compatibility with all real messages from those banks. The custom bank-pattern and detection-keyword buttons call unfinished methods; custom tagging rules are implemented.
- **Summary accuracy:** a tag can be added more than once to a transaction, so some totals and counts can be duplicated. Income/outflow classification also depends on the amount sign; positive purchase amounts are not normalised automatically.
- **Persistence:** transactions and custom tag rules are stored in memory and are lost when the app process ends. Existing inbox messages can be reloaded.
- **Dates and compatibility:** use `dd/MM/yy` dates in demonstrations. Some date-processing code assumes two-digit years. The declared API 26 minimum has not been verified across devices, and newer Java API usage needs compatibility review.
- **Testing and data handling:** the included tests are Android Studio examples, not coverage of parsing or accounting behaviour. Incoming SMS bodies can be written to debug logs, so demonstrations should use synthetic data.

Monthly, weekly and yearly aggregation helpers exist in the source, but the current interface exposes grouping by tag only.

## Next improvements

1. Deduplicate tags and validate income/expense classification before relying on summaries.
2. Implement custom parsing-rule storage and validate user-supplied regular expressions.
3. Add persistent storage for transactions and custom rules.
4. Add focused tests for parsing, tagging, date filtering and aggregation.
5. Review Android version compatibility and SMS handling, and capture real emulator screenshots using demonstration data.

## Project context

University coursework presented in [Andiswa Nondabula's GitHub portfolio](https://github.com/AndiswaNondabula).
