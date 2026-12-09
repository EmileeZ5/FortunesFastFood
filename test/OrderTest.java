// Tests for the scoring logic in Order.java.
//
// Dependency-free on purpose: run with plain `java`, no build tool needed.
//   javac -d bin src/*.java
//   javac -cp bin -d bin test/*.java
//   java -Djava.awt.headless=true -cp bin OrderTest
//
// Run from the project's top-level folder (the game loads assets by relative path).

public class OrderTest {

    private static int passed = 0;
    private static int failed = 0;

    // ---- tiny assertion helpers ------------------------------------------

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static void assertNear(String name, double expected, double actual) {
        check(name + " (expected " + expected + ", got " + actual + ")",
                Math.abs(expected - actual) < 1e-6);
    }

    // ---- helpers to build orders -----------------------------------------

    // Tutorial order: burger "B02140" (bottom bun, 2, patty, 4, top bun), drink type 2
    private static Order tutorialOrder(int timeNeeded) {
        return new Order("Test", new String[] { "B02140", "D2" }, null, timeNeeded);
    }

    // A burger assembled the way AssemblyStation builds it. "05130" is the
    // perfect build for "B02140": the stored string is reversed and topping
    // digits are shifted by one when scoring.
    private static Burger burger(String assembled, int cook, boolean meatPlaced) {
        Burger b = new Burger();
        b.itemsAssembled = assembled;
        b.cook = cook;
        b.meatPlaced = meatPlaced;
        return b;
    }

    private static Drink drink(int type) {
        Drink d = new Drink();
        d.type = type;
        return d;
    }

    // ---- cook score ------------------------------------------------------

    static void cookScore() {
        Order o = tutorialOrder(27);

        o.itemsSubmitted[0] = burger("05130", 10, true);
        assertNear("cook score is 100 at the ideal cook time", 100, o.calculateCookScore());

        o.itemsSubmitted[0] = burger("05130", 5, true);
        assertNear("undercooked burger scores partial credit", 50, o.calculateCookScore());

        o.itemsSubmitted[0] = burger("05130", 15, true);
        assertNear("overcooked burger scores partial credit", 50, o.calculateCookScore());

        o.itemsSubmitted[0] = burger("05130", 21, true);
        assertNear("burnt burger (cook >= 21) scores 0", 0, o.calculateCookScore());

        o.itemsSubmitted[0] = burger("05130", 10, false);
        assertNear("missing patty scores 0", 0, o.calculateCookScore());
    }

    // ---- placement score -------------------------------------------------

    static void placementScore() {
        Order o = tutorialOrder(27);

        o.itemsSubmitted[0] = burger("00", 10, true);
        assertNear("bun-only burger has placement score 0", 0, o.calculatePlacementScore());

        Burger b = burger("05130", 10, true);
        o.itemsSubmitted[0] = b;
        assertNear("perfectly placed toppings score 100", 100, o.calculatePlacementScore());

        b.toppingAccuracy[1] = 50; // one topping 50 off-centre
        assertNear("offset toppings lower the average", 90, o.calculatePlacementScore());
    }

    // ---- accuracy score --------------------------------------------------

    static void accuracyScore() {
        Order o = tutorialOrder(27);

        o.itemsSubmitted[0] = burger("05130", 10, true);
        assertNear("perfect burger has accuracy 100", 100, o.calculateAccuracyScore());

        // Same toppings, wrong order: 3 of 5 in place (the buns and patty), 2 swapped
        // each worth +0.1 instead of +1 -> (3 + 0.2) / 5 = 64%
        o.itemsSubmitted[0] = burger("03150", 10, true);
        assertNear("right toppings in the wrong spots get partial credit", 64, o.calculateAccuracyScore());

        // Extra topping that is not on the ticket gets penalised
        o.itemsSubmitted[0] = burger("053130", 10, true);
        check("an extra topping scores below a perfect burger", o.calculateAccuracyScore() < 100);
    }

    // ---- drink score -----------------------------------------------------

