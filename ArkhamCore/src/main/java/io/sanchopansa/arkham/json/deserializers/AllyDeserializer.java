package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.*;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.cards.Ally;
import io.sanchopansa.arkham.core.cards.CardEffect;

import java.lang.reflect.Type;

public class AllyDeserializer extends AbstractDeserializer implements JsonDeserializer<Ally> {

    @Override
    public Ally deserialize(JsonElement jsonElement,
                            Type type,
                            JsonDeserializationContext jsonDeserializationContext
    ) throws JsonParseException {
        JsonObject jsonAlly = jsonElement.getAsJsonObject();
        String name = jsonAlly.get("name").getAsString();
        Expansion e = Expansion.fromString(jsonAlly.get("expansion").getAsString());
        CardEffect active = deserializeOrNull(jsonAlly, "active");
        CardEffect passive = deserializeOrNull(jsonAlly, "passive");
        CardEffect onDraw = deserializeOrNull(jsonAlly, "onDraw");

        return new Ally(
                e,
                name,
                active,
                passive,
                onDraw
        );
    }
}
