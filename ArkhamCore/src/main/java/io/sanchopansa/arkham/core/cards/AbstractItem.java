package io.sanchopansa.arkham.core.cards;

import com.google.common.base.Enums;
import io.sanchopansa.arkham.core.Expansion;
import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * Абстрактный класс обозначающий "Предмет". Включает в себя Простые вещи, Уникальные вещи и Заклинания.
 * <p>
 * Хотя Заклинания немного отличаются, они считаются вещами в контексте потери, когда Сыщик теряет здоровье или рассудок
 */
public abstract sealed class AbstractItem extends AbstractCard permits CommonItem, UniqueItem, Spell {
    protected final int price;
    protected final ItemType itemType;
    protected final int hands;

    public AbstractItem(Expansion e,
                        String name,
                        CardType cardType,
                        int price,
                        ItemType itemType,
                        int hands,
                        CardEffect active,
                        CardEffect passive
    ) {
        super(e, name, cardType, active, passive);
        this.price = price;
        this.itemType = itemType;
        this.hands = hands;
    }

    public AbstractItem(Expansion e,
                        String name,
                        CardType cardType,
                        int price,
                        String itemType,
                        int hands,
                        CardEffect active,
                        CardEffect passive
    ) {
        this(e, name, cardType, price, ItemType.from(itemType), hands, active, passive);
    }

    public int getPrice() {
        return price;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public int getHands() {
        return hands;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("\n\tname", name)
                .append("\n\texpansion", expansion)
                .append("\n\tcardType", cardType)
                .append("\n\tprice", price)
                .append("\n\titemType", itemType)
                .append("\n\thands", hands)
                .append("\n\tactive", active)
                .append("\n\tpassive", passive)
                .append("\n")
                .toString();
    }

    public enum ItemType {
        NONE,
        MAGICAL,
        PHYSICAL,
        TASK,
        MISSION,
        TOME;

        public static ItemType from(String value) {
            return Enums.getIfPresent(ItemType.class, value).or(ItemType.NONE);
        }
    }
}
