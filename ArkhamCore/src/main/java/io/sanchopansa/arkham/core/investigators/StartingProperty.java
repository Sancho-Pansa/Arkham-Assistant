package io.sanchopansa.arkham.core.investigators;

import java.util.List;

public record StartingProperty(
        int money,
        int clues,
        CardGroup commonItems,
        CardGroup uniqueItems,
        CardGroup spells,
        CardGroup skills,
        CardGroup allies,
        int trophies,
        int gates
) {
    public record CardGroup(int random, List<String> fixed) {
        public CardGroup {
            fixed = List.copyOf(fixed);
        }
    }
}
