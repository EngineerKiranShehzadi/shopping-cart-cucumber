package labterminal;

import shop.Cart;

public class World {
    Cart cart;
    Cart.Summary summary;
    IllegalArgumentException error;

    void attempt(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException rejection) {
            error = rejection;
        }
        summary = cart.review();
    }
}
