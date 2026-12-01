package io.sanchopansa.arkham.core.cards;

import io.sanchopansa.arkham.core.AbstractGameElement;
import io.sanchopansa.arkham.core.Expansion;

import java.util.Objects;
import java.util.Optional;

public abstract class AbstractCard extends AbstractGameElement {
    protected final String name;
    protected final CardType cardType;
    protected final CardEffect active;
    protected final CardEffect passive;

    public AbstractCard(Expansion e, String name, CardType cardType) {
        super(e);
        this.name = name;
        this.cardType = cardType;
        this.active = null;
        this.passive = null;
    }

    public AbstractCard(Expansion e, String name, CardType cardType, CardEffect active, CardEffect passive) {
        super(e);
        this.name = name;
        this.cardType = cardType;
        this.active = active;
        this.passive = passive;
    }

    public abstract AbstractCard cloneItem();

    public String getName() {
        return name;
    }

    public CardType getCardType() {
        return cardType;
    }

    public Optional<CardEffect> getActive() {
        return Optional.ofNullable(active);
    }

    public Optional<CardEffect> getPassive() {
        return Optional.ofNullable(passive);
    }

    @Override
    public final boolean equals(Object o) {
        if(this == o) return true;
        if(!(o instanceof AbstractCard that)) return false;

        return name.equals(that.name) && cardType == that.cardType && this.expansion.equals(that.expansion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, cardType);
    }
}
