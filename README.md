# Introduction to Approval Testing with TextTest

This branch is the same exercise as `main`, using [TextTest](https://texttest.org) instead of ApprovalTests.

TextTest runs a program and compares everything it prints with approved results. The code here is a
library, not a program, so there is a test rig, `src/test/java/dojo/supermarket/TestRig.java`. It reads
three csv files from its working folder, checks out the cart with the real `Teller`, and prints the
receipt with the `ReceiptPrinter`:

- `catalog.csv`: `name,unit,price`, where unit is a `ProductUnit` (`Each`, `Kilo`)
- `offers.csv`: `name,offer,argument`, where offer is a `SpecialOfferType` (e.g. `TenPercentDiscount`)
- `cart.csv`: `name,quantity`, one `addItemQuantity` call per line

A missing file means "nothing of that kind". The TextTest suite is in `texttests/` (application `sr`).
It copies the nearest of each csv file into each test's sandbox, so a test folder only needs the files
that make its scenario different from the ones in `texttests/`.

## Setup

- Java 17 or later, on your `PATH`
- TextTest: see https://texttest.org (e.g. `uv tool install texttest` or `pipx install texttest`)

## Instructions

1) Check you can run the SupermarketTest and that it passes
2) Build the test rig and run TextTest
   - `./gradlew testRigJar` builds `build/libs/supermarket-test-rig.jar`, which TextTest runs
   - `texttest -d texttests -a sr` opens the TextTest GUI. There are no tests yet.
3) Re-write SupermarketTest as a TextTest test instead of assertions
   - The csv files in `texttests/` already describe the same scenario as SupermarketTest
   - Add a test, run it, read the receipt it prints, and approve it
4) Add more tests for other kinds of discount
    - note that you can see the other kinds of available discount in the SpecialOfferType enum.
    - don't worry too much about the argument column in offers.csv - it's not always used

`./gradlew texttest` builds the rig and runs the whole suite in the console, without stopping at
prompts. Approve new results in the GUI.

Note - there is a sample solution on the branch 'with_texttests_sample_solution'
