package labterminal;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdditionSteps {
    private int result;

    @When("I add {int} and {int}")
    public void add(int first, int second) {
        result = Math.addExact(first, second);
    }

    @Then("the result is {int}")
    public void checkResult(int expected) {
        assertEquals(expected, result);
    }
}
