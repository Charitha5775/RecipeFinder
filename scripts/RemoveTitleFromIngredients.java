import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class RemoveTitleFromIngredients {

    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";

    public static void main(String[] args) {
        System.out.println("Finding and removing recipe titles from ingredients lists...");

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> recipes = collection.find().into(new ArrayList<>());
            int updatedCount = 0;

            for (Document r : recipes) {
                String title = r.getString("title");
                List<String> ingredients = r.getList("ingredients", String.class);
                
                if (title != null && ingredients != null && !ingredients.isEmpty()) {
                    boolean removed = false;
                    List<String> newIngredients = new ArrayList<>(ingredients);
                    
                    // Check if the first ingredient looks like the title
                    String firstIng = newIngredients.get(0).toLowerCase().trim();
                    String lowerTitle = title.toLowerCase().trim();
                    
                    // Remove if it's an exact match, or if the ingredient is just the title followed by "ingredients" or "recipe"
                    if (firstIng.equals(lowerTitle) || 
                        firstIng.equals(lowerTitle + " recipe") || 
                        firstIng.equals(lowerTitle + " ingredients") ||
                        lowerTitle.startsWith(firstIng) ||
                        firstIng.startsWith(lowerTitle + " ")) {
                        
                        newIngredients.remove(0);
                        removed = true;
                    }
                    
                    if (removed && !newIngredients.isEmpty()) {
                        collection.updateOne(
                            Filters.eq("_id", r.getObjectId("_id")),
                            new Document("$set", new Document("ingredients", newIngredients))
                        );
                        updatedCount++;
                    }
                }
            }

            System.out.println("Successfully removed title lines from ingredients for " + updatedCount + " recipes!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
