import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class FixIngredients {

    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";

    public static void main(String[] args) {
        System.out.println("Fixing combined ingredients arrays...");

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> recipes = collection.find().into(new ArrayList<>());
            int updatedCount = 0;

            for (Document r : recipes) {
                List<String> ingredients = r.getList("ingredients", String.class);
                
                if (ingredients != null && ingredients.size() == 1) {
                    String singleItem = ingredients.get(0);
                    // Check if it contains commas, indicating it's a combined list
                    if (singleItem != null && singleItem.contains(",")) {
                        String[] splitItems = singleItem.split(",");
                        List<String> newIngredients = new ArrayList<>();
                        for (String item : splitItems) {
                            String trimmed = item.trim();
                            if (!trimmed.isEmpty()) {
                                newIngredients.add(trimmed);
                            }
                        }
                        
                        // Update only if we successfully split into more than 1 item
                        if (newIngredients.size() > 1) {
                            collection.updateOne(
                                Filters.eq("_id", r.getObjectId("_id")),
                                new Document("$set", new Document("ingredients", newIngredients))
                            );
                            updatedCount++;
                        }
                    }
                }
            }

            System.out.println("Successfully split combined ingredients for " + updatedCount + " recipes!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
