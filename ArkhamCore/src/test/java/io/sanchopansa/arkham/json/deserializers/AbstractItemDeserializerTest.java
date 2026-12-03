package io.sanchopansa.arkham.json.deserializers;

import io.sanchopansa.arkham.core.AbstractGameElement;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.cards.AbstractCard;
import io.sanchopansa.arkham.core.cards.AbstractItem;
import io.sanchopansa.arkham.core.cards.BonusStats;
import io.sanchopansa.arkham.core.cards.CardEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Nested
abstract sealed class AbstractItemDeserializerTest<T extends AbstractItem>
        permits DeserializerTest.CommonItemDeserializerTest,
        DeserializerTest.UniqueItemDeserializerTest {

    protected T[] items;

    protected abstract T[] deserializeItems() throws IOException, URISyntaxException;

    protected abstract Set<Expansion> expectedExpansions();

    protected abstract Map<Expansion, Long> expectedCounts();

    @BeforeEach
    void loadItems() throws IOException, URISyntaxException {
        items = deserializeItems();
    }

    @Test
    void arrayIsNotEmpty() {
        assertTrue(items.length > 0);
    }

    @Test
    void correctExpansionSet() {
        var actual = Arrays.stream(items)
                .map(AbstractGameElement::getExpansion)
                .collect(Collectors.toSet());

        assertEquals(expectedExpansions(), actual);
    }

    @Test
    void correctComposition() {
        var counts = Arrays.stream(items)
                .collect(Collectors.groupingBy(
                        AbstractGameElement::getExpansion,
                        Collectors.counting()
                ));
        expectedCounts().forEach(((expansion, expected) -> {
            assertEquals(
                    expected,
                    counts.getOrDefault(expansion, 0L),
                    expansion.toString()
            );
        }));
    }

    @Test
    void handsHaveCorrectRange() {
        Arrays.stream(items).forEach(item -> {
            assertTrue(item.getHands() >= 0 && item.getHands() < 3, item.getName());
        });
    }

    @Test
    void priceHaveCorrectRange() {
        Arrays.stream(items).forEach(item -> {
            assertTrue(item.getPrice() >= 0, item.getName());
        });
    }

    @Test
    void checkActiveEffects() {
        var itemsWithActives = Arrays.stream(items)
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
