package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import kg.attractor.java.model.Candidate;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonUtils {

    private static final Gson gson = new Gson();
    private static final String pathOfCandidates = "src/json/candidates.json";

    public static void writeCandidates(List<Candidate> candidates){
        jsonWriter(pathOfCandidates, candidates);
    }

    public static List<Candidate> loadCandidates(){
        return jsonReader(pathOfCandidates, Candidate.class);
    }

    public static <T> void jsonWriter(String filePath, List<T> list) {

        try {
            Gson gsonPretty = new GsonBuilder().setPrettyPrinting().create();

            String json = gsonPretty.toJson(list);

            Files.writeString(Path.of(filePath), json, StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи файла: " + filePath, e);
        }
    }

    public static <T> List<T> jsonReader(String filePath, Class<T> tClass){
        try (FileReader reader = new FileReader(filePath)) {

            Type listType = TypeToken.getParameterized(List.class, tClass).getType();

            return gson.fromJson(reader, listType);

        }catch (IOException e){
            throw new RuntimeException("Ошибка чтения файла: " + filePath, e);
        }
    }
}
