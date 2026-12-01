package dojo.supermarket;

import dojo.supermarket.model.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Test rig for TextTest.
 * <p>
 * Reads one scenario from csv files in the current working directory (a TextTest sandbox):
 * <ul>
 *     <li>catalog.csv - name,unit,price      (unit is a ProductUnit, e.g. Each or Kilo)</li>
 *     <li>offers.csv  - name,offer,argument  (offer is a SpecialOfferType, e.g. TenPercentDiscount)</li>
 *     <li>cart.csv    - name,quantity        (one call to addItemQuantity per line)</li>
 * </ul>
 * A missing file means "nothing of that kind". It then checks out the cart with the real
 * Teller and prints the receipt to stdout. It makes no assertions: the approved output is the assertion.
 */
public class TestRig {

    public static void main(String[] args) throws IOException {
        Map<String, Product> products = new LinkedHashMap<>();
        SupermarketCatalog catalog = new FakeCatalog();
        for (Map<String, String> row : readCsv("catalog.csv")) {
            Product product = new Product(row.get("name"), ProductUnit.valueOf(row.get("unit")));
            products.put(product.getName(), product);
            catalog.addProduct(product, Double.parseDouble(row.get("price")));
        }

        Teller teller = new Teller(catalog);
        for (Map<String, String> row : readCsv("offers.csv")) {
            teller.addSpecialOffer(
                    SpecialOfferType.valueOf(row.get("offer")),
                    findProduct(products, row.get("name")),
                    Double.parseDouble(row.get("argument")));
        }

        ShoppingCart cart = new ShoppingCart();
        for (Map<String, String> row : readCsv("cart.csv")) {
            cart.addItemQuantity(findProduct(products, row.get("name")), Double.parseDouble(row.get("quantity")));
        }

        Receipt receipt = teller.checksOutArticlesFrom(cart);
        System.out.print(new ReceiptPrinter(40).printReceipt(receipt));
    }

    private static Product findProduct(Map<String, Product> products, String name) {
        Product product = products.get(name);
        if (product == null) {
            throw new IllegalArgumentException("Product not in catalog.csv: " + name);
        }
        return product;
    }

    private static List<Map<String, String>> readCsv(String fileName) throws IOException {
        Path path = Path.of(fileName);
        List<Map<String, String>> rows = new ArrayList<>();
        if (!Files.exists(path)) {
            return rows;
        }
        List<String> lines = Files.readAllLines(path);
        String[] header = lines.get(0).split(",");
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] values = line.split(",");
            Map<String, String> row = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                row.put(header[i].trim(), values[i].trim());
            }
            rows.add(row);
        }
        return rows;
    }
}
