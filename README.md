# Selenium Java TestNG Framework

An IntelliJ-ready Selenium 4 + TestNG framework with page objects, class-level parallel execution, configurable waits, environment-based properties, retry, Allure, and GitHub Actions.

## Run locally

Requirements: JDK 17 or newer, Chrome or Firefox, and network access on the first Maven Wrapper run. Open this folder or `pom.xml` in IntelliJ and allow Maven to import the project.

PowerShell:

```powershell
.\mvnw.cmd clean test
```

macOS/Linux:

```sh
./mvnw clean test
```

The default test uses the public CURA demo site with its demo credentials. Generate and open the Allure report with `mvnw.cmd allure:serve` on Windows or `./mvnw allure:serve` on macOS/Linux. Allure results and screenshots are written under `target/`.

Page-object operations create named Allure steps through `AllureLogger`, including navigation, form entry, submit, and heading validation. The TestNG data provider reports only the selected environment label; username and password are read inside the test and are not passed as reported test parameters or included in step names.

## Configuration

Edit [framework.properties](src/main/resources/framework.properties). Required per environment are `<environment>.baseUrl`, `<environment>.username`, and `<environment>.password`; `environment` selects `QA`, `STG`, or `PROD`. `FrameworkConfig.getOptionalEnvironmentValue("token")` reads the token when used, but permits it to be blank for applications that do not need one. The example STG/PROD entries are placeholders and must be replaced before selecting those environments.

The same values can be overridden without editing the file. System properties take precedence over environment variables, which take precedence over the properties file. For example:

```powershell
 $env:TEST_ENV = "QA"
 $env:QA_USERNAME = "your-test-user"
 $env:QA_PASSWORD = "your-test-password"
 .\mvnw.cmd clean test -Dheadless=true -Dmax.retries=2
```

Other settings in the file include `browser`, `headless`, `max.retries`, `wait.implicit.seconds`, `wait.explicit.seconds`, `wait.fluent.seconds`, `wait.polling.milliseconds`, and `autoit.executable`. Keep implicit wait at zero when using explicit/fluent waits together; nonzero implicit waits can compound explicit wait durations.

## GitHub Actions setup

The workflow is [.github/workflows/selenium-tests.yml](.github/workflows/selenium-tests.yml). It runs on pushes to `main`/`master`, pull requests, or manual dispatch using Ubuntu, Java 17, and Chrome.

Configure these repository values under **Settings > Secrets and variables > Actions**:

- Variable `TEST_ENV`: `QA` (or `STG`/`PROD`; corresponding properties must be configured).
- Variables `QA_BASE_URL`, `STG_BASE_URL`, and `PROD_BASE_URL`: optional endpoint overrides; unset variables fall back to `framework.properties`.
- Secrets `QA_USERNAME`/`QA_PASSWORD`, `STG_USERNAME`/`STG_PASSWORD`, and `PROD_USERNAME`/`PROD_PASSWORD`: optional per-environment credential overrides. QA also accepts the aliases `CURA_USERNAME` and `CURA_PASSWORD`.
- Optional secrets `QA_TOKEN`, `STG_TOKEN`, and `PROD_TOKEN`: per-environment token values for applications that need one.

For simplest QA demo execution, no secrets are required because the public demo credentials are already in the properties file. Use GitHub Secrets for private test accounts. The workflow uploads `target/allure-results` as an artifact; create an HTML report locally with `.\mvnw.cmd allure:serve` on Windows or `./mvnw allure:serve` on Linux/macOS.

## Parallel execution and locators

TestNG is configured with `parallel="classes"` and `thread-count="3"`; add multiple test classes to `testng.xml` to use multiple workers. Data-provider rows remain sequential within each class. `DriverManager` is a synchronized Singleton for driver lifecycle, with one `ThreadLocal<WebDriver>` per worker. The singleton object is shared; browser sessions are not.

The page objects use `private static final By` locators. Selenium `By` locator values are immutable, so sharing them between class-parallel tests is safe. Do not store a `WebElement` statically: elements belong to a specific driver/page and can become stale or cross test boundaries.

Retry is applied to test methods through the `RetryTransformer` `IAnnotationTransformer`, registered as a TestNG XML listener. `max.retries` comes from properties or `-Dmax.retries`.

## Waits and utilities

`WaitUtils` owns explicit and fluent wait construction; `WebActions` delegates its UI actions and visible-element waits to it. `WebActions.findWithImplicitWait` uses the implicit wait configured on the driver. Fluent timeout and polling values are properties-driven; page objects receive the configured explicit timeout through `BasePage`.

`ExcelReader.readSheet(Path, sheetName)` uses straightforward loops to map header cells to row values. `CsvReader` reads CSV records, `ScreenshotUtils` saves captures, and `StringUtils` contains immutable assertion text safe for parallel access.

## AutoIt upload (Windows only)

Install AutoIt and set `autoit.executable` in `framework.properties` to the machine's `AutoIt3.exe` path. Before calling `WebActions.uploadFileUsingAutoIt("testuploadFile.txt")`, the test must trigger the browser's file chooser. The helper resolves relative names under `src/test/resources/testData/` and runs `src/test/resources/autoit/uploadFile.au3` to enter the full path and submit the dialog. `testuploadFile.txt` is the included sample. This helper is Windows-only and is not invoked by the Ubuntu GitHub Actions job.