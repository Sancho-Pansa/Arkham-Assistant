package io.sanchopansa.arkham.core.investigators;

import io.sanchopansa.arkham.core.AbstractGameElement;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.Phase;
import io.sanchopansa.arkham.core.cards.*;
import io.sanchopansa.arkham.core.monsters.Gate;
import io.sanchopansa.arkham.core.monsters.Monster;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Класс для описания Сыщика
 *
 * @author SanchoPansa
 */
public final class Investigator extends AbstractGameElement {
    // Основные характеристики
    private final String name;
    private final String title;
    private final Stat stamina;
    private final Stat sanity;
    private final Skill SS; // Speed-Sneak
    private final Skill FW; // Fight-Will
    private final Skill LL; // Lore-Luck
    private final Stat focus;
    private final List<Ability> abilities;
    private boolean alive = true;

    // Вторичные характеристики
    private Blessing blessing = Blessing.NONE;      // Благословение
    private boolean hasRetainer = false;            // Гонорар
    private boolean hasLoan = false;                // Ссуда
    private boolean canLoan = true;                 // Возможность брать ссуду
    private boolean silverTwilight = false;         // Членство в ЛСС
    private boolean sheriff = false;                // Статус шерифа

    // Имущество
    private int money = 0;
    private int clueTokens = 0;
    private final List<CommonItem> commonItems = new ArrayList<>();
    private final List<UniqueItem> uniqueItems = new ArrayList<>();
    private final List<Spell> spells = new ArrayList<>();
    private final List<SkillCard> skills = new ArrayList<>();
    private final List<Ally> allies = new ArrayList<>();
    private final List<AbstractCard> specials = new ArrayList<>();
    private final Queue<Monster> trophies = new ArrayDeque<>();
    private final Queue<Gate> gates = new ArrayDeque<>();

    public Investigator(Expansion e,
                        String name,
                        String title,
                        int stamina,
                        int sanity,
                        int minSpeed,
                        int maxSneak,
                        int minFight,
                        int maxWill,
                        int minLore,
                        int maxLuck,
                        int focus,
                        List<Ability> abilities
    ) {
        super(e);
        this.name = name;
        this.title = title;
        this.stamina = new Stat(stamina);
        this.sanity = new Stat(sanity);
        this.focus = new Stat(focus);
        this.SS = new Skill(minSpeed, maxSneak);
        this.FW = new Skill(minFight, maxWill);
        this.LL = new Skill(minLore, maxLuck);
        this.abilities = abilities;
    }

    public Investigator(InvestigatorDefinition definition) {
        this(
                definition.expansion(), definition.name(), definition.title(),
                definition.stamina(), definition.sanity(),
                definition.speedSneak().minBlue(), definition.speedSneak().maxRed(),
                definition.fightWill().minBlue(), definition.fightWill().maxRed(),
                definition.loreLuck().minBlue(), definition.loreLuck().maxRed(),
                definition.focus(), definition.abilities()
        );
        this.blessing = definition.blessing();
        this.hasRetainer = definition.retainer();
        this.hasLoan = definition.hasLoan();
        this.canLoan = definition.canLoan();
        this.silverTwilight = definition.cultist();
        this.money = definition.startingProperty().money();
        this.clueTokens = definition.startingProperty().clues();
    }

    public String getName() {
        return name;
    }

    public String getTitle() {
        return title;
    }

    public Stat getStamina() {
        return stamina;
    }

    public Stat getSanity() {
        return sanity;
    }

    public List<Ability> getAbilities() {
        return abilities;
    }

    public Skill getSS() {
        return SS;
    }

    public Skill getFW() {
        return FW;
    }

    public Skill getLL() {
        return LL;
    }

    public int getSpeed() {
        return this.SS.getBlueValue();
    }

    public int getSneak() {
        return this.SS.getRedValue();
    }

    public int getForce() {
        return this.FW.getBlueValue();
    }

    public int getWill() {
        return this.FW.getRedValue();
    }

    public int getLore() {
        return this.LL.getBlueValue();
    }

