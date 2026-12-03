package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.JsonObject;
import io.sanchopansa.arkham.core.Phase;
import io.sanchopansa.arkham.core.cards.BonusStats;
import io.sanchopansa.arkham.core.cards.CardEffect;

public abstract class AbstractDeserializer {
    /**
     * Производит десериализацию указанного поля в JSON-объекте, если указанное поле существует.
     * Если не существует, вернет предписанное значение.
     *
     * @param jsonObject Экземпляр JSONObject
     * @param field   Имя-ключ поля JSON'а
     * @param or      Резервное значение, если у указанного ключа нет значения.
     * @return Число из JSON, либо резервное значение
     */
    protected int optionallyDeserialize(JsonObject jsonObject, String field, int or) {
        return jsonObject.has(field) ? jsonObject.get(field).getAsInt() : or;
    }

    /**
     * Производит десериализацию указанного поля в JSON-объекте, если указанное поле существует.
     * Если не существует, вернет предписанное значение.
     *
     * @param jsonObject Экземпляр JSONObject
     * @param field   Имя-ключ поля JSON'а
     * @param or      Резервное значение, если у указанного ключа нет значения.
     * @return Строка из JSON, либо резервное значение
     */
    protected String optionallyDeserialize(JsonObject jsonObject, String field, String or) {
        return jsonObject.has(field) ? jsonObject.get(field).getAsString() : or;
    }

    protected BonusStats optionallyDeserialize(JsonObject jsonObj, String field) {
        if(jsonObj.has(field)) {
            JsonObject statsJson = jsonObj.getAsJsonObject(field);
            var statsBuilder = BonusStats.createBuilder();

            statsBuilder
                    .speed(optionallyDeserialize(statsJson, "speed", 0))
                    .sneak(optionallyDeserialize(statsJson, "sneak", 0))
                    .fight(optionallyDeserialize(statsJson, "fight", 0))
                    .will(optionallyDeserialize(statsJson, "will", 0))
                    .lore(optionallyDeserialize(statsJson, "lore", 0))
                    .luck(optionallyDeserialize(statsJson, "luck", 0))
                    .combat(optionallyDeserialize(statsJson, "combat", 0))
                    .horror(optionallyDeserialize(statsJson, "horror", 0))
                    .evade(optionallyDeserialize(statsJson, "evade", 0))
                    .spell(optionallyDeserialize(statsJson, "spell", 0))
                    .stamina(optionallyDeserialize(statsJson, "stamina", 0))
                    .sanity(optionallyDeserialize(statsJson, "sanity", 0));

            return statsBuilder.build();
        } else {
            return BonusStats.ZERO;
        }
    }

    /**
     * Десериализация JSON, обозначающего эффект карты (Effect.schema.json);
     * <p>
     * Эффект карты может иметь описание, допустимую фазу и/или набор бонусов
     * @param jsonObject Экземпляр JSONObject
     * @param field Имя-ключ поля JSON
     * @return Экземпляр класса CardEffect или null
     */
    protected CardEffect deserializeOrNull(JsonObject jsonObject, String field) {
        if (!jsonObject.has(field)) {
            return null;
        }
        JsonObject effectJson = jsonObject.getAsJsonObject(field);
        String description = optionallyDeserialize(effectJson, "description", "");
        Phase phase = effectJson.has("phase") ? Phase.from(effectJson.get("phase").getAsString()) : Phase.ANY;
        BonusStats bonuses = optionallyDeserialize(effectJson, "bonuses");
        return new CardEffect(description, phase, bonuses);
    }
}
