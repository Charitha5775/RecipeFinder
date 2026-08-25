import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

/**
 * A standalone Java script to import recipes from a CSV file into MongoDB.
 * Supports the All_Recipe_Web_Scraping_Dataset.csv format with columns:
 *   Name, Rating, Description, Prep Time, Cook Time, Total Time, Servings, Ingredients, Image URL
 */
public class ImportRecipes {
    
    private static final Logger LOGGER = Logger.getLogger(ImportRecipes.class.getName());
    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";
    private static final int BATCH_SIZE = 1000;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java ImportRecipes <path_to_csv_file>");
            System.out.println("Example: java ImportRecipes ../dataset/All_Recipe_Web_Scraping_Dataset.csv");
            return;
        }

        String filePath = args[0];
        LOGGER.info("Starting import process for CSV file: " + filePath);

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);
            
            // Create indexes for better search performance
            LOGGER.info("Creating indexes...");
            collection.createIndex(new Document("title", "text"));
            collection.createIndex(new Document("ingredients", 1));
            LOGGER.info("Indexes created successfully.");

            List<Document> batch = new ArrayList<>();
            Set<String> uniqueTitles = new HashSet<>();
            int totalProcessed = 0;
            int duplicatesRemoved = 0;
            int skipped = 0;

            try (Reader in = new FileReader(filePath)) {
                Iterable<CSVRecord> records = CSVFormat.DEFAULT
                    .builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setAllowMissingColumnNames(true)
                    .build()
                    .parse(in);

                for (CSVRecord record : records) {
                    try {
                        // --- Title (Name column) ---
                        String title = safeGet(record, "Name");
                        if (title == null || title.trim().isEmpty()) {
                            skipped++;
                            continue;
                        }
                        title = title.trim();
                        if (uniqueTitles.contains(title.toLowerCase())) {
                            duplicatesRemoved++;
                            continue;
                        }
                        uniqueTitles.add(title.toLowerCase());

                        // --- Ingredients (pipe-separated) ---
                        // Format: "ing1 | ing2 | ing3"
                        String ingredientsRaw = safeGet(record, "Ingredients");
                        List<String> ingredients = new ArrayList<>();
                        if (ingredientsRaw != null && !ingredientsRaw.isEmpty()
                                && !ingredientsRaw.equalsIgnoreCase("none")) {
                            String[] parts = ingredientsRaw.split("\\|");
                            for (String part : parts) {
                                String cleaned = part.trim();
                                if (!cleaned.isEmpty()) {
                                    ingredients.add(cleaned);
                                }
                            }
                        }

                        Document doc = new Document("title", title)
                            .append("ingredients", ingredients);

                        // --- Image URL ---
                        String imageUrl = safeGet(record, "Image URL");
                        if (imageUrl != null && !imageUrl.isEmpty()
                                && !imageUrl.equalsIgnoreCase("none")) {
                            doc.append("imageUrl", imageUrl);
                        }

                        // --- Cook Time (use Total Time if available, else Cook Time) ---
                        String totalTime = safeGet(record, "Total Time");
                        String cookTime  = safeGet(record, "Cook Time");
                        String prepTime  = safeGet(record, "Prep Time");
                        if (totalTime != null && !totalTime.isEmpty()
                                && !totalTime.equalsIgnoreCase("none")) {
                            doc.append("cookTime", totalTime);
                        } else if (cookTime != null && !cookTime.isEmpty()
                                && !cookTime.equalsIgnoreCase("none")) {
                            doc.append("cookTime", cookTime);
                        }
                        if (prepTime != null && !prepTime.isEmpty()
                                && !prepTime.equalsIgnoreCase("none")) {
                            doc.append("prepTime", prepTime);
                        }

                        // --- Servings ---
                        String servings = safeGet(record, "Servings");
                        if (servings != null && !servings.isEmpty()
                                && !servings.equalsIgnoreCase("none")) {
                            doc.append("servings", servings);
                        }

                        // --- Rating ---
                        String rating = safeGet(record, "Rating");
                        if (rating != null && !rating.isEmpty()
                                && !rating.equalsIgnoreCase("none")) {
                            try {
                                doc.append("rating", Double.parseDouble(rating));
                            } catch (NumberFormatException ignored) {}
                        }

                        // --- Description (used as instructions list with one entry) ---
                        String description = safeGet(record, "Description");
                        if (description != null && !description.isEmpty()
                                && !description.equalsIgnoreCase("none")) {
                            doc.append("instructions", Arrays.asList(description));
                        }

                        batch.add(doc);
                        totalProcessed++;

                        if (batch.size() >= BATCH_SIZE) {
                            collection.insertMany(batch);
                            LOGGER.info("Inserted batch of " + batch.size() + " records. Total so far: " + totalProcessed);
                            batch.clear();
                        }
                    } catch (Exception e) {
                        LOGGER.warning("Skipping invalid CSV record: " + e.getMessage());
                        skipped++;
                    }
                }
            }

            // Insert remaining records
            if (!batch.isEmpty()) {
                collection.insertMany(batch);
                LOGGER.info("Inserted final batch of " + batch.size() + " records.");
            }

            LOGGER.info("=== Import completed successfully ===");
            LOGGER.info("Total records inserted : " + totalProcessed);
            LOGGER.info("Duplicates skipped     : " + duplicatesRemoved);
            LOGGER.info("Invalid rows skipped   : " + skipped);

        } catch (Exception e) {
            LOGGER.severe("Error during import: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Safely read a column, returning null if the column does not exist in this record. */
    private static String safeGet(CSVRecord record, String columnName) {
        try {
            return record.isMapped(columnName) ? record.get(columnName) : null;
        } catch (Exception e) {
            return null;
        }
    }
}
