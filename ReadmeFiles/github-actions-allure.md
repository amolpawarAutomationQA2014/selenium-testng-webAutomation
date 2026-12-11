# GitHub Actions and Allure Reporting

## 1. Run the Selenium job when code is pushed to `main`

The workflow is stored in `.github/workflows/selenium-tests.yml`. GitHub automatically detects workflow files in this directory.

The `push` trigger runs the workflow when code is pushed to `main` or `master`. The other triggers run it for pull requests or allow a manual run from the GitHub Actions page.

```yaml
on:
  push:
    branches: [main, master]
  pull_request:
  workflow_dispatch:
```

The test job runs on an Ubuntu runner. It checks out the repository, installs Java and Chrome, makes the Maven Wrapper executable, and runs the TestNG suite in headless mode:

```yaml
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - name: Check out repository
        uses: actions/checkout@v4

      - name: Set up Java
        uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: '17'
          cache: maven

      - name: Set up Chrome
        uses: browser-actions/setup-chrome@v1

      - name: Make Maven Wrapper executable
        run: chmod +x ./mvnw

      - name: Run TestNG suite
        run: ./mvnw --batch-mode clean test -Dtest.env="$TEST_ENV" -Dheadless=true
```

The `chmod` step is important on Linux because the `mvnw` script needs execute permission. The Maven Wrapper uses the Maven version specified in `.mvn/wrapper/maven-wrapper.properties`.

Environment URLs and credentials can be supplied through GitHub Actions Variables and Secrets. Store credentials as Secrets rather than committing them to the repository.

## 2. Generate and upload the Allure report

The Allure TestNG integration writes raw test results to `target/allure-results`. After the tests finish, the Allure Maven plugin generates an HTML report:

```yaml
      - name: Generate Allure HTML report
        if: ${{ always() && hashFiles('target/allure-results/*') != '' }}
        run: ./mvnw --batch-mode allure:report
```

`always()` allows report generation even when a test fails. `hashFiles` checks that Allure result files exist before trying to generate the report.

The workflow uploads the generated HTML report and raw results as GitHub Actions artifacts:

```yaml
      - name: Upload Allure HTML report
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-html-report
          path: target/site/allure-maven-plugin/
          if-no-files-found: warn
          retention-days: 14

      - name: Upload raw Allure results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-results
          path: target/allure-results/
          if-no-files-found: ignore
          retention-days: 14
```

To view the report, open the completed workflow run, download the `allure-html-report` artifact, extract the ZIP, and open `index.html` in a browser. This artifact-based approach does not require GitHub Pages.

## Optional: Publish the report with GitHub Pages

A separate deployment job can publish the generated HTML report using GitHub Pages. It downloads the `allure-html-report` artifact from the test job, uploads it as a Pages artifact, and deploys it.

GitHub Pages must be available and enabled for the repository. The workflow also needs `pages: write` and `id-token: write` permissions.

If Pages is unavailable for the repository's plan or visibility, the deployment job may be skipped or fail during Pages setup. In that case, keep using the downloadable Actions artifact. Before publishing a report publicly, check that it contains no sensitive screenshots, credentials, or test data.

## Workflow summary

1. A push to `main` or `master` triggers the workflow.
2. GitHub starts an Ubuntu runner and sets up Java and Chrome.
3. Maven Wrapper runs the Selenium/TestNG suite.
4. The Allure Maven plugin generates an HTML report from the test results.
5. GitHub Actions uploads the HTML report and raw results as artifacts.
6. If GitHub Pages is enabled and permitted, an optional job can publish the report as a website.