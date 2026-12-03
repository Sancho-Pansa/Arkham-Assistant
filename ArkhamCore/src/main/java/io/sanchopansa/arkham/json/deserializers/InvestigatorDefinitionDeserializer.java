package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.Phase;
import io.sanchopansa.arkham.core.investigators.*;

import java.lang.reflect.Type;
import java.util.Optional;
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

        int blessingInt = jsonInvestigator.get("blessing").getAsInt();
        Blessing blessing = blessingInt == 1 ? Blessing.BLESSED : blessingInt == -1 ? Blessing.CURSED : Blessing.NONE;

        boolean retainer = jsonInvestigator.get("retainer").getAsBoolean();
        boolean cultist = jsonInvestigator.get("cultist").getAsBoolean();
        boolean hasLoan = jsonInvestigator.get("loan").getAsBoolean();

        boolean canLoan = Optional.ofNullable(jsonInvestigator.get("allowedLoan"))
                .filter(nullable -> !nullable.isJsonNull())
                .map(JsonElement::getAsBoolean)
                .orElse(true);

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
        int money = possessionsJson.get("money").getAsInt();
        int clues = possessionsJson.get("clues").getAsInt();
        PossessionsGroup commons = Optional.ofNullable(possessionsJson.getAsJsonObject("commons"))
                .map(this::deserializeCardGroup)
                .orElseGet(() -> new PossessionsGroup(0, new String[0]));
        PossessionsGroup uniques = Optional.ofNullable(possessionsJson.getAsJsonObject("uniques"))
                .map(this::deserializeCardGroup)
                .orElseGet(() -> new PossessionsGroup(0, new String[0]));
        PossessionsGroup spells = Optional.ofNullable(possessionsJson.getAsJsonObject("spells"))
                .map(this::deserializeCardGroup)
                .orElseGet(() -> new PossessionsGroup(0, new String[0]));
        PossessionsGroup skills = Optional.ofNullable(possessionsJson.getAsJsonObject("skills"))
                .map(this::deserializeCardGroup)
                .orElseGet(() -> new PossessionsGroup(0, new String[0]));
        PossessionsGroup allies = Optional.ofNullable(possessionsJson.getAsJsonObject("allies"))
                .map(this::deserializeCardGroup)
                .orElseGet(() -> new PossessionsGroup(0, new String[0]));

        return new StartingProperty(
                money,
                clues,
                commons.random,
                commons.fixed,
                uniques.random,
                uniques.fixed,
                spells.random,
                spells.fixed,
                skills.random,
                skills.fixed,
                allies.random,
                allies.fixed
        );
    }

    private PossessionsGroup deserializeCardGroup(JsonObject cardGroupJson) {
        int randomItems = cardGroupJson.get("random").getAsInt();
        String[] fixedItems;
        var fixedJson = cardGroupJson.get("fixed").getAsJsonArray();
        if(Optional.ofNullable(fixedJson).isPresent()) {
            fixedItems = fixedJson
                    .getAsJsonArray()
                    .asList()
                    .stream()
                    .map(JsonElement::getAsString)
                    .toArray(String[]::new);
        } else {
            fixedItems = new String[0];
        }

        return new PossessionsGroup(
                randomItems,
                fixedItems
        );
    }

    private record PossessionsGroup(
            int random,
            String[] fixed
    ) {

    }
}
