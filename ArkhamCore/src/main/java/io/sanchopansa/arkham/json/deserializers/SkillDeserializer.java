package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.*;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.cards.CardEffect;
import io.sanchopansa.arkham.core.cards.SkillCard;

import java.lang.reflect.Type;

public class SkillDeserializer extends AbstractDeserializer implements JsonDeserializer<SkillCard> {

    @Override
    public SkillCard deserialize(JsonElement jsonElement,
                                 Type type,
                                 JsonDeserializationContext jsonDeserializationContext
    ) throws JsonParseException {
        JsonObject jsonSkill = jsonElement.getAsJsonObject();

        String name = jsonSkill.get("name").getAsString();
        Expansion e = Expansion.fromString(jsonSkill.get("expansion").getAsString());
        CardEffect passive = deserializeOrNull(jsonSkill, "passive");
        CardEffect active = deserializeOrNull(jsonSkill, "active");

        return new SkillCard(e, name, passive, active);
    }
}
