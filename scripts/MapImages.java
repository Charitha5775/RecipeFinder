import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import org.bson.Document;

import java.io.File;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

public class MapImages {

    private static final String MONGO_URI = System.getenv("MONGODB_URI") != null ? System.getenv("MONGODB_URI") : "mongodb://localhost:27017/recipefinder";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";
    private static final String IMAGES_DIR = "../frontend/public/images";
    private static final String IMAGE_URL_BASE = "/images";

    public static void main(String[] args) {
        File dir = new File(IMAGES_DIR);
        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("Images directory not found: " + IMAGES_DIR);
            return;
        }

        System.out.println("Loading image filenames...");
        File[] files = dir.listFiles((d, name) -> name.toLowerCase().matches(".*\\.(jpg|jpeg|png|webp)$"));
        if (files == null) return;

        Map<String, String> imgMap = new HashMap<>();
        for (File file : files) {
            String key = filenameToKey(file.getName());
            imgMap.putIfAbsent(key, file.getName());
        }

        System.out.println("Unique image keys: " + imgMap.size());

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> recipes = collection.find().into(new ArrayList<>());
            List<WriteModel<Document>> updates = new ArrayList<>();
            int matched = 0;

            for (Document recipe : recipes) {
                String currentImg = recipe.getString("imageUrl");
                if (currentImg != null && !currentImg.contains("placeholder.com")) continue;

                String titleKey = titleToKey(recipe.getString("title"));
                if (titleKey == null || titleKey.isEmpty()) continue;

                double bestScore = 0;
                String bestFilename = null;

                for (Map.Entry<String, String> entry : imgMap.entrySet()) {
                    double s = score(titleKey, entry.getKey());
                    if (s > bestScore) {
                        bestScore = s;
                        bestFilename = entry.getValue();
                    }
                }

                if (bestScore >= 0.40 && bestFilename != null) {
                    updates.add(new UpdateOneModel<>(
                            Filters.eq("_id", recipe.getObjectId("_id")),
                            Updates.set("imageUrl", IMAGE_URL_BASE + "/" + bestFilename)
                    ));
                    matched++;
                }

                if (updates.size() >= 200) {
                    collection.bulkWrite(updates);
                    updates.clear();
                    System.out.println("Updated so far: " + matched);
                }
            }

            if (!updates.isEmpty()) {
                collection.bulkWrite(updates);
            }

            System.out.println("=== Image mapping complete ===");
            System.out.println("Matched & updated: " + matched);
        }
    }

    private static String normalize(String str) {
        if (str == null) return "";
        String normalized = Normalizer.normalize(str.toLowerCase(), Normalizer.Form.NFD);
        normalized = normalized.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
        normalized = normalized.replaceAll("[^a-z0-9\\s]", " ");
        normalized = normalized.replaceAll("\\s+", " ").trim();
        return normalized;
    }

    private static String filenameToKey(String filename) {
        String name = filename.replaceAll("(?i)\\.(jpg|jpeg|png|webp)$", "");
        name = name.replaceAll("(?i)[-_]\\d{2,4}x\\d{2,4}$", "");
        name = name.replaceAll("[-_]\\d+$", "");
        name = name.replaceAll("^\\d+[-_]", "");
        name = name.replaceAll("(?i)^(long|short)-format-", "");
        name = name.replaceAll("(?i)[-_](Figaro|Saffola|Del_Monte|Britannia|Archana|Aashirvaad|SSP|GRB|Nutralite)[^_]*", "");
        return normalize(name);
    }

    private static String titleToKey(String title) {
        return normalize(title);
    }

    private static Set<String> wordSet(String key) {
        Set<String> set = new HashSet<>();
        for (String w : key.split(" ")) {
            if (w.length() > 2) set.add(w);
        }
        return set;
    }

    private static double score(String titleKey, String imgKey) {
        Set<String> titleWords = wordSet(titleKey);
        Set<String> imgWords = wordSet(imgKey);
        if (imgWords.isEmpty() || titleWords.isEmpty()) return 0;

        int common = 0;
        for (String w : imgWords) {
            if (titleWords.contains(w)) common++;
        }

        double imgCoverage = (double) common / imgWords.size();
        double titleCoverage = (double) common / titleWords.size();
        return 0.6 * imgCoverage + 0.4 * titleCoverage;
    }
}
