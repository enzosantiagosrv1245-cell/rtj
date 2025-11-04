package com.enzo.roles;

public enum Role {
    ANGEL("Anjo"),
    DEMON("Demônio"),
    JUDGE("Juiz"),
    NINJA("Ninja"),
    NECROMANCER("Necromante"),
    CIVIL("Civil"),
    WIZARD("Mago"),
    ARCHER("Arqueiro"),
    HEALER("Curandeiro"),
    TANK("Tanque"),
    ASSASSIN("Assassino"),
    MAGE("Feiticeiro"),
    ENGINEER("Engenheiro"),
    RANGER("Ranger"),
    BARD("Bardo"),
    KING("Rei"),
    THIEF("Ladrão"),
    PALADIN("Paladino"),
    WARLOCK("Bruxo"),
    PRIEST("Sacerdote");

    private final String display;

    Role(String display) {
        this.display = display;
    }

    public String getDisplay() {
        return display;
    }
}
