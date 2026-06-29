import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class TranslateRecipes {

    private static final Logger LOGGER = Logger.getLogger(TranslateRecipes.class.getName());
    private static final String MONGO_URI = "mongodb://localhost:27017";
    private static final String DB_NAME = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";
    private static final Pattern HINDI_PATTERN = Pattern.compile("[\\u0900-\\u097F]");

    public static void main(String[] args) {
        LOGGER.info("Starting Hindi to English translation process...");

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            List<Document> allRecipes = collection.find().into(new ArrayList<>());
            LOGGER.info("Total recipes loaded: " + allRecipes.size());

            int updatedCount = 0;
            int errorCount = 0;

            for (Document recipe : allRecipes) {
                boolean needsUpdate = false;
                Document updates = new Document();

                // 1. Title
                String title = recipe.getString("title");
                if (title != null && containsHindi(title)) {
                    String translated = translate(title);
                    if (translated != null) {
                        updates.append("title", translated);
                        needsUpdate = true;
                    }
                }

                // 2. Description
                String description = recipe.getString("description");
                if (description != null && containsHindi(description)) {
                    String translated = translate(description);
                    if (translated != null) {
                        updates.append("description", translated);
                        needsUpdate = true;
                    }
                }

                // 3. Ingredients
                List<String> ingredients = recipe.getList("ingredients", String.class);
                if (ingredients != null) {
                    List<String> translatedIngredients = new ArrayList<>();
                    boolean ingUpdated = false;
                    for (String ing : ingredients) {
                        if (containsHindi(ing)) {
                            String translated = translate(ing);
                            translatedIngredients.add(translated != null ? translated : ing);
                            ingUpdated = true;
                        } else {
                            translatedIngredients.add(ing);
                        }
                    }
                    if (ingUpdated) {
                        updates.append("ingredients", translatedIngredients);
                        needsUpdate = true;
                    }
                }

                // 4. Instructions
                List<String> instructions = recipe.getList("instructions", String.class);
                if (instructions != null) {
                    List<String> translatedInstructions = new ArrayList<>();
                    boolean instUpdated = false;
                    for (String inst : instructions) {
                        if (containsHindi(inst)) {
                            String translated = translate(inst);
                            translatedInstructions.add(translated != null ? translated : inst);
                            instUpdated = true;
                        } else {
                            translatedInstructions.add(inst);
                        }
                    }
                    if (instUpdated) {
                        updates.append("instructions", translatedInstructions);
                        needsUpdate = true;
                    }
                }

                if (needsUpdate) {
                    Bson filter = Filters.eq("_id", recipe.getObjectId("_id"));
                    Bson updateOperation = new Document("$set", updates);
                    collection.updateOne(filter, updateOperation);
                    updatedCount++;
                    if (updatedCount % 10 == 0) {
                        LOGGER.info("Translated & updated " + updatedCount + " recipes so far...");
                    }
                }
            }

            LOGGER.info("=== Translation process completed ===");
            LOGGER.info("Total recipes translated and updated: " + updatedCount);
            LOGGER.info("Total errors encountered: " + errorCount);

        } catch (Exception e) {
            LOGGER.severe("Fatal error during translation process: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean containsHindi(String text) {
        return HINDI_PATTERN.matcher(text).find();
    }

    private static String translate(String text) {
        if (text == null || text.trim().isEmpty()) return text;
        try {
            // Be nice to the API
            Thread.sleep(200);

            String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8.toString());
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=hi&tl=en&dt=t&q=" + encodedText;
            
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(10000); // 10 seconds connect timeout
            conn.setReadTimeout(10000);    // 10 seconds read timeout

            int responseCode = conn.getResponseCode();
            if (responseCode == 429) {
                LOGGER.warning("Rate limited! Sleeping for 10 seconds...");
                Thread.sleep(10000);
                return translate(text); // Retry
            }
            if (responseCode != 200) {
                LOGGER.warning("Translation API failed with code: " + responseCode);
                return null;
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            // Parse response: [[["translated text","original text",null,null,1]],null,"hi"]
            JSONArray jsonArray = new JSONArray(response.toString());
            JSONArray parts = jsonArray.getJSONArray(0);
            StringBuilder translatedText = new StringBuilder();
            
            for (int i = 0; i < parts.length(); i++) {
                JSONArray part = parts.getJSONArray(i);
                translatedText.append(part.getString(0));
            }

            // Remove excessive spaces around punctuation sometimes added by translate
            return translatedText.toString().replaceAll(" \\.", ".").replaceAll(" ,", ",").trim();

        } catch (Exception e) {
            LOGGER.warning("Failed to translate text: '" + text + "'. Error: " + e.getMessage());
            return null;
        }
    }
}