    static void drinkScore() {
        Order o = tutorialOrder(27);

        o.itemsSubmitted[1] = drink(2);
        assertNear("correct drink scores 100", 100, o.calculateDrinkScore());

        o.itemsSubmitted[1] = drink(1);
        assertNear("wrong drink scores 0", 0, o.calculateDrinkScore());

        o.itemsSubmitted[1] = null;
        assertNear("no drink submitted returns -1", -1, o.calculateDrinkScore());
    }

    // ---- time bonus ------------------------------------------------------

    static void timeBonus() {
        Order o = tutorialOrder(27);

        o.orderTimeTaken = 0;
        assertNear("instant order gets a full time bonus", 100, o.calculateTimeBonus());

        o.orderTimeTaken = 27;
        assertNear("using all the time gives no bonus", 0, o.calculateTimeBonus());

        o.orderTimeTaken = 40;
        assertNear("going over time never goes negative", 0, o.calculateTimeBonus());
    }

    // ---- tips ------------------------------------------------------------

    static void tips() {
        Order o = tutorialOrder(27);
        o.itemsSubmitted[0] = burger("05130", 21, true); // burnt
        o.itemsSubmitted[1] = drink(2);
        assertNear("burnt meat means no tip at all", 0, o.calculateTips(1.0));

        // Perfect burger and drink, using all the time: no time bonus
        Order slow = tutorialOrder(27);
        slow.itemsSubmitted[0] = burger("05130", 10, true);
        slow.itemsSubmitted[1] = drink(2);
        slow.orderTimeTaken = 27;
        double slowTip = slow.calculateTips(1.0);

        // Same order, finished instantly: time bonus applies
        Order fast = tutorialOrder(27);
        fast.itemsSubmitted[0] = burger("05130", 10, true);
        fast.itemsSubmitted[1] = drink(2);
        fast.orderTimeTaken = 0;
        double fastTip = fast.calculateTips(1.0);

        check("a good order finished faster earns a bigger tip", fastTip > slowTip);

        // A bad burger gets no time bonus, so rushing it does not pay
        Order rushedBad = tutorialOrder(27);
        rushedBad.itemsSubmitted[0] = burger("0000", 2, true); // wrong toppings, undercooked
        rushedBad.orderTimeTaken = 0;
        Order slowBad = tutorialOrder(27);
        slowBad.itemsSubmitted[0] = burger("0000", 2, true);
        slowBad.orderTimeTaken = 27;
        assertNear("rushing a bad burger earns the same as a slow one",
                slowBad.calculateTips(1.0), rushedBad.calculateTips(1.0));
    }

    // ---- revenue, completion, formatting ---------------------------------

    static void revenueAndCompletion() {
        Order o = tutorialOrder(27);
        check("order is not done before anything is submitted", !o.checkOrderDone());

        o.itemsSubmitted[0] = burger("05130", 10, true);
        check("order with a drink needed is not done without the drink", !o.checkOrderDone());

        o.itemsSubmitted[1] = drink(2);
        check("order is done once every needed item is submitted", o.checkOrderDone());

        assertNear("revenue is burger + drink price", Burger.price + Drink.price, o.calculateRevenue());

        Order burgerOnly = new Order("Test", new String[] { "B02140", null }, null, 27);
        burgerOnly.itemsSubmitted[0] = burger("05130", 10, true);
        check("burger-only order is done without a drink", burgerOnly.checkOrderDone());
        assertNear("burger-only revenue is just the burger", Burger.price, burgerOnly.calculateRevenue());
    }

    static void formatting() {
        check("roundNum rounds to two decimals", Order.roundNum(3.14159).equals("3.14"));
        check("roundNum pads whole numbers", Order.roundNum(5).equals("5.00"));
    }

    // ---- runner ----------------------------------------------------------

    public static void main(String[] args) {
        cookScore();
        placementScore();
        accuracyScore();
        drinkScore();
        timeBonus();
        tips();
        revenueAndCompletion();
        formatting();

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
        System.exit(0);
    }
}
