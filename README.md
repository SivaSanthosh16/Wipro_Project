# Hybrid UI, API and Mobile Test Framework

A Java 17 and Maven test automation project combining Selenium WebDriver, Cucumber BDD, TestNG, RestAssured, Appium, and Extent Reports. UI tests use SauceDemo; API tests support both ReqRes and JSONPlaceholder. Android execution is isolated so desktop tests do not need an emulator or APK.

## Objectives

- Keep UI actions in page objects and scenario intent in Gherkin.
- Run browser, API, and mobile suites independently or run the desktop suites together.
- Make URLs, browser behavior, waits, API keys, and Android settings configurable.
- Record execution outcomes and failure screenshots without hiding real failures.

## Technologies

| Area | Technology |
|---|---|
| Language and build | Java 17, Maven |
| Browser automation | Selenium WebDriver 4.54, Chrome and Firefox |
| BDD and runner | Cucumber 7.20, TestNG 7.10 |
| API | RestAssured 5.5, Jackson |
| Mobile | Appium Java Client 11.1, AndroidDriver, UiAutomator2 |
| Reporting and logging | Extent Reports 5.1, Logback |
| CI | GitHub Actions |

## Architecture

Framework source remains in the existing `com.fahimalam.qa` package under `src/test/java`, since it is test-only code in the cloned project. Page objects, reusable configuration, driver factories, API clients, reporting, step definitions, and TestNG tests are kept in their existing Maven test source set rather than duplicated under `src/main/java`.

```text
.
├── pom.xml
├── testng.xml                         # default desktop suite (UI + API)
├── .github/workflows/ci.yml
└── src/test
		├── java/com/fahimalam/qa
		│   ├── api/                       # ReqRes spec and TestNG CRUD tests
		│   ├── config/                    # properties and environment overrides
		│   ├── mobile/                    # Appium driver, page, and test
		│   ├── pages/                     # login, inventory, cart, checkout POMs
		│   ├── reports/                   # Extent manager and TestNG listener
		│   ├── steps/                     # Cucumber step definitions
		│   ├── support/                   # browser factory and Cucumber hooks
		│   └── utils/                     # screenshot helper
		└── resources
				├── config.properties
				├── features/                  # login, inventory, cart, logout
				└── suites/                    # regression, UI-only, API-only, mobile
```

## Prerequisites

- JDK 17 and Maven 3.8 or later.
- Chrome for the default browser. Selenium Manager resolves the matching driver; Firefox is available with the `firefox` profile and Firefox installed.
- Network access to SauceDemo and ReqRes for live tests.
- For mobile only: Appium 2, the UiAutomator2 driver, an Android emulator or connected device, and a test APK supplied locally.

## Configuration

Defaults are in `src/test/resources/config.properties`. Maven `-D` values take precedence, followed by environment variables, then the properties file.

| Property | Environment variable | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` |
| `headless` | `HEADLESS` | `true` |
| `app.url` | `APP_URL` | `https://www.saucedemo.com/` |
| `wait.seconds` | `WAIT_SECONDS` | `20` |
| `api.provider` | `API_PROVIDER` | `jsonplaceholder` (switch to `reqres` when available) |
| `api.base.url` | `API_BASE_URL` | derived from provider |
| `api.key` | `REQRES_API_KEY` | empty; sent only when set |
| `appium.server.url` | `APPIUM_SERVER_URL` | `http://127.0.0.1:4723` |
| `android.device.name` | `ANDROID_DEVICE_NAME` | `Android Emulator` |
| `android.app.path` | `ANDROID_APP_PATH` | empty; required for mobile |

ReqRes returned HTTP 200 without authentication when first checked, then began returning HTTP 429 during repeated validation. The default is therefore the live JSONPlaceholder fallback, with provider-specific assertions and status codes; it is not treated as ReqRes coverage. Run the ReqRes contract with `-Dapi.provider=reqres`; the API key remains configurable in case access policy changes. Do not put private keys in committed files. JSONPlaceholder is a different API contract, and tests validate its own fields/statuses when selected.

## Run Tests

```powershell
# All configured desktop tests: UI + API, Chrome headless by default
mvn clean test

# API tests only
mvn clean test -Papi-only

# UI scenarios only
mvn clean test -Pui-only

# Firefox UI (requires Firefox installed)
mvn clean test -Pui-only -Pfirefox

# Visible Chrome
mvn clean test -Pui-only -Dheadless=false

# Set an alternate app/API URL or API key
mvn clean test -Papi-only -Dapi.provider=reqres -Dapi.key=YOUR_KEY
```

Desktop tests use the public SauceDemo credentials `standard_user` / `secret_sauce`. UI coverage includes valid and invalid login, locked-out login, inventory page and product listing, adding/removing cart items, badge count, and logout.

### Android Mobile

The repository does not include an APK. Supply an APK path and start Appium with UiAutomator2 before running the mobile profile:

```powershell
appium driver install uiautomator2
appium

# In a second terminal; use a real APK path and the configured emulator/device name
mvn clean test -Pmobile `
	-Dandroid.app.path="C:\path\to\your-app.apk" `
	-Dandroid.device.name="Android Emulator" `
	-Dappium.server.url="http://127.0.0.1:4723"
```

The mobile smoke test launches the configured app, waits for an active Android activity and accessible UI hierarchy, focuses a login field if one exists, and quits the Appium session. Missing APK, emulator, or Appium configuration is reported as a mobile test failure; it is not included in the default desktop suite or CI.

## Reports and Screenshots

- Extent HTML report: `target/reports/extent-report.html`
- Cucumber HTML and JSON: `target/reports/cucumber.html` and `target/reports/cucumber.json`
- Log file: `target/reports/automation.log`
- Failed UI screenshots: `target/screenshots/`
- TestNG/Surefire output: `target/surefire-reports/`

## GitHub Actions

The workflow uses Temurin Java 17, Maven dependency caching, stable headless Chrome, API-only and UI-only jobs in sequence, and uploads separate report artifacts even if tests fail. It does not install or require an Android emulator.

## Troubleshooting

- `SessionNotCreatedException`: install/update Chrome or Firefox; Selenium Manager needs network access to resolve a browser driver.
- ReqRes `401`/`403`: provide a valid key with `-Dapi.key=...` or `REQRES_API_KEY`; the test will fail on the actual HTTP status rather than report a pass.
- Mobile test reports a missing APK: set `android.app.path` or `ANDROID_APP_PATH` to an existing APK.
- Appium cannot create a session: verify the Appium URL, emulator/device connection (`adb devices`), and installed UiAutomator2 driver.
- Keep Selenium and Appium versions aligned when upgrading either dependency. The Selenium Chrome DevTools module is pinned to the installed Chrome major version.

## Push to GitHub

From the project directory, create a new empty GitHub repository, then set its URL and push the current branch:

```powershell
git remote add origin https://github.com/<your-user>/<your-repository>.git
git add .
git commit -m "Complete hybrid UI API mobile test framework"
git push -u origin main
```

If `origin` is already configured for the cloned upstream repository, replace it with your repository using `git remote set-url origin https://github.com/<your-user>/<your-repository>.git` before pushing. Add any private API key as a GitHub Actions secret named `REQRES_API_KEY`, not to source control.
