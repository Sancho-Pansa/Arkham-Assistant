package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.monsters.Monster;

public class MonsterDeserializer extends AbstractDeserializer implements JsonDeserializer<Monster> {
    @Override
    public Monster deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonMonster = jsonElement.getAsJsonObject();

        String name = jsonMonster.get("name").getAsString();
        Expansion e = Expansion.fromString(jsonMonster.get("expansion").getAsString());
        String monsterType = optionallyDeserializeString(jsonMonster, "type", "NORMAL");
        String behavior = jsonMonster.get("movement").getAsString();
        String symbol = jsonMonster.get("symbol").getAsString();
        String flavor = optionallyDeserializeString(jsonMonster, "flavor", "");

        JsonObject stats = jsonMonster.getAsJsonObject("stats");
        int awareness = stats.get("awareness").getAsInt();
        int health = stats.get("hp").getAsInt();
        int horrorDamage = optionallyDeserializeInt(stats, "horrorDamage", 0);
        int combatDamage = optionallyDeserializeInt(stats, "combatDamage", 0);
        int horrorRating = optionallyDeserializeInt(stats, "horrorRating", 0);
        int combatRating = optionallyDeserializeInt(stats, "combatRating", 0);
        int overwhelming = optionallyDeserializeInt(stats, "overwhelming", 0);
        int nightmarish = optionallyDeserializeInt(stats, "nightmarish", 0);
        List<String> abilities = jsonMonster
                .get("abilities")
                .getAsJsonArray()
                .asList()
                .stream()
                .map(JsonElement::getAsString)
                .collect(Collectors.toUnmodifiableList());

        return new Monster(
                e,
                name,
                behavior,
                awareness,
                monsterType,
                symbol,
                health,
                horrorRating,
                horrorDamage,
                nightmarish,
                combatRating,
                combatDamage,
                overwhelming,
                abilities,
                flavor
        );
    }
}