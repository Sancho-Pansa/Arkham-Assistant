package io.sanchopansa.arkham.json.deserializers;

import io.sanchopansa.arkham.core.AbstractGameElement;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.cards.AbstractCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public abstract class AbstractCardDeserializerTest<T extends AbstractCard> {
    protected T[] cards;

    protected abstract T[] deserializeCards() throws IOException, URISyntaxException;

    protected abstract Set<Expansion> expectedExpansions();

    protected abstract Map<Expansion, Long> expectedCounts();

    @BeforeEach
    void loadCards() throws IOException, URISyntaxException {
        cards = deserializeCards();
    }

    @Test
    void arrayIsNotEmpty() {
        assertTrue(cards.length > 0);
    }

    @Test
    void correctExpansionSet() {
        var actual = Arrays.stream(cards)
                .map(AbstractGameElement::getExpansion)
                .collect(Collectors.toSet());

        assertEquals(expectedExpansions(), actual);
    }

    @Test
    void correctComposition() {
        var counts = Arrays.stream(cards)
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


}
