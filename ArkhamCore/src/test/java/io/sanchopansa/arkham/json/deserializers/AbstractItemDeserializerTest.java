package io.sanchopansa.arkham.json.deserializers;

import io.sanchopansa.arkham.core.cards.AbstractCard;
import io.sanchopansa.arkham.core.cards.AbstractItem;
import io.sanchopansa.arkham.core.cards.BonusStats;
import io.sanchopansa.arkham.core.cards.CardEffect;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Nested
abstract sealed class AbstractItemDeserializerTest<T extends AbstractItem>
    extends AbstractGameElementDeserializerTest<AbstractItem>
        permits DeserializerTest.CommonItemDeserializerTest,
        DeserializerTest.UniqueItemDeserializerTest {

    @Test
    void handsHaveCorrectRange() {
        Arrays.stream(cards).forEach(item -> {
            assertTrue(item.getHands() >= 0 && item.getHands() < 3, item.getName());
        });
    }

    @Test
    void priceHaveCorrectRange() {
        Arrays.stream(cards).forEach(item -> {
            assertTrue(item.getPrice() >= 0, item.getName());
        });
    }

    @Test
    void checkActiveEffects() {
        var itemsWithActives = Arrays.stream(cards)
                .map(AbstractCard::getActive)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        var descriptions = itemsWithActives.stream().map(CardEffect::description);
        var bonuses = itemsWithActives.stream().map(CardEffect::bonuses);
        assertTrue(descriptions.noneMatch(Objects::isNull));
        assertTrue(bonuses.anyMatch(b -> b.equals(BonusStats.ZERO)));
    }
}
