package common.Models;

import com.google.gson.JsonObject;

public class Star {
    // Fields (attributes)
    private String id;
    private String name;

    // Constructor
    public Star(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public JsonObject toJsonObject() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("starId", id);
        jsonObject.addProperty("starName", name);
        return jsonObject;
    }
}

