import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class FixDbFields {
    public static void main(String[] args) {
        String uri = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
        try (MongoClient mongoClient = MongoClients.create(uri)) {
            MongoDatabase database = mongoClient.getDatabase("recipefinder");
            MongoCollection<Document> collection = database.getCollection("recipes");

            collection.updateMany(
                new Document(),
                Updates.combine(
                    Updates.rename("dietType", "diet"),
                    Updates.rename("course", "category")
                )
            );
            System.out.println("Fields renamed successfully.");
        }
    }
}
