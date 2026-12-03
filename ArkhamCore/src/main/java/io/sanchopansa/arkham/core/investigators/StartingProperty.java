package io.sanchopansa.arkham.core.investigators;

public record StartingProperty(
        int money,
        int clues,
        int randomCommonItems,
        String[] fixedCommonItems,
        int randomUniqueItems,
        String[] fixedUniqueItems,
        int randomSpells,
        String[] fixedSpells,
        int randomSkills,
        String[] fixedSkillCards,
        int randomAllies,
        String[] fixedAllies
) {

}
