# apps/

Put the app files the tests install here. They are not committed to Git.

| File | Platform | Where to get it |
| --- | --- | --- |
| `my-demo-app-android.apk` | Android | [Sauce Labs My Demo App for Android releases](https://github.com/saucelabs/my-demo-app-android/releases): download the `.apk` of the latest release and rename it |
| `my-demo-app-ios.zip` | iOS simulator | [Sauce Labs My Demo App for iOS releases](https://github.com/saucelabs/my-demo-app-ios/releases): the simulator build |

The file names must match `app=` in `src/test/resources/android.properties` / `ios.properties`.
