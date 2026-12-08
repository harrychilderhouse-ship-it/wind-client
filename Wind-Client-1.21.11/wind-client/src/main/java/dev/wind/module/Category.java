package dev.wind.module;

public enum Category {
    RENDER("Render"),
    WORLD("World"),
    PLAYER("Player"),
    MOVEMENT("Movement"),
    CLIENT("Client");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
