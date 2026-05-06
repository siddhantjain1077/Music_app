package com.ldt.musicr.db;

import android.os.Handler;
import android.os.Looper;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;

import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MongoManager {
    // We will construct this dynamically to handle special characters in password
    // AND switch to standard mongodb:// format to avoid SRV lookup crash on Android
    private static String getConnectionString() {
        try {
            String user = URLEncoder.encode("filmovies2208_db_user", "UTF-8");
            String pass = URLEncoder.encode("Siddhant@1603", "UTF-8");
            
            // Note: Since SRV (mongodb+srv://) crashes Android, we use the standard format.
            // These hosts are the specific shard addresses for the 'zq6mnj9' cluster.
            return "mongodb://" + user + ":" + pass + "@" +
                    "musiccluster-shard-00-00.zq6mnj9.mongodb.net:27017," +
                    "musiccluster-shard-00-01.zq6mnj9.mongodb.net:27017," +
                    "musiccluster-shard-00-02.zq6mnj9.mongodb.net:27017" +
                    "/MusicDB?ssl=true&replicaSet=atlas-13z6mn-shard-0&authSource=admin&retryWrites=true&w=majority";
        } catch (Exception e) {
            return "";
        }
    }
    
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static MongoClient mongoClient;

    public interface Callback<T> {
        void onComplete(T result);
        void onError(Exception e);
    }

    private static MongoDatabase getDatabase() {
        if (mongoClient == null) {
            mongoClient = MongoClients.create(getConnectionString());
        }
        return mongoClient.getDatabase("MusicDB");
    }

    public static void login(final String email, final String password, final Callback<Document> callback) {
        executor.execute(() -> {
            try {
                MongoCollection<Document> collection = getDatabase().getCollection("users");
                Document user = collection.find(eq("email", email)).first();
                
                if (user != null && password.equals(user.getString("password"))) {
                    mainHandler.post(() -> callback.onComplete(user));
                } else {
                    mainHandler.post(() -> callback.onComplete(null));
                }
            } catch (final Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    public static void register(final String email, final String password, final Callback<Boolean> callback) {
        executor.execute(() -> {
            try {
                MongoCollection<Document> collection = getDatabase().getCollection("users");
                // Check if user exists
                if (collection.find(eq("email", email)).first() != null) {
                    mainHandler.post(() -> callback.onComplete(false)); // User exists
                    return;
                }
                
                Document newUser = new Document("email", email).append("password", password);
                collection.insertOne(newUser);
                mainHandler.post(() -> callback.onComplete(true));
            } catch (final Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }
}
