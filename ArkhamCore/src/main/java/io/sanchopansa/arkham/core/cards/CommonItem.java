package io.sanchopansa.arkham.core.cards;

import io.sanchopansa.arkham.core.Expansion;

public final class CommonItem extends AbstractItem {
    private static final CardType CARD_TYPE = CardType.COMMON_ITEM;

    public CommonItem(Expansion e,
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
    public CommonItem cloneItem() {
        return new CommonItem(
                this.expansion,
                this.name,
                this.price,
                this.itemType.toString(),
                this.hands,
                this.active,
                this.passive
        );
    }
}
