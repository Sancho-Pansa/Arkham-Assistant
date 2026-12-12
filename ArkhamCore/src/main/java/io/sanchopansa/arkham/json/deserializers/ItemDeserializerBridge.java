package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.*;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.cards.*;

import java.lang.reflect.Type;

public sealed class ItemDeserializerBridge extends AbstractDeserializer implements JsonDeserializer<AbstractItem>
        permits SpellDeserializer, CommonItemDeserializer, UniqueItemDeserializer {
    private final Class<? extends AbstractItem> itemClass;

    public ItemDeserializerBridge(Class<? extends AbstractItem> itemClass) {
        this.itemClass = itemClass;
    }

    @Override
    public AbstractItem deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonAbstractItem = jsonElement.getAsJsonObject();
        String name = jsonAbstractItem.get("name").getAsString();
        Expansion e = Expansion.fromString(jsonAbstractItem.get("expansion").getAsString());
        String itemType = optionallyDeserializeString(jsonAbstractItem, "itemType", "NONE");
        int hands = optionallyDeserializeInt(jsonAbstractItem, "hands", 0);
        int cost = optionallyDeserializeInt(jsonAbstractItem, "cost", 0);
        CardEffect active = deserializeOrNull(jsonAbstractItem, "active");
        CardEffect passive = deserializeOrNull(jsonAbstractItem, "passive");

        if(itemClass.getName().equals(CommonItem.class.getName())) {
            return new CommonItem(e, name, cost, itemType, hands, active, passive);
        } else if(itemClass.getName().equals(UniqueItem.class.getName())) {
            return new UniqueItem(e, name, cost, itemType, hands, active, passive);
        } else if(itemClass.getName().equals(Spell.class.getName())) {
            int modifier = jsonAbstractItem.get("modifier").getAsInt();
            int sanityCost = jsonAbstractItem.get("sanityCost").getAsInt();
            return new Spell(e, name, modifier, sanityCost, hands, active);
        } else {
            return null;
        }
    }
}