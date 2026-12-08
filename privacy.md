# Privacy Policy for Pure Link

**Last updated: December 8, 2026**

Ahmed Samy El-khouly developed the "Pure Link" app as an Open Source app. This SERVICE is provided by Ahmed Samy El-khouly at no cost and is intended for use as is.

**Information Collection and Use**

Pure Link is designed with privacy as a priority. **We do not collect, store, or share any personally identifiable information.**

Cleaning a link happens on your device. The app has no account, no analytics, no advertising and no crash-reporting SDK of its own.

**Accessibility Service**

Pure Link uses the Android AccessibilityService API for one purpose: cleaning links you copy.

1.  The service is **optional** and must be turned on by you. The app works without it.
2.  When it is on, the app reads the text on your clipboard, and only that. Android tells it when a window changes so it knows to check the clipboard, but it cannot read window content, so it does not see your screen or what is inside other apps. It cannot read what you type and cannot act in other apps.
3.  Everything it does with that text happens on your device. Nothing is sent to us or to any server.
4.  You can turn it off at any time in Android Settings, and manual cleaning keeps working.

**Clipboard Data**

The app reads the clipboard only while the accessibility service is enabled, and only to find a link and clean it. No clipboard history leaves your device.

**Link History**

The app keeps your last ten cleaned links in a local database on your device, so you can copy or open them again. When an eleventh link is cleaned, the oldest one is deleted. The list is never uploaded. There is no delete button inside the app today: to remove the history, clear the app's storage in Android Settings, or uninstall the app.

**Network Access**

The app uses internet access for two things only:

1.  Resolving a shortened link (for example bit.ly) when you turn unshortening on. The app makes a real request to the short link and then to the page it points to, so that link is sent to those sites. The request carries a fixed browser User-Agent string and nothing else about you.
2.  Downloading the tracking-parameter list from the project's GitHub repository. The app asks Android to run this about once a week in the background through WorkManager, and you can also start it yourself from Settings. The request carries no data about you or your links.

**Local Tools**

Direct Link, Base64, URL encode and decode, and the UUID generator run on your device and make no network requests.

**What the app does not do**

* No account and no sign-in.
* No analytics, no advertising, no tracking SDK.
* No crash reports sent by the app itself.
* No collection of your links, your clipboard, your screen or your location.

**Children’s Privacy**

These Services do not address anyone under the age of 13. We do not knowingly collect personally identifiable information from children under 13.

**Contact Us**

If you have any questions or suggestions about my Privacy Policy, do not hesitate to contact me at: ahmedthebest31@gmail.com
