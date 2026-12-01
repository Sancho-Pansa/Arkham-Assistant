package io.sanchopansa.arkham.core.cards;

import io.sanchopansa.arkham.core.Phase;

public record CardEffect(
        String description,
        Phase phase,
        BonusStats bonuses
) {
    public static CardEffect NONE = new CardEffect("", Phase.ANY, BonusStats.ZERO);
}
