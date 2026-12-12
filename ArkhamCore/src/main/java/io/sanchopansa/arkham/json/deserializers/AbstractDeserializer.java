package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.sanchopansa.arkham.core.Phase;
import io.sanchopansa.arkham.core.cards.BonusStats;
import io.sanchopansa.arkham.core.cards.CardEffect;

import java.util.Optional;

public abstract class AbstractDeserializer {
    /**
     * Производит десериализацию указанного поля в JSON-объекте, если указанное поле существует.
     * Если не существует, вернет предписанное значение.
     *
     * @param jsonObject Экземпляр JSONObject
     * @param field      Имя-ключ поля JSON'а
     * @param or         Резервное значение, если у указанного ключа нет значения.
     * @return Число из JSON, либо резервное значение
     */
    protected int optionallyDeserializeInt(JsonObject jsonObject, String field, int or) {
        return Optional.ofNullable(jsonObject.get(field))
                .filter(nullable -> !nullable.isJsonNull())
                .map(JsonElement::getAsInt)
                .orElse(or);
    }

    /**
     * Производит десериализацию указанного поля в JSON-объекте, если указанное поле существует.
     * Если не существует, вернет предписанное значение.
     *
     * @param jsonObject Экземпляр JSONObject
     * @param field      Имя-ключ поля JSON'а
     * @param or         Резервное значение, если у указанного ключа нет значения.
     * @return Строка из JSON, либо резервное значение
     */
    protected String optionallyDeserializeString(JsonObject jsonObject, String field, String or) {
        return Optional.ofNullable(jsonObject.get(field))
                .filter(nullable -> !nullable.isJsonNull())
                .map(JsonElement::getAsString)
                .orElse(or);
    }

    /**
     * Производит десериализацию указанного поля в JSON-объекте, если указанное поле существует.
     * Если не существует, вернет предписанное значение.
     *
     * @param jsonObject Экземпляр JSONObject
     * @param field      Имя-ключ поля JSON'а
     * @param or         Резервное значение, если у указанного ключа нет значения.
     * @return Строка из JSON, либо резервное значение
     */
    protected boolean optionallyDeserializeBoolean(JsonObject jsonObject, String field, boolean or) {
        return Optional.ofNullable(jsonObject.get(field))
                .filter(nullable -> !nullable.isJsonNull())
                .map(JsonElement::getAsBoolean)
                .orElse(or);
    }

    protected BonusStats optionallyDeserializeBonusStats(JsonObject jsonObject, String field) {
        return Optional.ofNullable(jsonObject.get(field))
                .filter(nullable -> !nullable.isJsonNull())
                .map(JsonElement::getAsJsonObject)
                .map((statsJson -> {
                    var statsBuilder = BonusStats.createBuilder();

                    statsBuilder
                            .speed(optionallyDeserializeInt(statsJson, "speed", 0))
                            .sneak(optionallyDeserializeInt(statsJson, "sneak", 0))
                            .fight(optionallyDeserializeInt(statsJson, "fight", 0))
                            .will(optionallyDeserializeInt(statsJson, "will", 0))
                            .lore(optionallyDeserializeInt(statsJson, "lore", 0))
                            .luck(optionallyDeserializeInt(statsJson, "luck", 0))
                            .combat(optionallyDeserializeInt(statsJson, "combat", 0))
                            .horror(optionallyDeserializeInt(statsJson, "horror", 0))
                            .evade(optionallyDeserializeInt(statsJson, "evade", 0))
                            .spell(optionallyDeserializeInt(statsJson, "spell", 0))
                            .stamina(optionallyDeserializeInt(statsJson, "stamina", 0))
                            .sanity(optionallyDeserializeInt(statsJson, "sanity", 0));

                    return statsBuilder.build();
                }))
                .orElse(BonusStats.ZERO);
    }

    /**
     * Десериализация JSON, обозначающего эффект карты (Effect.schema.json);
     * <p>
     * Эффект карты может иметь описание, допустимую фазу и/или набор бонусов
     *
     * @param jsonObject Экземпляр JSONObject
     * @param field      Имя-ключ поля JSON
     * @return Экземпляр класса CardEffect или null
     */
    protected CardEffect deserializeOrNull(JsonObject jsonObject, String field) {
        if(!jsonObject.has(field)) {
            return null;
        }
        JsonObject effectJson = jsonObject.getAsJsonObject(field);
        String description = optionallyDeserializeString(effectJson, "description", "");
        Phase phase = effectJson.has("phase") ? Phase.from(effectJson.get("phase").getAsString()) : Phase.ANY;
        BonusStats bonuses = optionallyDeserializeBonusStats(effectJson, "bonuses");
        return new CardEffect(description, phase, bonuses);
    }
}
