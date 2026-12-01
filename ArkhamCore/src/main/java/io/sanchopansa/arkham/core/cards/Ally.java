package io.sanchopansa.arkham.core.cards;

import io.sanchopansa.arkham.core.Expansion;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Optional;

public final class Ally extends AbstractCard {
    private static final CardType CARD_TYPE = CardType.ALLY;

    private final CardEffect onDraw;

    public Ally(Expansion e,
                String name,
                CardEffect active,
                CardEffect passive,
                CardEffect onDraw
    ) {
        super(e, name, CARD_TYPE, active, passive);
        this.onDraw = onDraw;
    }

    public Optional<CardEffect> getOnDraw() {
        return Optional.ofNullable(onDraw);
    }

    @Override
    public Ally cloneItem() {
        return new Ally(
                this.expansion,
                this.name,
                this.active,
                this.passive,
                this.onDraw
        );
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("\n\tname", name)
                .append("\n\texpansion", expansion)
                .append("\n\tcardType", cardType)
                .append("\n\tonDraw", onDraw)
                .append("\n\tactive", active)
                .append("\n\tpassive", passive)
                .append("\n")
                .toString();
    }
}
