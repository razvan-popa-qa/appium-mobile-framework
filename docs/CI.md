# Continuous integration (CI)

The workflow in [`.github/workflows/tests.yml`](../.github/workflows/tests.yml) runs the tests on an Android emulator on GitHub's servers and publishes the Allure report to GitHub Pages:

**Live report:** https://razvan-popa-qa.github.io/appium-mobile-framework/

## When it runs

| Trigger | What happens |
| --- | --- |
| Push to `main` | All tests (`regression`) run, then the report is published |
| Pull request | Tests run; the result shows on the PR. Nothing is published |
| "Run workflow" button (Actions tab) | Choose `regression` or `smoke`; the report is published when run on `main` |

A run takes roughly 10 to 20 minutes, mostly emulator start-up and a fresh app session per test.

## The two jobs

```
 test  ──────────────►  report
 (always)               (main only, even if tests failed)
```

### `test`
1. **Check out the code.**
2. **Set up Java 21**, with Maven's download cache reused between runs.
3. **Set up Node.js** and **install Appium** plus the UiAutomator2 driver, the same as on your PC.
4. **Download the demo app** into `apps/` (the URL is in `APP_URL` at the top of the workflow; change it there to test another version).
5. **Compile** first, so Maven's downloads happen before the emulator is running.
6. **Enable KVM**: lets the emulator use hardware virtualisation. Without it, an x86 emulator is too slow to be usable.
7. **Start the Appium server** in the background (`nohup ... &`), then wait until `http://127.0.0.1:4723/status` answers. Background processes keep running for the later steps of the same job.
8. **Run tests on the emulator** with [android-emulator-runner](https://github.com/ReactiveCircus/android-emulator-runner): it creates an API 35 Pixel 6 emulator without a window, waits for it to boot, turns off animations (fewer flaky waits), runs `mvn -B test -Dgroups=...`, then shuts the emulator down.
9. **Save artifacts** (kept 14 days), even when tests failed: `allure-results`, and `logs` with `appium.log` and the Surefire reports.

### `report`
Same as in the web repo:
1. Runs after `test`, only for `main`, even when tests failed.
2. Downloads the Allure results, **fetches the history** from the live report so trend charts continue, adds **build info** (`executor.json`) linking back to the run.
3. **Generates** the HTML report with the Allure CLI and **deploys** it to GitHub Pages.

## Other settings explained

- `permissions: contents: read`: read-only token by default; only `report` gets `pages: write` and `id-token: write`.
- `concurrency`: a newer run on the same branch cancels an older one.
- `timeout-minutes: 45`: stops a stuck emulator run.
- `env.API_LEVEL`: the Android version of the CI emulator, matching the API 35 emulator used locally.

## Where to look when CI fails

1. Open the run in the **Actions** tab and expand the failed step. Maven prints which test failed and why.
2. Download the **logs** artifact: `appium.log` explains session and locator problems in detail.
3. For `main`, open the live Allure report: failed tests have a screenshot and the page source.
4. Session not created? Usually the emulator or Appium; check the "Start Appium server" and emulator steps' output.

## One-time setup

GitHub Pages must be enabled with **Settings, Pages, Source: GitHub Actions**.
