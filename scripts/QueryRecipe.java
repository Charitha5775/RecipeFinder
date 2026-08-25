import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class QueryRecipe {
    public static void main(String[] args) {
        String mongoUri = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoDatabase database = mongoClient.getDatabase("recipefinder");
            MongoCollection<Document> collection = database.getCollection("recipes");

            List<Document> recipes = collection.find().into(new ArrayList<>());
            for (Document r : recipes) {
                List<String> ingredients = r.getList("ingredients", String.class);
                if (ingredients != null) {
                    for (String ing : ingredients) {
                        if (ing.contains("title=")) {
                            System.out.println("FOUND RECIPE:");
                            System.out.println("Title: " + r.getString("title"));
                            System.out.println("Ingredient: " + ing);
                        }
                    }
                }
            }
        }
    }
}
