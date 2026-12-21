# Shopping cart

This is a plain Java Maven project. No application server, database or browser is required.

## Setup and test

Install a JDK (17 or newer) and Apache Maven, and put both on your PATH.
From the folder containing pom.xml, run the following commands in PowerShell.

```powershell
java -version
javac -version
mvn -version
mvn test
```

The first run downloads dependencies from Maven Central. Maven uses Java 17
source and target settings. The suite was verified on JDK 21 with Maven 3.10.0.
The local JDK rejected the compiler's release flag, so the build does not
enforce Java 17 API availability when compiling on a newer JDK.

[The Maven configuration](pom.xml) uses Cucumber Java and the Cucumber
JUnit Platform engine 7.20.1, JUnit Platform Suite and JUnit Jupiter 5.11.4
(managed by the JUnit BOM). [RunCucumberTest](src/test/java/labterminal/RunCucumberTest.java)
discovers features under the features classpath resource and step definitions
in the labterminal package. Surefire writes reports to target/surefire-reports.

## Running scenarios by tag

Run these PowerShell commands from the project root. The runner selection
keeps the separate JUnit addition test out of the filtered runs.

```powershell
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@smoke"
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@regression"
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@negative"
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=not @negative"
```

| Filter | Scenarios executed |
| --- | ---: |
| @smoke | 5 |
| @regression | 19 |
| @negative | 5 |
| not @negative | 15 |

All cart scenarios inherit @regression. Smoke and negative scenarios are
subsets. The exclusion command also includes the untagged addition scenario.
Surefire counts filtered scenarios as skipped. The full build runs 19 cart
scenarios, the original addition scenario and one JUnit Jupiter test.

## Cucumber reports

[Open the saved full HTML report](docs/cucumber.html) locally in a browser
or inspect the [JSON report](docs/cucumber.json). These cover the 20 Cucumber
scenarios. Surefire reports the standalone Jupiter test separately.

[JUnit Platform defaults](src/test/resources/junit-platform.properties)
exclude @ignore, disable parallel execution and enable console, HTML and JSON
output. Each run replaces the reports under target. Refresh the saved copies
after a successful full run with these commands.

```powershell
mvn clean test
Copy-Item target/cucumber.html docs/cucumber.html
Copy-Item target/cucumber.json docs/cucumber.json
```

## Test screenshots

### Full suite

All 20 Cucumber scenarios passed. Maven also ran the separate JUnit test,
for 21 passing tests overall.

![Full Cucumber report with 20 passing scenarios](docs/cucumber.png)

### Smoke tag

All five scenarios selected by the @smoke command passed.

![Smoke report with five passing scenarios and the smoke tags visible](docs/smoke.png)

## How the cart tests work

[cart.feature](src/test/resources/features/cart.feature) groups examples by
Rule. The eight checkout rows use real catalogue items to reach each subtotal.
In the examples, "none" means no code or no expected error.

- [CartHooks](src/test/java/labterminal/CartHooks.java) creates a new cart before
  each @cart scenario. The Background verifies it is empty. Failed steps attach
  the scenario location and cart amounts. The final hook clears the state and
  fails the test if a rejection was never checked.
- PicoContainer injects one [World](src/test/java/labterminal/World.java) per
  scenario into the hooks and both step classes. It holds the cart, latest
  summary and any exception caught during a When action.
- [CartSteps](src/test/java/labterminal/CartSteps.java) reads item and quantity
  columns with DataTable.asMaps() and calls [shop.Cart](src/main/java/shop/Cart.java).
- [CheckoutSteps](src/test/java/labterminal/CheckoutSteps.java) compares exact
  rejection messages and uses the custom {money} type to convert dollar amounts
  to cents for discounted subtotals, shipping and totals.

## Cart rules and assumptions

Prices and totals use integer cents. Shipping is free for an empty cart or
a discounted subtotal of at least $50. Otherwise it costs $5.

Removing an item removes all its units. The ten-unit limit applies separately
to each product. An excessive quantity returns "Quantity cannot exceed 10"
and leaves the cart unchanged.

Only one discount applies at a time. A valid code replaces the previous code.
SAVE20 below $100 returns "Invalid code". Removing items that bring the
subtotal below $100 clears SAVE20. Emptying the cart clears the discount.

## Before implementing the steps

The first Maven run with cart.feature reported 15 undefined scenarios.
The [full Maven output](docs/undefined-steps.log) contains all generated
snippets. The image below captures the first scenario from that saved output.

![Cucumber generated Given, When and Then snippets](docs/undefined-steps.png)
