package labterminal;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import shop.Cart;

public class CartHooks {
    private final World world;

    public CartHooks(World world) {
        this.world = world;
    }

    @Before("@cart")
    public void start() {
        world.cart = new Cart();
    }

    @AfterStep("@cart")
    public void reportFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.attach("Failed: " + scenario.getName() + " at " + scenario.getUri()
                    + ":" + scenario.getLine() + " | " + world.cart.review(),
                    "text/plain", "Cart at failure (cents)");
        }
    }

    @After("@cart")
    public void finish() {
        IllegalArgumentException unexpected = world.error;
        world.cart = null;
        world.summary = null;
        world.error = null;
        if (unexpected != null) {
            throw unexpected;
        }
    }
}
