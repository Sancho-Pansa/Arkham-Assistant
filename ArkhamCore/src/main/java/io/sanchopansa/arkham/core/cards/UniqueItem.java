package io.sanchopansa.arkham.core.cards;

import io.sanchopansa.arkham.core.Expansion;

public final class UniqueItem extends AbstractItem {
    private static final CardType CARD_TYPE = CardType.UNIQUE_ITEM;

    public UniqueItem(Expansion e,
                      String name,
                      int price,
                      ItemType itemType,
                      int hands,
                      CardEffect active,
                      CardEffect passive
    ) {
        super(e, name, CARD_TYPE, price, itemType, hands, active, passive);
    }

    public UniqueItem(Expansion e,
                      String name,
                      int price,
                      String itemType,
                      int hands,
                      CardEffect active,
                      CardEffect passive
    ) {
        super(e, name, CARD_TYPE, price, itemType, hands, active, passive);
    }

    @Override
    public UniqueItem cloneItem() {
        return new UniqueItem(
                this.expansion,
                this.name,
                this.price,
                this.itemType.toString(),
                this.hands,
                this.passive,
                this.active
        );
    }
}
