@cart @regression
Feature: Shopping cart
  As a shopper I want to check my items and see what I will pay
  after discounts and shipping before placing my order.

  Background:
    Given my cart is empty

  Rule: Each product has its own quantity of up to ten units

    @smoke
    Scenario: Add one item
      When I add 1 unit of "Pen"
      Then my cart contains 1 unit of "Pen"

    Scenario: Adding the same item twice increases its quantity
      Given I have 2 units of "Notebook" in my cart
      When I add 3 units of "Notebook"
      Then my cart contains 5 units of "Notebook"

    @negative
    Scenario: Zero units cannot be added
      When I add 0 units of "Pen"
      Then I see the error "Quantity must be at least 1"
      And my cart does not contain "Pen"

    @negative
    Scenario: An eleventh unit is refused
      Given I have 10 units of "Pen" in my cart
      When I add 1 unit of "Pen"
      Then I see the error "Quantity cannot exceed 10"
      But my cart still contains 10 units of "Pen"

  Rule: Removing a product removes all its units

    @smoke
    Scenario: Removing an item leaves the other items unchanged
      Given I have 2 units of "Pen" in my cart
      And I have 1 unit of "Notebook" in my cart
      When I remove "Pen"
      Then my cart contains 1 unit of "Notebook"
      And the subtotal is $5.00

    @negative
    Scenario: A removed item no longer appears in the cart
      Given I have 1 unit of "Backpack" in my cart
      When I remove "Backpack"
      Then my cart does not contain "Backpack"
      And the total is $0.00

  Rule: The subtotal includes every unit in the cart

    @smoke
    Scenario: An empty cart costs nothing
      When I review my cart
      Then the total is $0.00

    Scenario: The subtotal includes every unit of each item
      When the customer adds these items
        | item       | quantity |
        | Pen        | 2        |
        | Notebook   | 3        |
        | Backpack   | 1        |
        | Headphones | 1        |
      Then the subtotal is $119.00

  Rule: Shipping is free from $50 after discounts

    @smoke
    Scenario: Shipping costs five dollars below the free shipping threshold
      Given I have 1 unit of "Backpack" in my cart
      When I review my cart
      Then shipping costs $5.00
      And the total is $45.00

    @smoke
    Scenario: Shipping is free at exactly fifty dollars
      Given I have 1 unit of "Backpack" in my cart
      And I have 2 units of "Notebook" in my cart
      When I review my cart
      Then shipping costs $0.00
      And the total is $50.00

    Scenario: SAVE10 applies even to a small purchase
      Given I have 1 unit of "Pen" in my cart
      When I apply "SAVE10"
      Then the discounted subtotal is $1.80
      And the total is $6.80

    Scenario Outline: Checkout with <code> on a <subtotal> basket
      Given my cart contains these items
        | item     | quantity    |
        | Backpack | <backpacks> |
        | Notebook | <notebooks> |
        | <extra>  | <units>     |
      When I check out with "<code>"
      Then the subtotal is <subtotal>
      And the checkout error is "<error>"
      And the discounted subtotal is <discounted>
      And shipping costs <shipping>
      And the total is <total>

      Examples: Orders with and without discounts
        | backpacks | notebooks | extra    | units | code   | subtotal | error | discounted | shipping | total  |
        | 1         | 1         | Pen      | 2     | none   | $49.00   | none  | $49.00     | $5.00    | $54.00 |
        | 1         | 1         | Notebook | 1     | none   | $50.00   | none  | $50.00     | $0.00    | $50.00 |
        | 1         | 1         | Notebook | 1     | SAVE10 | $50.00   | none  | $45.00     | $5.00    | $50.00 |
        | 1         | 2         | Pen      | 3     | SAVE10 | $56.00   | none  | $50.40     | $0.00    | $50.40 |
        | 2         | 2         | Pen      | 5     | SAVE20 | $100.00  | none  | $80.00     | $0.00    | $80.00 |
        | 2         | 2         | Pen      | 6     | SAVE20 | $102.00  | none  | $81.60     | $0.00    | $81.60 |

      @negative
      Examples: Refused codes leave the order unchanged
        | backpacks | notebooks | extra | units | code    | subtotal | error        | discounted | shipping | total   |
        | 2         | 1         | Pen   | 7     | SAVE20  | $99.00   | Invalid code | $99.00     | $0.00    | $99.00  |
        | 2         | 2         | Pen   | 5     | UNKNOWN | $100.00  | Invalid code | $100.00    | $0.00    | $100.00 |
