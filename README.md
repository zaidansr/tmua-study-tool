# TMUA Study Tool

A free study tool for practising TMUA questions, with official worked solutions, topic and year filters, bookmarks, a timer and saved progress. Use it in a browser or download the Windows app. No account is required. I created this 1. to aid me in studying for TMUA, but also leanr about UI/UX design. I tested the app myself, found stuff that I found inconvenient and replaced, added skeleton loader, etc. 


## Open in your browser

Open [TMUA Study Tool](https://zaidansr.github.io/tmua-study-tool/). The website has a black-and-white interface with phone and tablet layouts. On browsers with a supported embedded PDF viewer, it displays the original publisher-hosted PDF at the relevant page, with answer checking, filters and progress.

## Install on your phone

**Android APK:** [Download TMUA Study Tool for Android](https://github.com/zaidansr/tmua-study-tool/releases/download/android-v1.1.0/TMUA-Study-Tool.apk) on a device running Android 8.0 or later. Open the downloaded APK and follow Android’s installation prompts. In the app, tap **Download all papers** while online to save all 45 official PDFs for offline practice. The download uses about 20 MB. **Retry missing downloads** continues from the files already saved. The APK and browser version keep separate copies of papers and progress.

### Install the web app

Open [TMUA Study Tool](https://zaidansr.github.io/tmua-study-tool/) on your phone while connected to the internet.

- **iPhone or iPad (Safari)** — Open **Share**, tap **Add to Home Screen**, turn on **Open as Web App** if shown, then tap **Add**.
- **Android (Chrome)** — Open the three-dot menu, choose **Add to Home screen** or **Install app**, then confirm the installation.

Launch **TMUA** from your home screen. Open it online once so the app files can be saved for offline use. For offline questions and worked solutions, import the corresponding official PDFs on your phone.

On **iPad and iPhone**, open the official PDF, save it to Files, then tap **Import saved PDF** in TMUA and select it. Import the worked-solutions PDF too when you want its individual solution crops. Imported originals render directly in the app. Tap a question to enlarge it, then choose **Actual size** or **Fit to screen**.

For individual question crops and local paper viewing, optionally import one or more original PDFs downloaded from the official archive. Imports are checked against the expected SHA-256 hashes and saved in your browser's local database. The website hosts the app and question index; exam files are served by the publisher or kept in your own browser.

Papers and progress stay on the device in the browser or installed app. On iPhone and iPad, import papers and save progress from the home-screen app you plan to use. Clearing site data removes locally stored papers and progress. Viewing publisher-hosted PDFs requires an internet connection.

## Attempt history and test mode

Each question has an **Attempt history** section with the date, answer, result and time for every checked try. **Try again** starts a new try and preserves the previous ones. Practice and random-mode question timers count only while TMUA is the active window (and the page is visible). They resume when you return, accumulate across revisits and survive reloads. Test-mode timers continue in the background. An older saved answer is imported once as an earlier attempt, with unknown timing shown as unrecorded.

Open **Test mode**, choose one paper and a time limit, then start. The default is 75 minutes. While the test is running, navigation stays within that paper and marking, answer keys and worked solutions are unavailable. The countdown continues in the background and after reloads. Submit the test or let the timer expire to see every question marked, including unanswered questions, with a **Worked solution** button beside each result. Completed tests can be reopened from **Previous tests**. Each submitted question also appears in its attempt history.

History, active tests, responses and progress stay in this browser or app profile on this device. Clearing site data removes them. Browser and desktop profiles are separate.

## Random mode

Open **Random mode** from the navigation or the button below a practice question. It picks from the full question bank. A wrong answer schedules the question for **8 minutes** later. A correct review schedules it for **20 minutes** later; another wrong answer restarts the shorter interval. Once a question has been missed, later correct reviews keep using the longer interval. A question answered correctly on its first random-mode try leaves the queue.

Due reviews take priority when you select **Next question**. The current question stays on screen while you work or read feedback. If every available question is finished or waiting, the next due review appears automatically while the waiting page is open. Review deadlines continue while the app is closed, and the active question, attempt history and queue survive reloads.

Expand **Settings** in Random mode to change either interval (whole minutes from 1 to 1440). Changes also update waiting reviews from their last checked time. Random-mode scheduling uses answers checked in Random mode; ordinary practice and timed tests keep their existing behaviour. **Reset progress** clears the queue together with attempts, tests and bookmarks, while retaining interval settings.

## Download and use

1. Download `TMUA-Study-Tool-windows-x64.zip` from [Releases](https://github.com/zaidansr/tmua-study-tool/releases/latest).
2. Extract the ZIP, then open `TMUA-Study-Tool.exe` on Windows 10 or 11, x64.
3. Select **Download official papers**. The app retrieves 45 original PDFs directly from the publisher for your personal study and checks their SHA-256 hashes.
4. Practise offline after that first download. Original-paper links and worked solutions open inside the app; external links open in your browser.

The app includes its .NET runtime. It also needs [Microsoft Edge WebView2 Runtime](https://developer.microsoft.com/en-us/microsoft-edge/webview2/), which is already present on many Windows computers. If it is missing, the app links to Microsoft's download page.

## Coverage

The question index covers 360 questions across 18 papers: the 2016 practice papers, 2017–2023 past papers and the specimen papers. It includes the publisher's worked solutions and answer keys. Topic labels are study aids added by this project. Search covers question identifiers and metadata, rather than the full mathematical text.

This is an independent project. It is not affiliated with or endorsed by UAT-UK, Cambridge University Press & Assessment or Pearson VUE. For current test information and additional browser-based sample tests, use the [official preparation page](https://esat-tmua.ac.uk/tmua-preparation-materials/).

## Papers and licensing

The public repository, hosted website and executable do **not** contain exam PDFs, extracted question text, question images or solution images. The app displays individual questions from the unchanged PDFs downloaded onto your computer. Exam materials retain their original copyright and are subject to the [publisher's terms of use](https://esat-tmua.ac.uk/website-terms-of-use/); they are not covered by this project's MIT licence.

The app's original source code is available under the [MIT licence](LICENSE). Bundled dependencies have their own licences; see [third-party notices](THIRD_PARTY_NOTICES.md).

## Local data

Papers, app content and progress are stored under `%LOCALAPPDATA%\TMUAStudyTool`. Answers and bookmarks stay on your computer. The app does not require a server or send study progress to this project. Requests to download papers go directly to the publisher, and browser links contact the sites you open.

For an isolated profile, run `TMUA-Study-Tool.exe --data-dir C:\absolute\test-profile`.

## Build

Install the .NET 10 SDK and run from the repository root:

```powershell
.\scripts\build.ps1
```

The build packages `web/` and publishes a self-contained Windows x64 executable. An internet connection is needed to restore the pinned WebView2 SDK package and fetch the pinned PDF.js package, whose checksum the build verifies. PDF.js is bundled into the executable with its licences; the local fonts and their licences are included in the source. Building the app does not download exam papers.

To build only the static website, run `./scripts/build-pages.ps1` with PowerShell 7. It fetches the same pinned PDF.js dependency, checks that exam content and extracted text fields are absent, and writes the Pages artifact to `.build/pages/`. It does not run .NET or download exam papers. The Pages workflow deploys this directory on pushes to `main`.

To build the Android app from source, first run `./scripts/build-pages.ps1`. With JDK 17 and Android SDK 35 installed, run `./gradlew assembleDebug` from `android/` (use `gradlew.bat assembleDebug` on Windows). The APK is written to `android/app/build/outputs/apk/debug/`.

## Report a problem

Open a [GitHub issue](https://github.com/zaidansr/tmua-study-tool/issues) with the app version, question identifier and steps to reproduce it. Avoid attaching personal study data or copies of exam material. Automated checks and review reduce mistakes, but do not guarantee an error-free app or independently prove every official mathematical solution.

See [verification notes](VERIFICATION.md) for the checks performed on this release and their limits.
