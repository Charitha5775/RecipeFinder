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

public class ImportIndianRecipes {
    
    private static final Logger LOGGER = Logger.getLogger(ImportIndianRecipes.class.getName());
    // Cloud URL from your .env
    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";
    private static final int BATCH_SIZE = 1000;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java -cp \".;*\" ImportIndianRecipes <path_to_csv_file>");
            return;
        }

        String filePath = args[0];
        LOGGER.info("Starting import process for CSV file: " + filePath);

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);
            
            LOGGER.info("Creating indexes...");
            collection.createIndex(new Document("title", "text"));
            collection.createIndex(new Document("ingredients", 1));

            List<Document> batch = new ArrayList<>();
            Set<String> uniqueTitles = new HashSet<>();
            int totalProcessed = 0;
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
                        String title = safeGet(record, "name_of_Dish");
                        if (title == null || title.trim().isEmpty()) {
                            skipped++; continue;
                        }
                        title = title.trim();
                        if (uniqueTitles.contains(title.toLowerCase())) continue;
                        uniqueTitles.add(title.toLowerCase());

                        String ingredientsRaw = safeGet(record, "Ingredients_of_Dish");
                        List<String> ingredientsList = new ArrayList<>();
                        if (ingredientsRaw != null) {
                            // Format is usually ['ing1', 'ing2']
                            ingredientsRaw = ingredientsRaw.replace("[", "").replace("]", "").replace("'", "");
                            String[] parts = ingredientsRaw.split(",");
                            for (String part : parts) {
                                String cleaned = part.trim();
                                if (!cleaned.isEmpty()) ingredientsList.add(cleaned);
                            }
                        }

                        Document doc = new Document("title", title)
                            .append("ingredients", ingredientsList)
                            .append("dietType", safeGet(record, "Diet_Type"))
                            .append("course", safeGet(record, "Course_name"))
                            .append("cuisine", safeGet(record, "Cuisine_name"));

                        String totalTime = safeGet(record, "Total_time");
                        if (totalTime != null && !totalTime.isEmpty()) {
                            doc.append("cookTime", totalTime.replace("M", "mins").trim());
                        }

                        String rating = safeGet(record, "Ratings_of_Dish");
                        if (rating != null && !rating.isEmpty()) {
                            try { doc.append("rating", Double.parseDouble(rating)); } catch (Exception e) {}
                        }

                        String instructionsRaw = safeGet(record, "Recipe_Instructions");
                        List<String> instList = new ArrayList<>();
                        if (instructionsRaw != null) {
                            instructionsRaw = instructionsRaw.replace("[", "").replace("]", "").replace("'", "");
                            String[] steps = instructionsRaw.split(",");
                            for (String step : steps) {
                                String cleaned = step.trim();
                                if (!cleaned.isEmpty()) instList.add(cleaned);
                            }
                        }
                        doc.append("instructions", instList);
                        doc.append("servings", safeGet(record, "Makes"));

                        // Images missing in CSV - placeholder
                        doc.append("imageUrl", "https://via.placeholder.com/150");

                        batch.add(doc);
                        totalProcessed++;

                        if (batch.size() >= BATCH_SIZE) {
                            collection.insertMany(batch);
                            LOGGER.info("Inserted batch of " + batch.size());
                            batch.clear();
                        }
                    } catch (Exception e) {
                        skipped++;
                    }
                }
            }

            if (!batch.isEmpty()) {
                collection.insertMany(batch);
                LOGGER.info("Inserted final batch.");
            }

            LOGGER.info("=== Import completed successfully ===");
            LOGGER.info("Total records inserted : " + totalProcessed);
            LOGGER.info("Invalid rows skipped   : " + skipped);

        } catch (Exception e) {
            LOGGER.severe("Error during import: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String safeGet(CSVRecord record, String columnName) {
        try {
            return record.isMapped(columnName) ? record.get(columnName) : null;
        } catch (Exception e) {
            return null;
        }
    }
}
