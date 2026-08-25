import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.List;

public class CleanData {

    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";

    public static void main(String[] args) {
        System.out.println("Cleaning \\xa0 and other artifacts from recipes...");

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> recipes = collection.find().into(new ArrayList<>());
            int updatedCount = 0;

            for (Document r : recipes) {
                boolean needsUpdate = false;
                Document updates = new Document();

                // Clean Title
                String title = r.getString("title");
                String cleanedTitle = cleanString(title);
                if (cleanedTitle != null) {
                    updates.append("title", cleanedTitle);
                    needsUpdate = true;
                }

                // Clean Description
                String description = r.getString("description");
                String cleanedDesc = cleanString(description);
                if (cleanedDesc != null) {
                    updates.append("description", cleanedDesc);
                    needsUpdate = true;
                }

                // Clean Ingredients
                List<String> ingredients = r.getList("ingredients", String.class);
                List<String> cleanedIngredients = cleanArray(ingredients);
                if (cleanedIngredients != null) {
                    updates.append("ingredients", cleanedIngredients);
                    needsUpdate = true;
                }

                // Clean Instructions
                List<String> instructions = r.getList("instructions", String.class);
                List<String> cleanedInstructions = cleanArray(instructions);
                if (cleanedInstructions != null) {
                    updates.append("instructions", cleanedInstructions);
                    needsUpdate = true;
                }

                if (needsUpdate) {
                    Bson filter = Filters.eq("_id", r.getObjectId("_id"));
                    collection.updateOne(filter, new Document("$set", updates));
                    updatedCount++;
                }
            }

            System.out.println("Successfully cleaned " + updatedCount + " recipes!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String cleanString(String str) {
        if (str == null) return null;
        String cleaned = str.replace("\\xa0", " ").replace("\u00A0", " ");
        cleaned = cleaned.replaceAll("\\s+", " ").trim();
        return !cleaned.equals(str) ? cleaned : null;
    }

    private static List<String> cleanArray(List<String> arr) {
        if (arr == null) return null;
        boolean arrUpdated = false;
        List<String> cleanedArr = new ArrayList<>();
        
        for (String item : arr) {
            String cleaned = cleanString(item);
            if (cleaned != null) {
                arrUpdated = true;
                cleanedArr.add(cleaned);
            } else {
                cleanedArr.add(item);
            }
        }
        return arrUpdated ? cleanedArr : null;
    }
}
