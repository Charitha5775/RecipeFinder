import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RemoveDuplicates {

    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";

    public static void main(String[] args) {
        System.out.println("Finding and removing duplicate recipes by title...");

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> recipes = collection.find().into(new ArrayList<>());
            Map<String, List<Document>> titleMap = new HashMap<>();

            // Group by normalized title
            for (Document r : recipes) {
                String title = r.getString("title");
                if (title == null || title.trim().isEmpty()) {
                    continue;
                }
                
                String normalizedTitle = title.trim().toLowerCase().replaceAll("\\s+", " ");
                titleMap.computeIfAbsent(normalizedTitle, k -> new ArrayList<>()).add(r);
            }

            int duplicateGroups = 0;
            int removedCount = 0;

            for (Map.Entry<String, List<Document>> entry : titleMap.entrySet()) {
                List<Document> group = entry.getValue();
                if (group.size() > 1) {
                    duplicateGroups++;
                    
                    // Keep the first one, delete the rest
                    // We can be smart and keep the one with an image if only one has it
                    Document bestDoc = group.get(0);
                    for (Document doc : group) {
                        if (doc.getString("imageUrl") != null && bestDoc.getString("imageUrl") == null) {
                            bestDoc = doc;
                        }
                    }

                    for (Document doc : group) {
                        if (!doc.getObjectId("_id").equals(bestDoc.getObjectId("_id"))) {
                            collection.deleteOne(Filters.eq("_id", doc.getObjectId("_id")));
                            removedCount++;
                        }
                    }
                }
            }

            System.out.println("Found " + duplicateGroups + " groups of duplicate recipes.");
            System.out.println("Successfully removed " + removedCount + " duplicate recipes!");
            
            // Output total remaining
            long remaining = collection.countDocuments();
            System.out.println("Total recipes remaining in database: " + remaining);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
