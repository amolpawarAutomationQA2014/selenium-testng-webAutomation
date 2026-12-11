# Selenium TestNG Framework: Interview Answers

## 1. Explain the automation framework and its integrations

I built a Java-based UI automation framework using Selenium WebDriver 4, TestNG, and Maven. It uses the Page Object Model: test classes describe the scenario, and page classes own the locators and actions for each application screen. Shared browser operations, such as clicking, typing, navigation, dropdown selection, and frame interactions, are in `WebActions`.

The framework uses object-oriented design through a shared abstract `BasePage` and concrete page objects. `DriverManager` is a synchronized Singleton for managing driver lifecycle, while a `ThreadLocal<WebDriver>` gives each TestNG worker its own browser session. This lets the framework support class-level parallel execution without sharing browser state between workers. The suite is configured with `parallel="classes"`; the demo currently has one test class, so multiple classes would be needed to demonstrate concurrent execution.

For synchronization, `WaitUtils` provides explicit and fluent waits, while the implicit wait is configured on the driver. Timeout values and other runtime settings are stored in `framework.properties` and can be overridden with environment variables or Maven system properties.

TestNG handles suite execution, parameterization, and retry. A data provider supplies only the selected environment label to the test, not the credentials. The test reads its username and password from configuration when it executes. A TestNG `IAnnotationTransformer`, registered in `testng.xml`, applies the retry analyzer rather than putting retry configuration on each test method.

Allure is integrated for test results and failure evidence. Page-object methods add named steps through `AllureLogger`, so the report describes actions like navigating, entering credentials, submitting the login form, and checking the appointment heading. The logger records step names only; credentials are not used in step names or passed as test parameters. A TestNG listener captures a screenshot on failure and attaches it to Allure.

Utilities include Excel and CSV readers and screenshot support. The Excel reader uses simple loops to map header cells to row values. There is also an AutoIt helper for Windows file-upload dialogs; it is optional and is not part of the Ubuntu CI run.

Maven and the Maven Wrapper provide dependency management and a consistent way to run the build without requiring a globally installed Maven. GitHub Actions provides CI execution.

## 2. Explain the framework structure

1. **Build and configuration:** `pom.xml` defines Selenium, TestNG, Allure, and utility dependencies. `mvnw` and `mvnw.cmd` let contributors run Maven on Linux/macOS and Windows. `framework.properties` holds environment URLs, test credentials, browser mode, retry count, wait timeouts, and AutoIt's executable path.

2. **Driver lifecycle:** `DriverFactory` creates Chrome or Firefox and applies configured options. `DriverManager` is the synchronized Singleton, and its thread-local storage keeps each parallel worker's WebDriver separate. `BaseTest` starts and quits the driver around each test.

3. **Reusable browser and wait behavior:** `WebActions` provides common Selenium actions. It delegates wait construction to `WaitUtils`, which centralizes explicit and fluent waits. The implicit wait is configured when the driver is created.

4. **Page objects:** `BasePage` holds the shared driver and actions. Each application screen has its own page class. For example, `HomePage` navigates and opens the login page, `LoginPage` enters credentials and submits, and `AppointmentPage` reads and validates the heading. Locators are `private static final By` values; these immutable locators can be shared safely, unlike `WebElement` instances.

5. **Tests and TestNG:** Tests live under `src/test/java`. The demo appointment test uses a data provider for the environment label, loads credentials internally, and exercises the page objects. `testng.xml` registers the listeners and configures class-level parallel execution. Add more test classes to the suite to make use of multiple workers.

6. **Reporting and utilities:** `AllureLogger` adds readable steps, and the listener attaches screenshots when a test fails. Utilities provide Excel, CSV, and screenshot support. The AutoIt script and sample `testuploadFile.txt` are under test resources for Windows upload testing.

7. **CI:** The GitHub Actions workflow checks out the repository, sets up Java and Chrome, runs the Maven Wrapper, and uploads Allure results as an artifact.

## 3. How do you execute scripts on GitHub Actions?

The workflow is `.github/workflows/selenium-tests.yml`. It runs for pushes to `main` or `master`, pull requests, and manual `workflow_dispatch`. It uses an Ubuntu runner, installs Temurin Java 17 and Chrome, and invokes the Maven Wrapper in headless mode:

```sh
./mvnw --batch-mode clean test -Dtest.env="$TEST_ENV" -Dheadless=true