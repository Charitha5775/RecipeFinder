import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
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

/**
 * TranslateHindiToEnglish
 *
 * Connects to MongoDB Atlas and translates all Hindi (Devanagari) text fields
 * in the recipes collection to English using the Google Translate API.
 *
 * Fields translated: title, description, ingredients, instructions
 *
 * Usage:
 *   javac -cp ".;mongo-java-driver.jar;json-20231013.jar" TranslateHindiToEnglish.java
 *   java  -cp ".;mongo-java-driver.jar;json-20231013.jar" TranslateHindiToEnglish
 */
public class TranslateHindiToEnglish {

    // ── Atlas URI from backend/.env ──────────────────────────────────────────
    private static final String MONGO_URI =
        "mongodb+srv://charithavemuri17_db_user:ILN3jgXcgilKvazX@rf.7kcflaq.mongodb.net/recipefinder?appName=RF";
    private static final String DB_NAME         = "recipefinder";
    private static final String COLLECTION_NAME = "recipes";

    // Devanagari Unicode block (covers Hindi, Marathi, Sanskrit, etc.)
    private static final Pattern HINDI_PATTERN  = Pattern.compile("[\\u0900-\\u097F]");

    private static final Logger LOGGER = Logger.getLogger(TranslateHindiToEnglish.class.getName());

    // ── Rate-limit guard: ms to wait between translate() calls ───────────────
    private static final int TRANSLATE_DELAY_MS = 250;

    public static void main(String[] args) {
        LOGGER.info("Connecting to MongoDB Atlas ...");

        try (MongoClient client = MongoClients.create(MONGO_URI)) {
            MongoDatabase db         = client.getDatabase(DB_NAME);
            MongoCollection<Document> col = db.getCollection(COLLECTION_NAME);

            List<Document> allRecipes = col.find().into(new ArrayList<>());
            LOGGER.info("Loaded " + allRecipes.size() + " recipes from Atlas.");

            int updated = 0;
            int skipped = 0;
            int errors  = 0;

            for (Document recipe : allRecipes) {
                boolean needsUpdate = false;
                Document patch      = new Document();

                // ── 1. Title ─────────────────────────────────────────────────
                String title = recipe.getString("title");
                if (containsHindi(title)) {
                    String translated = translate(title);
                    if (translated != null) {
                        patch.append("title", translated);
                        needsUpdate = true;
                        LOGGER.info("Title translated: " + title + "  →  " + translated);
                    } else {
                        errors++;
                    }
                }

                // ── 2. Description ───────────────────────────────────────────
                String desc = recipe.getString("description");
                if (containsHindi(desc)) {
                    String translated = translate(desc);
                    if (translated != null) {
                        patch.append("description", translated);
                        needsUpdate = true;
                    } else {
                        errors++;
                    }
                }

                // ── 3. Ingredients ───────────────────────────────────────────
                List<String> ingredients = recipe.getList("ingredients", String.class);
                if (ingredients != null) {
                    List<String> translated = new ArrayList<>();
                    boolean anyHindi = false;
                    for (String ing : ingredients) {
                        if (containsHindi(ing)) {
                            String t = translate(ing);
                            translated.add(t != null ? t : ing);
                            anyHindi = true;
                        } else {
                            translated.add(ing);
                        }
                    }
                    if (anyHindi) {
                        patch.append("ingredients", translated);
                        needsUpdate = true;
                    }
                }

                // ── 4. Instructions ──────────────────────────────────────────
                List<String> instructions = recipe.getList("instructions", String.class);
                if (instructions != null) {
                    List<String> translated = new ArrayList<>();
                    boolean anyHindi = false;
                    for (String step : instructions) {
                        if (containsHindi(step)) {
                            String t = translate(step);
                            translated.add(t != null ? t : step);
                            anyHindi = true;
                        } else {
                            translated.add(step);
                        }
                    }
                    if (anyHindi) {
                        patch.append("instructions", translated);
                        needsUpdate = true;
                    }
                }

                // ── Persist changes ──────────────────────────────────────────
                if (needsUpdate) {
                    Bson filter = Filters.eq("_id", recipe.getObjectId("_id"));
                    col.updateOne(filter, new Document("$set", patch));
                    updated++;
                    LOGGER.info("[" + updated + "] Updated recipe id=" + recipe.getObjectId("_id"));
                } else {
                    skipped++;
                }
            }

            LOGGER.info("=== Done ===");
            LOGGER.info("Recipes translated & updated : " + updated);
            LOGGER.info("Recipes already in English   : " + skipped);
            LOGGER.info("Translation errors           : " + errors);

        } catch (Exception e) {
            LOGGER.severe("Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private static boolean containsHindi(String text) {
        return text != null && HINDI_PATTERN.matcher(text).find();
    }

    /**
     * Translates a string from Hindi (hi) to English (en) using the
     * Google Translate unofficial API (no key required).
     */
    private static String translate(String text) {
        if (text == null || text.trim().isEmpty()) return text;
        try {
            Thread.sleep(TRANSLATE_DELAY_MS);  // be polite to the free API

            String encoded = URLEncoder.encode(text, StandardCharsets.UTF_8.toString());
            String urlStr  = "https://translate.googleapis.com/translate_a/single"
                           + "?client=gtx&sl=hi&tl=en&dt=t&q=" + encoded;

            URL               url  = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(15_000);

            int code = conn.getResponseCode();
            if (code == 429) {
                LOGGER.warning("Rate-limited! Sleeping 15 s before retry …");
                Thread.sleep(15_000);
                return translate(text);           // single retry
            }
            if (code != 200) {
                LOGGER.warning("HTTP " + code + " for text: " + text.substring(0, Math.min(60, text.length())));
                return null;
            }

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);

                // Response format: [[ ["translated","original",...], ... ], null, "hi"]
                JSONArray root  = new JSONArray(sb.toString());
                JSONArray parts = root.getJSONArray(0);
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < parts.length(); i++) {
                    result.append(parts.getJSONArray(i).getString(0));
                }
                return result.toString()
                             .replaceAll(" \\.", ".")
                             .replaceAll(" ,", ",")
                             .trim();
            }
        } catch (Exception e) {
            LOGGER.warning("Translation failed for: '"
                + text.substring(0, Math.min(60, text.length())) + "' – " + e.getMessage());
            return null;
        }
    }
}
