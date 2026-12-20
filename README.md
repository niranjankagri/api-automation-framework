# api-automation-framework

[![Tests](https://github.com/niranjankagri/api-automation-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/niranjankagri/api-automation-framework/actions/workflows/tests.yml)

A REST API test automation framework built with **Java**, **REST Assured** and **TestNG**, testing the public [JSONPlaceholder](https://jsonplaceholder.typicode.com) API.

This is the 2024 version of the framework. The refactored, up-to-date version lives in [api-automation](https://github.com/niranjankagri/api-automation).

## Tech stack

| | |
|---|---|
| Language | Java 17 |
| Build | Maven |
| HTTP client | REST Assured 6.2.0 |
| Test runner | TestNG 7.12.0 |
| JSON mapping | Jackson 2.22.4, org.json |
| Reports | ExtentReports 5.1.2 (Spark), Allure 3.0.0 (TestNG adapter), custom TestNG emailable report |
| Logging | Log4j2 2.26.1 |
| Test data | properties file, Datafaker for random text |
| CI | GitHub Actions (JDK 17) |

## Project structure

```
api-automation-framework
├── pom.xml
├── .github/workflows/tests.yml        GitHub Actions: runs ci-testng.xml on every push
├── testng.xml                         Suite "TypicodeTestSuite" + custom report listener
├── ci-testng.xml                      Same suite without the report-demo tests (used by CI)
└── src
    ├── main/java/com/typicode
    │   ├── builder        RequestBuilder (GET/POST/PUT/PATCH/DELETE), ResponseBuilder (status, body, JSON → objects)
    │   ├── constants      URL (base URL + endpoints), StatusCode
    │   ├── manager        Manager (entry point) + UserManager, PostManager, CommentManager
    │   ├── response       User, Post, Comment (POJOs)
    │   ├── testdata       BaseTest (Extent report setup), TestDataLoader
    │   ├── testng/report  TestListener (custom emailable HTML report)
    │   └── utils          PropertiesReader, JsonHelper, Util (logging, email regex, random words)
    ├── main/resources     log4j2.properties (console + applog.txt logging)
    ├── resources          data.properties, extent-config.xml, report template
    └── test/java/com/typicode/tests/TypicodeTest.java
```

## How it works

Tests never touch HTTP code directly. They call a **manager** for the resource they need:

```java
User user = Manager.getUserManager().getUserByUserName(getUsername());
List<Post> posts = Manager.getPostManager().getAllPostsOfUserByUserId(user.getId());
List<Comment> comments = Manager.getCommentManager().getAllCommentsOnPostsByPostId(posts);
```

Each manager builds the request with `RequestBuilder`, checks the status code, and maps the JSON response to POJOs with `ResponseBuilder`. Every request and status check is logged to the console, `applog.txt` and the Extent report.

## Tests

`TypicodeTest` contains 14 tests:

| Area | Tests |
|---|---|
| Users | get all users, get user by username |
| Posts | get all posts, get posts by user id, create (POST), update (PUT and PATCH), delete |
| Comments | get all comments, get comments by post id |
| Main scenario | `tc207_validateEmailFormatOnComments`: find the user by username → fetch their posts → fetch every comment on those posts → soft-assert that each email is valid |
| Report demo | `passTest`, `failTest`, `skipTest`: show the pass/fail/skip layouts in the reports (`failTest` always fails and `skipTest` always skips, on purpose) |

JSONPlaceholder fakes write operations: POST, PUT, PATCH and DELETE return realistic responses but nothing is stored. They do echo the JSON they were sent, so the write tests compare the title, body and user id in the response with the request; a status code alone would also pass when the server ignores the body.

Every real test starts with its case ID (`tc201_...`, description `[TC-201] ...`); TC-201 to TC-211 are written out for a manual run in [docs/manual-test-cases.md](docs/manual-test-cases.md).

## Running the tests

Requirements: JDK 17 or newer and Maven.

Run from the project root (config files are read relative to the working directory):

```bash
mvn clean test
```

To run only the real tests, without the three report-demo tests (`passTest`, `failTest`, `skipTest`, group `demo`), use the CI suite. GitHub Actions runs exactly this on every push and pull request, and keeps the Extent, custom emailable and Allure results as an artifact:

```bash
mvn clean test -DsuiteXmlFile=ci-testng.xml
```

The artifact is called **test-reports**; [Automation Coverage & Quality Intelligence](https://github.com/niranjankagri/automation-coverage-quality-intelligence) reads its Allure results for its cross-repository dashboard.

CI also runs every Monday at 22:30 UTC without a code change, so a broken dependency or a change outside the repository shows up within a week. Dependabot proposes dependency and GitHub Actions updates once a month (minor and patch updates grouped, major versions as separate pull requests).

`main` is protected by a ruleset: every change goes through a pull request, and this CI job must pass before it is merged.

Test data lives in `src/resources/data.properties`:

```properties
username=Samantha
```

## Reports

| Report | Location |
|---|---|
| Extent report | `test-output/STMExtentReport.html` |
| Custom TestNG emailable report | `target/surefire-reports/custom-emailable-report.html` |
| TestNG default report | `target/surefire-reports/index.html` |
| Allure results | `allure-results/` (view with `allure serve allure-results`) |
| Log file | `applog.txt` |

### Extent report

Every test with its status, and each request, status check and result step by step.

![Extent report](docs/images/extent-report.png)

### Allure report

Overview with the pass rate, suite results and defect categories.

![Allure report](docs/images/allure-report.png)

The screenshots come from a full run: 12 tests passed, plus `failTest` and `skipTest`, which fail and skip on purpose to show those layouts.

## Adding a new endpoint

1. Add the path to `constants/URL`.
2. Add a POJO for the response in `response/`.
3. Add a manager in `manager/` that uses `RequestBuilder` and `ResponseBuilder`.
4. Expose it through a static getter in `Manager`.
5. Write the test in `TypicodeTest` (or a new class that extends `BaseTest`) and add it to `testng.xml`.

## License

[MIT](LICENSE)