    public int getLuck() {
        return this.LL.getRedValue();
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public void addMoney(int delta) {
        this.money += delta;
    }

    public int getClueTokens() {
        return clueTokens;
    }

    public void setClueTokens(int clueTokens) {
        this.clueTokens = clueTokens;
    }

    public void addClueTokens(int delta) {
        this.clueTokens += delta;
    }

    public boolean hasRetainer() {
        return this.hasRetainer;
    }

    public void setRetainer(boolean flag) {
        this.hasRetainer = flag;
    }

    public void discardRetain() {
        this.hasRetainer = false;
    }

    public boolean hasLoan() {
        return this.hasLoan;
    }

    public void setLoan(boolean flag) {
        this.hasLoan = flag;
    }

    public boolean canLoan() {
        return this.canLoan;
    }

    public void setLoanAllowance(boolean flag) {
        this.canLoan = flag;
    }

    public void returnLoan() {
        this.hasLoan = false;
    }

    public void discardLoan() {
        this.hasLoan = false;
        this.canLoan = false;
    }

    public boolean isBlessed() {
        return this.blessing == Blessing.BLESSED;
    }

    public boolean isCursed() {
        return this.blessing == Blessing.CURSED;
    }

    public boolean isSheriff() {
        return this.sheriff;
    }

    public void setSheriff(boolean flag) {
        this.sheriff = flag;
    }

    public boolean isInSilverTwilight() {
        return this.silverTwilight;
    }

    public void setSilverTwilight(boolean flag) {
        this.silverTwilight = flag;
    }

    public void joinSilverTwilight() {
        this.silverTwilight = true;
    }

    public void leaveSilverTwilight() {
        this.silverTwilight = false;
    }

    public void bless() {
        this.blessing = this.blessing == Blessing.CURSED ? Blessing.NONE : Blessing.BLESSED;
    }

    public void curse() {
        this.blessing = this.blessing == Blessing.BLESSED ? Blessing.NONE : Blessing.CURSED;
    }

    public Stat getFocus() {
        return focus;
    }

    public void restoreFocus() {
        this.focus.refill();
    }

    public List<CommonItem> getCommonItems() {
        return commonItems;
    }

    public void addCommonItem(CommonItem item) {
        this.commonItems.add(item);
    }

    public boolean removeCommonItem(CommonItem item) {
        return this.commonItems.remove(item);
    }

    public List<UniqueItem> getUniqueItems() {
        return uniqueItems;
    }

    public void addUniqueItem(UniqueItem item) {
        this.uniqueItems.add(item);
    }

    public boolean removeUniqueItem(UniqueItem item) {
        return this.uniqueItems.remove(item);
    }

    public List<Spell> getSpells() {
        return spells;
    }

    public void addSpell(Spell spell) {
        this.spells.add(spell);
    }

    public boolean removeSpell(Spell spell) {
        return this.spells.remove(spell);
    }

    public List<SkillCard> getSkills() {
        return skills;
    }

    public void addSkill(SkillCard skill) {
        this.skills.add(skill);
    }

    public boolean removeSkill(SkillCard skill) {
        return this.skills.remove(skill);
    }

    public List<Ally> getAllies() {
        return allies;
    }

    public void addAlly(Ally ally) {
        this.allies.add(ally);
    }

    public boolean removeAlly(Ally ally) {
        return this.allies.remove(ally);
    }

    public List<AbstractCard> getSpecials() {
        return specials;
    }

    public void addSpecials(AbstractCard card) {
        this.specials.add(card);
    }

    public boolean removeSpecials(AbstractCard card) {
        return this.specials.remove(card);
    }

    public Queue<Monster> getTrophies() {
        return trophies;
    }

    public void addMonsterTrophy(Monster monster) {
        this.trophies.add(monster);
    }

    public boolean removeMonsterTrophy(Monster monster) {
        return this.trophies.remove(monster);
    }

    public Queue<Gate> getGates() {
        return gates;
    }

    public void addGateTrophy(Gate gate) {
        this.gates.add(gate);
    }

    public boolean removeGateTrophy(Gate gate) {
        return this.gates.remove(gate);
    }

    public boolean isAlive() {
        return this.alive;
    }

    public void kill() {
        this.alive = false;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Investigator {");
        sb.append("\n\tname='").append(name).append('\'');
        sb.append(",\n\ttitle='").append(title).append('\'');
        sb.append(",\n\texpansion=").append(expansion);
        sb.append(",\n\tstamina=").append(stamina);
        sb.append(",\n\tsanity=").append(sanity);
        sb.append(",\n\tSneak/Speed=").append(SS);
        sb.append(",\n\tFight/Will=").append(FW);
        sb.append(",\n\tLore/Luck=").append(LL);
        sb.append(",\n\tfocus=").append(focus);
        sb.append(",\n\tability=").append(abilities);
        sb.append(",\n\tblessing=").append(blessing);
        sb.append(",\n\thas retainer=").append(hasRetainer);
        sb.append(",\n\thas loan=").append(hasLoan);
        sb.append(",\n\tcan loan=").append(canLoan);
        sb.append(",\n\tis cultist=").append(silverTwilight);
        sb.append(",\n\tis sheriff=").append(sheriff);
        sb.append(",\n\tmoney=").append(money);
        sb.append(",\n\tclue tokens=").append(clueTokens);
        sb.append(",\n\tcommon items=").append(commonItems);
        sb.append(",\n\tunique items=").append(uniqueItems);
        sb.append(",\n\tspells=").append(spells);
        sb.append(",\n\tskills=").append(skills);
        sb.append(",\n\tallies=").append(allies);
        sb.append(",\n\tspecials=").append(specials);
        sb.append(",\n\tmonster trophies=").append(trophies);
        sb.append(",\n\tgate trophies=").append(gates);
        sb.append("\n}");
        return sb.toString();
    }

    public record Ability(String name, String description, Phase phase) {
        @Override
        public String toString() {
            return "InvestigatorAbility {" +
                    "\t\nname='" + name + '\'' +
                    ",\t\ndescription='" + description + '\'' +
                    ",\t\nphase=" + phase +
                    "\n}";
        }
    }
}
