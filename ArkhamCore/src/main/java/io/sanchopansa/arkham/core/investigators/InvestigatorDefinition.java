package io.sanchopansa.arkham.core.investigators;

import io.sanchopansa.arkham.core.Expansion;

import java.util.List;

public record InvestigatorDefinition(
        Expansion expansion,
        String name,
        String title,
        int stamina,
        int sanity,
        SkillRecord speedSneak,
        SkillRecord fightWill,
        SkillRecord loreLuck,
        int focus,
        Blessing blessing,
        boolean retainer,
        boolean cultist,
        boolean hasLoan,
        boolean canLoan,
        String location,
        List<Investigator.Ability> abilities,
        StartingProperty startingProperty
) {
    public InvestigatorDefinition {
        abilities = List.copyOf(abilities);
    }
}
