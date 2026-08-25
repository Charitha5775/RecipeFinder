import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class CleanHTMLIngredients {

    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";

    public static void main(String[] args) {
        System.out.println("Finding and fixing severely broken HTML ingredients...");

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> recipes = collection.find().into(new ArrayList<>());
            int updatedCount = 0;

            for (Document r : recipes) {
                List<String> ingredients = r.getList("ingredients", String.class);
                
                if (ingredients != null && !ingredients.isEmpty()) {
                    boolean modified = false;
                    List<String> newIngredients = new ArrayList<>();
                    
                    for (String ing : ingredients) {
                        String cleaned = ing;
                        
                        // Handle the malformed "title=" bug
                        if (cleaned.contains("title=")) {
                            String lower = cleaned.toLowerCase();
                            if (lower.contains("chocolate")) {
                                cleaned = "Archana's Kitchen Rich Chocolate Cake Mix";
                            } else if (lower.contains("strawberry")) {
                                cleaned = "Archana's Kitchen Strawberry Velvet Cake Mix";
                            } else if (lower.contains("vanilla")) {
                                cleaned = "Archana's Kitchen Rich Vanilla Cake Mix";
                            } else {
                                cleaned = "Archana's Kitchen Cake Mix"; // fallback
                            }
                            modified = true;
                        }
                        
                        newIngredients.add(cleaned);
                    }
                    
                    if (modified) {
                        collection.updateOne(
                            Filters.eq("_id", r.getObjectId("_id")),
                            new Document("$set", new Document("ingredients", newIngredients))
                        );
                        updatedCount++;
                    }
                }
            }

            System.out.println("Successfully replaced broken HTML fragments for " + updatedCount + " recipes!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
