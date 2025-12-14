package planitpoker.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for JSON serialization/deserialization with proper LocalDateTime support.
 * Provides a configured Gson instance that can handle Java 8 time types.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class JsonUtil {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final Gson GSON_INSTANCE;
    
    static {
        GsonBuilder builder = new GsonBuilder();
        
        // Add LocalDateTime serializer/deserializer
        builder.registerTypeAdapter(LocalDateTime.class, 
            (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) -> 
                new JsonPrimitive(src.format(FORMATTER)));
        
        builder.registerTypeAdapter(LocalDateTime.class,
            (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) -> 
                LocalDateTime.parse(json.getAsString(), FORMATTER));
        
        GSON_INSTANCE = builder.create();
    }
    
    /**
     * Get the configured Gson instance
     * @return Gson instance with LocalDateTime support
     */
    public static Gson getGson() {
        return GSON_INSTANCE;
    }
    
    /**
     * Convert an object to JSON string
     * @param object The object to serialize
     * @return JSON string representation
     */
    public static String toJson(Object object) {
        return GSON_INSTANCE.toJson(object);
    }
    
    /**
     * Convert JSON string to object
     * @param json The JSON string
     * @param classOfT The class to deserialize to
     * @param <T> The type to deserialize to
     * @return Deserialized object
     */
    public static <T> T fromJson(String json, Class<T> classOfT) {
        return GSON_INSTANCE.fromJson(json, classOfT);
    }
}
