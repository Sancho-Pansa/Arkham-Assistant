package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.Phase;
import io.sanchopansa.arkham.core.investigators.*;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public class InvestigatorDefinitionDeserializer extends AbstractDeserializer implements JsonDeserializer<InvestigatorDefinition> {

    @Override
    public InvestigatorDefinition deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) {
        JsonObject jsonInvestigator = jsonElement.getAsJsonObject();
        String name = jsonInvestigator.get("name").getAsString();
        String title = jsonInvestigator.get("title").getAsString();
        Expansion e = Expansion.fromString(jsonInvestigator.get("expansion").getAsString());

        int stamina = jsonInvestigator.get("stamina").getAsInt();
        int sanity = jsonInvestigator.get("sanity").getAsInt();

        int minSpeed = jsonInvestigator.get("minSpeed").getAsInt();
        int maxSneak = jsonInvestigator.get("maxSneak").getAsInt();
        int minFight = jsonInvestigator.get("minFight").getAsInt();
        int maxWill = jsonInvestigator.get("maxWill").getAsInt();
        int minLore = jsonInvestigator.get("minLore").getAsInt();
        int maxLuck = jsonInvestigator.get("maxLuck").getAsInt();
        int focus = jsonInvestigator.get("focus").getAsInt();

        int blessingInt = optionallyDeserializeInt(jsonInvestigator, "blessing", 0);
        Blessing blessing = blessingInt == 1 ? Blessing.BLESSED : blessingInt == -1 ? Blessing.CURSED : Blessing.NONE;

        boolean retainer = optionallyDeserializeBoolean(jsonInvestigator, "retainer", false);
        boolean cultist = optionallyDeserializeBoolean(jsonInvestigator, "cultist", false);
        boolean hasLoan = optionallyDeserializeBoolean(jsonInvestigator, "loan", false);
        boolean canLoan = optionallyDeserializeBoolean(jsonInvestigator, "allowedLoan", true);

        String location = jsonInvestigator.get("location").getAsString();

        var abilities = jsonInvestigator.get("abilities").getAsJsonArray()
                .asList()
                .stream()
                .map((JsonElement::getAsJsonObject)).map(jsonObject -> new Investigator.Ability(
                        jsonObject.get("name").getAsString(),
                        jsonObject.get("description").getAsString(),
                        Phase.valueOf(jsonObject.get("phase").getAsString())
                ))
                .collect(Collectors.toList()); // not "toList" to fit the old API requirements

        var possessions = deserializePossessions(jsonInvestigator.get("possessions").getAsJsonObject());

        return new InvestigatorDefinition(
                e,
                name,
                title,
                stamina,
                sanity,
                new SkillRecord(minSpeed, maxSneak),
                new SkillRecord(minFight, maxWill),
                new SkillRecord(minLore, maxLuck),
                focus,
                blessing,
                retainer,
                cultist,
                hasLoan,
                canLoan,
                location,
                abilities,
                possessions
        );
    }

    private StartingProperty deserializePossessions(JsonObject possessionsJson) {
        BiFunction<JsonObject, String, StartingProperty.CardGroup> cardGroupMapper = ((jsonObject, s) ->
                Optional.ofNullable(jsonObject.getAsJsonObject(s))
                        .map(this::deserializeCardGroup)
                        .orElseGet(() -> new StartingProperty.CardGroup(0, List.of())));

        int money = possessionsJson.get("money").getAsInt();
        int clues = possessionsJson.get("clues").getAsInt();

        StartingProperty.CardGroup commons = cardGroupMapper.apply(possessionsJson, "commons");
        StartingProperty.CardGroup uniques = cardGroupMapper.apply(possessionsJson, "uniques");
        StartingProperty.CardGroup spells  = cardGroupMapper.apply(possessionsJson, "spells");
        StartingProperty.CardGroup skills  = cardGroupMapper.apply(possessionsJson, "skills");
        StartingProperty.CardGroup allies  = cardGroupMapper.apply(possessionsJson, "allies");

        int trophies = optionallyDeserializeInt(possessionsJson, "trophies", 0);
        int gates = optionallyDeserializeInt(possessionsJson, "gates", 0);

        return new StartingProperty(
                money,
                clues,
                commons,
                uniques,
                spells,
                skills,
                allies,
                trophies,
                gates
        );
    }

    private StartingProperty.CardGroup deserializeCardGroup(JsonObject cardGroupJson) {
        int randomItems = cardGroupJson.get("random").getAsInt();
        List<String> fixedItems;
        var fixedJson = cardGroupJson.get("fixed").getAsJsonArray();
        if(Optional.ofNullable(fixedJson).isPresent()) {
            fixedItems = fixedJson
                    .getAsJsonArray()
                    .asList()
                    .stream()
                    .map(JsonElement::getAsString)
                    .collect(Collectors.toList());
        } else {
            fixedItems = List.of();
        }

        return new StartingProperty.CardGroup(
                randomItems,
                fixedItems
        );
    }
}
