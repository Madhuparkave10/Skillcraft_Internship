import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Writes product data to a CSV file.
 */
public class CsvWriter {

    public static void writeProducts(List<Product> products, String filePath) throws IOException {
        Path outputPath = Paths.get(filePath);

        try (PrintWriter writer = new PrintWriter(outputPath.toFile(), StandardCharsets.UTF_8)) {
            writer.println("Name,Price,Rating");

            for (Product product : products) {
                writer.printf("%s,%s,%d%n",
                        escapeCsv(product.getName()),
                        escapeCsv(product.getPrice()),
                        product.getRating());
            }
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }

        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
