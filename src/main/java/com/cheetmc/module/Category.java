package com.cheetmc.module;

public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Mouvement"),
    PLAYER("Joueur"),
    RENDER("Render"),
    MISC("Divers");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
