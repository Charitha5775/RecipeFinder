import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class FixDbFields {
    public static void main(String[] args) {
        String uri = "mongodb+srv://charithavemuri17_db_user:ILN3jgXcgilKvazX@rf.7kcflaq.mongodb.net/recipefinder?appName=RF";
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
