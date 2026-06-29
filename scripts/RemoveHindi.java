import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.DeleteResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class RemoveHindi {

    private static final String MONGO_URI = "mongodb://localhost:27017";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";
    // Devanagari Unicode block (Hindi, Sanskrit, Marathi, etc.)
    private static final Pattern HINDI_PATTERN = Pattern.compile("[\\u0900-\\u097F]");

    public static void main(String[] args) {
        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> all = collection.find().into(new ArrayList<>());
            System.out.println("Total recipes before cleanup: " + all.size());

            int removed = 0;

            for (Document r : all) {
                boolean hasHindi = false;

                // Check title
                String title = r.getString("title");
                if (title != null && containsHindi(title)) hasHindi = true;

                // Check description
                if (!hasHindi) {
                    String desc = r.getString("description");
                    if (desc != null && containsHindi(desc)) hasHindi = true;
                }

                // Check ingredients
                if (!hasHindi) {
                    List<String> ings = r.getList("ingredients", String.class);
                    if (ings != null) {
                        for (String ing : ings) {
                            if (ing != null && containsHindi(ing)) { hasHindi = true; break; }
                        }
                    }
                }

                // Check instructions
                if (!hasHindi) {
                    List<String> instructions = r.getList("instructions", String.class);
                    if (instructions != null) {
                        for (String inst : instructions) {
                            if (inst != null && containsHindi(inst)) { hasHindi = true; break; }
                        }
                    }
                }

                if (hasHindi) {
                    ObjectId oid = r.getObjectId("_id");
                    DeleteResult result = collection.deleteOne(new Document("_id", oid));
                    if (result.getDeletedCount() > 0) {
                        removed++;
                        System.out.println("Removed: " + (title != null ? title : oid.toString()));
                    }
                }
            }

            long remaining = collection.countDocuments();
            System.out.println("\nDone! Removed " + removed + " recipe(s) with Hindi text.");
            System.out.println("Recipes remaining: " + remaining);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean containsHindi(String text) {
        return HINDI_PATTERN.matcher(text).find();
    }
}
