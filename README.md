# Selenium + Cucumber + TestNG (Maven) – Project Guide

This project runs Cucumber `.feature` files using **TestNG** and **Maven Surefire**, drives the browser with **Selenium**, and generates Cucumber HTML/JSON reports under `target/`.

## How the code runs

1. **Maven** executes the `test` phase (`mvn test`).
2. **Surefire** is configured to use `src/test/resources/testng.xml`.
3. **TestNG** runs the class listed in `testng.xml`: `TestRunner`.
4. `src/test/java/TestRunner.java` extends `AbstractTestNGCucumberTests`, which boots **Cucumber**.
5. Cucumber:
   - Loads all `.feature` files from `src/test/resources/features`
   - Finds step definitions in the `stepDefinitions` package (`glue = "stepDefinitions"`)
   - Executes matching Java methods for each step (`@Given/@When/@Then`)
6. Reports are written by the Cucumber plugins configured in `TestRunner`:
   - `target/cucumber-report.html`
   - `target/cucumber-report.json`

## Run tests

### Option A: Maven (recommended)

```bash
mvn test
```

Outputs:
- Report: `target/cucumber-report.html`
- JSON: `target/cucumber-report.json`

### Option D: Docker (containerized run)

Build the image:
```bash
docker build -t selenium-automation .
```

Run the suite (headless Chrome):
```bash
docker run --rm -t selenium-automation
```

If you want the generated `target/` reports on your host:
```bash
docker run --rm -t -v "$PWD/target:/app/target" selenium-automation
```

### Option B: IntelliJ (TestNG)

- Open `src/test/java/TestRunner.java`
- Right-click → `Run 'TestRunner'`

Tip: Make sure the run configuration is **TestNG** (not JUnit).

### Option C: Run from a feature file (IntelliJ)

If you have the IntelliJ Cucumber plugin:
- Open a `.feature` file (e.g. `src/test/resources/features/login.feature`)
- Click the green run icon next to a Scenario/Feature

This still uses a Cucumber runner behind the scenes; `.feature` files are not executable on their own without a runner/framework.

## Project layout

- `pom.xml` – Dependencies and Maven Surefire configuration
- `src/test/resources/testng.xml` – TestNG suite that points to the Cucumber runner class
- `src/test/java/TestRunner.java` – Cucumber runner (features/glue/plugins configuration)
- `src/test/resources/features/` – Gherkin feature files
- `src/test/java/stepDefinitions/` – Step definition implementations (Selenium code lives here today)

## Where to update for future changes

### Add new tests

- Add a new feature file under `src/test/resources/features/` (e.g. `search.feature`)
- Add/extend step definitions under `src/test/java/stepDefinitions/`

### Change which features run

Update `features` in `src/test/java/TestRunner.java`:
- Run all features: `features = "src/test/resources/features"`
- Run a single feature: `features = "src/test/resources/features/login.feature"`

### Run a subset (tags)

Add tags in feature files, e.g.:
```gherkin
@smoke
Scenario: login successfully
  Given ...
```

Then update `src/test/java/TestRunner.java`:
- Add `tags = "@smoke"` to `@CucumberOptions`

### Change report output

Update `plugin = { ... }` in `src/test/java/TestRunner.java`.

Current outputs:
- `html:target/cucumber-report.html`
- `json:target/cucumber-report.json`

### Change the suite entry point

Update `src/test/resources/testng.xml` if you rename the runner class or move it into a package.

### Update dependency versions

Update versions in `pom.xml` properties:
- `cucumber.version`
- `selenium.version`
- `testng.version`

## Common issues / troubleshooting

### “Couldn't create parent directories … target/cucumber-report … is a file”

If there is a file named `target/cucumber-report`, it blocks creating a directory with the same name.
This project writes reports as files (`target/cucumber-report.html`), so it avoids that collision.

### ChromeDriver / browser startup errors

Your step definitions create `new ChromeDriver()`. This requires:
- Google Chrome installed
- Selenium Manager to locate/download a compatible driver (may require network access)

For Docker runs this project sets headless mode via `-Dheadless=true` / `HEADLESS=true` and adds container-friendly Chrome flags (`--no-sandbox`, `--disable-dev-shm-usage`).

If you see driver-related errors, share the exact message and we can adjust the setup (e.g., pinned driver, WebDriverManager, remote driver, etc.).
