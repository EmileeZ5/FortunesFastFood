# Fortune's Fast Food 🍔

[![CI](https://github.com/EmileeZ5/FortunesFastFood/actions/workflows/ci.yml/badge.svg)](https://github.com/EmileeZ5/FortunesFastFood/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Java 8+](https://img.shields.io/badge/Java-8%2B-orange.svg)

A burger-shop management game written in **Java** (Swing). You work the counter, taking and fulfilling orders as quickly and accurately as you can, earn tips, and buy upgrades to get promoted.

Built by **Emilee Zhang** and **Nevetha Arullinkam** (May to June 2025).

> **All artwork is hand-drawn and every part of the game was built from scratch, with no AI-generated art or code.**

## How the game works
1. **Take orders.** Customers walk up with a burger and sometimes a drink, and orders appear on your ticket menu.
2. **Cook.** Place burger patties on the stove and pull them off before they burn.
3. **Assemble.** Stack the toppings in the right order with a timing minigame.
4. **Pour drinks.** Fill cups for orders that need one.
5. **Hand it in.** Your tip depends on how accurate the burger and drink are and how fast you were, with a time bonus only for good orders, so rushing a bad burger doesn't pay.
6. **Upgrade.** Between days, spend your earnings on upgrades such as a bus pass, a cooking class or an etiquette course. Each one boosts your tip multiplier, from 5% up to 30%. Save up for the final $1000 upgrade, a scooter that gets you promoted to delivery and ends the game.

A built-in tutorial walks new players through the first order.

## Screenshots

**Taking orders, with the built-in tutorial**
![Order station](screenshots/gameplay.png)

**Drink station**
![Drink station](screenshots/drinks.png)

**Cook station**
![Cook station](screenshots/cooking.png)

**Building the burger** (a timing minigame for stacking toppings)
![Build station](screenshots/building.png)

**Upgrades between days**
![Upgrades](screenshots/upgrades.png)

**The final upgrade: buy the scooter and get promoted to delivery**
![Promotion](screenshots/promotion.png)

**The ending: you've been promoted!**
![Ending](screenshots/ending.png)

## Under the hood
About 3,000 lines of Java across 18 classes, with the game loop on its own thread:

| Area | Classes |
|---|---|
| Game loop & window | `GameFrame`, `GamePanel` (a `JPanel` that implements `Runnable`) |
| Stations | `OrderStation`, `CookStation`, `AssemblyStation`, `DrinkStation`, `StationMenu` |
| Orders & scoring | `Order`, `TicketMenu`, `Food`, `Burger`, `Drink` |
| Progression | `Upgrades`, `Player`, `Minigame` |
| Tutorial & sound | `Instructions`, `Sound` |

All hand-drawn art lives in `assets/images/`, sounds in `assets/sounds/`.

### How scoring works
Scoring lives in `Order.java`, as small methods that each return a 0 to 100 score:

| Method | What it rewards |
|---|---|
| `calculateCookScore` | Pulling the patty off at the ideal moment. Scores fall off linearly on either side, and a burnt or missing patty scores 0 (and earns no tip). |
| `calculateAccuracyScore` | Toppings in the order the ticket asks for: full credit for the right topping in the right spot, a little for a right topping in the wrong spot, and a penalty for toppings that aren't on the ticket or a wrong total count. |
| `calculatePlacementScore` | How centred each topping was in the stacking minigame (shown on the results screen). |
| `calculateDrinkScore` | The right drink, or 0 for the wrong one. |
| `calculateTimeBonus` | Speed, but it's only added when the rest of the score is already good, so rushing a bad burger doesn't pay. |

`calculateTips` combines the topping accuracy, cook and drink scores into a tip, and adds the time bonus only for orders that already scored well. Because these methods don't touch the screen, they're covered by unit tests (see below).

## Run it
Requires Java (JDK 8 or newer) and a screen at least **1440 × 900** pixels, since the game window has a fixed size and can't be resized. On a smaller screen, parts of the game will be cut off.

From the project folder (the one containing `assets` and `src`):

```bash
javac -d bin src/*.java
java -cp bin FortuneFastFood
```

The game loads its art and sounds from `assets/` by relative path, so run these from the project's top-level folder. On Windows you can also double-click `runMe.bat`, which runs the same two commands.

## Tests
The scoring logic has a small suite of unit tests (`test/OrderTest.java`). It has no dependencies, just the JDK. From the project's top-level folder:

```bash
javac -d bin src/*.java
javac -cp bin -d bin test/*.java
java -Djava.awt.headless=true -cp bin OrderTest
```

It runs automatically on every push and pull request through GitHub Actions (`.github/workflows/ci.yml`).

## License
Code is released under the [MIT License](LICENSE). The two audio files in `assets/sounds/` are third-party and are not covered by it (see Credits).

## Credits
Made by Emilee Zhang and Nevetha Arullinkam. We wrote the game ourselves and drew all the artwork by hand. The only outside help in the code is the looping-music logic in `Sound.java`, adapted from a YouTube tutorial, and a number-formatting tip from StackOverflow in `Order.java`. Inspired by *Papa's Pizzeria*.

**Audio:** the sound files (`background.wav`, `bounce.wav`) are third-party and not our own work; their original sources were not recorded.
