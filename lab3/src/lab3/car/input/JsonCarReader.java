package lab3.car.input;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import lab3.logging.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonCarReader implements CarReader {
    private static final Gson JSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    @Override
    public CarBatch read(Path path, Logger logger) throws IOException {
        CarInput input = new CarInput(logger);
        try (var file = Files.newBufferedReader(path)) {
            // check the file syntax before checking the cars one by one
            JsonElement root = JSON.fromJson(file, JsonElement.class);
            // accept a plain list or a list inside a cars field
            if (root != null && root.isJsonObject() && root.getAsJsonObject().has("cars")) {
                root = root.getAsJsonObject().get("cars");
            }
            if (root == null || !root.isJsonArray()) {
                throw new IOException("Expected an array of cars in " + path);
            }
            int index = 0;
            for (JsonElement item : root.getAsJsonArray()) {
                String source = "JSON item " + (++index);
                if (!item.isJsonObject()) {
                    input.reject(source, null, new InvalidCarException("expected a car object"));
                    continue;
                }
                JsonObject car = item.getAsJsonObject();
                String id = scalar(car, "id");
                try {
                    input.add(source, field(car, "id"), field(car, "type"), field(car, "passengers"),
                            field(car, "isDining"), field(car, "consumption"));
                } catch (InvalidCarException error) {
                    input.reject(source, id, error);
                }
            }
        } catch (JsonParseException error) {
            throw new IOException("Could not read JSON in " + path + ": " + error.getMessage(), error);
        }
        return input.batch();
    }

    // read the car id as text for the error message
    private static String scalar(JsonObject car, String field) {
        JsonElement value = car.get(field);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }

    private static String field(JsonObject car, String name) throws InvalidCarException {
        JsonElement value = car.get(name);
        if (value == null || value.isJsonNull()) {
            return null;
        }
        if (!value.isJsonPrimitive()) {
            throw new InvalidCarException(name + " must be a single value");
        }
        var item = value.getAsJsonPrimitive();
        boolean validType = switch (name) {
            case "id", "consumption" -> item.isNumber();
            case "isDining" -> item.isBoolean();
            default -> item.isString();
        };
        if (!validType) {
            throw new InvalidCarException("wrong JSON type for " + name);
        }
        return item.getAsString();
    }
}
