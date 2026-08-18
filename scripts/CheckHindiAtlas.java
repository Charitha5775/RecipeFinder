import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CheckHindiAtlas {
    private static final String MONGO_URI = "mongodb+srv://charithavemuri17_db_user:ILN3jgXcgilKvazX@rf.7kcflaq.mongodb.net/recipefinder?appName=RF";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";
    private static final Pattern HINDI_PATTERN = Pattern.compile("[\\u0900-\\u097F]");

    public static void main(String[] args) {
        try (MongoClient client = MongoClients.create(MONGO_URI)) {
            MongoDatabase db = client.getDatabase(DB_NAME);
            MongoCollection<Document> col = db.getCollection(COLLECTION_NAME);

            List<Document> recipes = col.find().into(new ArrayList<>());
            int hindiCount = 0;

            for (Document r : recipes) {
                boolean hasHindi = false;
                
                String title = r.getString("title");
                if (title != null && HINDI_PATTERN.matcher(title).find()) hasHindi = true;

                if (!hasHindi) {
                    String desc = r.getString("description");
                    if (desc != null && HINDI_PATTERN.matcher(desc).find()) hasHindi = true;
                }

                if (!hasHindi) {
                    List<String> ings = r.getList("ingredients", String.class);
                    if (ings != null) {
                        for (String ing : ings) {
                            if (ing != null && HINDI_PATTERN.matcher(ing).find()) { hasHindi = true; break; }
                        }
                    }
                }

                if (!hasHindi) {
                    List<String> instructions = r.getList("instructions", String.class);
                    if (instructions != null) {
                        for (String inst : instructions) {
                            if (inst != null && HINDI_PATTERN.matcher(inst).find()) { hasHindi = true; break; }
                        }
                    }
                }

                if (hasHindi) {
                    hindiCount++;
                }
            }

            System.out.println("REMAINING_HINDI_COUNT: " + hindiCount);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
