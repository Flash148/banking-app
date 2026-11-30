package com.bank.util;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import io.github.cdimascio.dotenv.Dotenv;

public class MongoConnectionManager {
    private static final Dotenv dotenv = Dotenv.configure()
            .directory(System.getProperty("user.dir"))
            .filename(".env.local")
            .load();

    private static final String USERNAME = dotenv.get("MONGO_USERNAME");
    private static final String PASSWORD = dotenv.get("MONGO_PASSWORD");
    private static final String CLUSTER = dotenv.get("MONGO_CLUSTER");
    private static final String DATABASE = dotenv.get("MONGO_DATABASE");

    private static final String URI = "mongodb+srv://"
            + URLEncoder.encode(USERNAME, StandardCharsets.UTF_8)
            + ":"
            + URLEncoder.encode(PASSWORD, StandardCharsets.UTF_8)
            + "@"
            + CLUSTER
            + "/";

    private static final MongoClient mongoClient = MongoClients.create(URI);
    private static final MongoDatabase database = mongoClient.getDatabase(DATABASE);
    public static MongoDatabase getDatabase() {return database;}
    public static void closeConnection(){mongoClient.close();}


    public static void testConnection() {
        try {
                database.runCommand(new Document("ping", 1));
                System.out.println("Successfully connected to MongoDB");
        } catch (Exception e){
                System.err.println("MongoDB connection failed");
                e.printStackTrace();
        }

    }
}


