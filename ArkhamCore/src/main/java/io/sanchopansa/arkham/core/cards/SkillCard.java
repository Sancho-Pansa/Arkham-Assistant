package io.sanchopansa.arkham.core.cards;

import io.sanchopansa.arkham.core.Expansion;
import org.apache.commons.lang3.builder.ToStringBuilder;

public final class SkillCard extends AbstractCard {
    private static final CardType CARD_TYPE = CardType.SKILL;

    public SkillCard(Expansion e,
                     String name,
                     CardEffect passive,
                     CardEffect active
    ) {
       super(e, name, CARD_TYPE, active, passive);
    }

    public SkillCard(Expansion e,
                     String name,
                     CardEffect passive) {
        this(e, name, passive, null);
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("\n\tname", name)
                .append("\n\texpansion", expansion)
                .append("\n\tactive", active)
                .append("\n\tpassive", passive)
                .append("\n")
                .toString();
    }

    @Override
    public SkillCard cloneItem() {
        return new SkillCard(
                this.expansion,
                this.name,
                this.passive,
                this.active
        );
    }
}
