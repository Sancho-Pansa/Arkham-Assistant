package io.sanchopansa.arkham.json.deserializers;

import com.google.gson.*;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.Phase;
import io.sanchopansa.arkham.core.investigators.Investigator;

import java.lang.reflect.Type;
import java.util.Optional;
import java.util.stream.Collectors;

public class InvestigatorDeserializer extends AbstractDeserializer implements JsonDeserializer<Investigator> {
    @Override
    public Investigator deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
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

        JsonArray abilitiesJson = jsonInvestigator.get("abilities").getAsJsonArray();
        var abilities = abilitiesJson
                .asList()
                .stream()
                .map((JsonElement::getAsJsonObject)).map(jsonObject -> new Investigator.Ability(
                        jsonObject.get("name").getAsString(),
                        jsonObject.get("description").getAsString(),
                        Phase.valueOf(jsonObject.get("phase").getAsString())
                ))
                .collect(Collectors.toList()); // not "toList" to fit the old API requirements

        Investigator investigator = new Investigator(
                e,
                name,
                title,
                stamina,
                sanity,
                minSpeed,
                maxSneak,
                minFight,
                maxWill,
                minLore,
                maxLuck,
                focus,
                abilities
        );

        JsonObject possessionsJson = jsonInvestigator.get("possessions").getAsJsonObject();
        int money = optionallyDeserializeInt(possessionsJson, "money", 0);
        int clues = optionallyDeserializeInt(possessionsJson, "clues", 0);

        int blessingInt = optionallyDeserializeInt(jsonInvestigator, "blessing", 0);
        if (blessingInt == 1) {
            investigator.bless();
        } else if (blessingInt == -1) {
            investigator.curse();
        }

        boolean retainer = optionallyDeserializeBoolean(jsonInvestigator, "retainer", false);
        boolean cultist = optionallyDeserializeBoolean(jsonInvestigator, "cultist", false);
        boolean hasLoan = optionallyDeserializeBoolean(jsonInvestigator, "loan", false);
        boolean canLoan = optionallyDeserializeBoolean(jsonInvestigator, "allowedLoan", true);

        investigator.setMoney(money);
        investigator.setClueTokens(clues);
        investigator.setRetainer(retainer);
        investigator.setLoan(hasLoan);
        investigator.setLoanAllowance(canLoan);
        investigator.setSilverTwilight(cultist);

        return investigator;
    }

    private int getRandomsFromJson(JsonObject items) {
        return Optional.ofNullable(items).isEmpty() ? 0 : items.get("random").getAsInt();
    }

    private String[] getFixedFromJson(JsonObject items) {
        String[] result = new String[0];
        if(Optional.ofNullable(items).isPresent()) {
            result = items
                    .get("fixed")
                    .getAsJsonArray()
                    .asList()
                    .stream()
                    .map(JsonElement::getAsString)
                    .toArray(String[]::new);
        }
        return result;
    }
}
