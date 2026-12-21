package labterminal;

import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class CheckoutSteps {
    private final World world;

    public CheckoutSteps(World world) {
        this.world = world;
    }

    @ParameterType("[$][0-9]+[.][0-9]{2}")
    public int money(String amount) {
        return new BigDecimal(amount.substring(1)).movePointRight(2).intValueExact();
    }

    @When("I review my cart")
    public void review() {
        world.summary = world.cart.review();
    }

    @When("I apply {string}")
    public void apply(String code) {
        world.attempt(() -> world.cart.applyDiscount(code));
    }

    @When("I check out with {string}")
    public void checkout(String code) {
        if ("none".equals(code)) {
            review();
        } else {
            apply(code);
        }
    }

    @Then("I see the error {string}")
    public void rejected(String expected) {
        assertNotNull(world.error, "Expected the cart to reject the action");
        String actual = world.error.getMessage();
        world.error = null;
        assertEquals(expected, actual);
    }

    @Then("the checkout error is {string}")
    public void checkError(String expected) {
        if ("none".equals(expected)) {
            assertNull(world.error);
        } else {
            rejected(expected);
        }
    }

    @Then("the subtotal is ${double}")
    public void subtotal(double dollars) {
        assertEquals(BigDecimal.valueOf(dollars).movePointRight(2).intValueExact(),
                world.summary.subtotal());
    }

    @Then("the discounted subtotal is {money}")
    public void discountedSubtotal(int cents) {
        assertEquals(cents, world.summary.discountedSubtotal());
    }

    @Then("shipping costs {money}")
    public void shipping(int cents) {
        assertEquals(cents, world.summary.shipping());
    }

    @Then("the total is {money}")
    public void total(int cents) {
        assertEquals(cents, world.summary.total());
    }
}
