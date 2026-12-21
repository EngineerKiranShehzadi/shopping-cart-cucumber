package labterminal;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CartSteps {
    private final World world;

    public CartSteps(World world) {
        this.world = world;
    }

    @Given("my cart is empty")
    public void emptyCart() {
        assertEquals(0, world.cart.review().subtotal());
    }

    @Given("I have {int} unit(s) of {string} in my cart")
    public void alreadyInCart(int quantity, String item) {
        world.cart.add(item, quantity);
    }

    @Given("my cart contains these items")
    public void loadItems(DataTable items) {
        for (var row : items.asMaps()) {
            world.cart.add(row.get("item"), Integer.parseInt(row.get("quantity")));
        }
    }

    @When("the customer adds these items")
    public void addItems(DataTable items) {
        world.attempt(() -> loadItems(items));
    }

    @When("I add {int} unit(s) of {string}")
    public void add(int quantity, String item) {
        world.attempt(() -> world.cart.add(item, quantity));
    }

    @When("I remove {string}")
    public void remove(String item) {
        world.attempt(() -> world.cart.remove(item));
    }

    @Then("my cart (still )contains {int} unit(s) of {string}")
    public void quantity(int expected, String item) {
        assertEquals(expected, world.cart.quantityOf(item));
    }

    @Then("my cart does not contain {string}")
    public void absent(String item) {
        assertEquals(0, world.cart.quantityOf(item));
    }
}
