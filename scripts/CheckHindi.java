import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CheckHindi {

    private static final String MONGO_URI = "mongodb://localhost:27017";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";
    private static final Pattern HINDI_PATTERN = Pattern.compile("[\\u0900-\\u097F]");

    public static void main(String[] args) {
        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> recipes = collection.find().into(new ArrayList<>());
            int hindiCount = 0;

            for (Document r : recipes) {
                String title = r.getString("title");
                String description = r.getString("description");
                List<String> instructions = r.getList("instructions", String.class);

                boolean hasHindi = (title != null && containsHindi(title)) || 
                                   (description != null && containsHindi(description));

                if (!hasHindi && instructions != null) {
                    for (String inst : instructions) {
                        if (containsHindi(inst)) {
                            hasHindi = true;
                            break;
                        }
                    }
                }

                if (hasHindi) {
                    hindiCount++;
                }
            }

            System.out.println("Total recipes with Hindi script: " + hindiCount + " out of " + recipes.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean containsHindi(String text) {
        return HINDI_PATTERN.matcher(text).find();
    }
}
