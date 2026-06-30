import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Extracts product names, prices, and ratings from an e-commerce website
 * and stores them in a CSV file.
 */
public class ProductScraper {

    private static final String BASE_URL = "https://books.toscrape.com/";
    private static final String OUTPUT_FILE = "products.csv";
    private static final int MAX_PAGES = 3;
    private static final int TIMEOUT_MS = 10000;

    private static final Map<String, Integer> RATING_MAP = new HashMap<>();

    static {
        RATING_MAP.put("One", 1);
        RATING_MAP.put("Two", 2);
        RATING_MAP.put("Three", 3);
        RATING_MAP.put("Four", 4);
        RATING_MAP.put("Five", 5);
    }

    public static void main(String[] args) {
        int pagesToScrape = MAX_PAGES;
        String outputFile = OUTPUT_FILE;

        if (args.length >= 1) {
            pagesToScrape = Integer.parseInt(args[0]);
        }
        if (args.length >= 2) {
            outputFile = args[1];
        }

        System.out.println("=== E-Commerce Product Scraper ===");
        System.out.println("Source: " + BASE_URL);
        System.out.println("Pages to scrape: " + pagesToScrape);
        System.out.println("Output file: " + outputFile);
        System.out.println();

        try {
            List<Product> products = scrapeProducts(pagesToScrape);
            CsvWriter.writeProducts(products, outputFile);

            System.out.println("Scraping completed successfully.");
            System.out.println("Products extracted: " + products.size());
            System.out.println("Data saved to: " + outputFile);
            printPreview(products);
        } catch (IOException e) {
            System.err.println("Failed to scrape products: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid page count. Usage: java ProductScraper [pages] [outputFile]");
        }
    }

    public static List<Product> scrapeProducts(int maxPages) throws IOException {
        List<Product> products = new ArrayList<>();
        String pageUrl = BASE_URL;

        for (int page = 1; page <= maxPages && pageUrl != null; page++) {
            System.out.println("Scraping page " + page + ": " + pageUrl);

            Document document = Jsoup.connect(pageUrl)
                    .timeout(TIMEOUT_MS)
                    .userAgent("Mozilla/5.0 (compatible; ProductScraper/1.0)")
                    .get();

            Elements productCards = document.select("article.product_pod");
            for (Element card : productCards) {
                products.add(parseProduct(card));
            }

            pageUrl = getNextPageUrl(document);
        }

        return products;
    }

    private static Product parseProduct(Element card) {
        Element titleLink = card.selectFirst("h3 a");
        Element priceElement = card.selectFirst("p.price_color");
        Element ratingElement = card.selectFirst("p.star-rating");

        String name = titleLink != null ? titleLink.attr("title").trim() : "Unknown Product";
        String price = priceElement != null ? priceElement.text().trim() : "N/A";
        int rating = parseRating(ratingElement);

        return new Product(name, price, rating);
    }

    private static int parseRating(Element ratingElement) {
        if (ratingElement == null) {
            return 0;
        }

        for (String className : ratingElement.classNames()) {
            if (RATING_MAP.containsKey(className)) {
                return RATING_MAP.get(className);
            }
        }

        return 0;
    }

    private static String getNextPageUrl(Document document) {
        Element nextButton = document.selectFirst("li.next a");
        if (nextButton == null) {
            return null;
        }

        return nextButton.absUrl("href");
    }

    private static void printPreview(List<Product> products) {
        System.out.println();
        System.out.println("Preview:");
        int previewCount = Math.min(5, products.size());

        for (int i = 0; i < previewCount; i++) {
            Product product = products.get(i);
            System.out.printf("- %s | %s | Rating: %d/5%n",
                    product.getName(), product.getPrice(), product.getRating());
        }
    }
}
