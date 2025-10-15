package com.planease.model;

public enum ExpenseCategory {
	VENUE,
	MUSIC,
    DECORATIONS,
    FOOD,
    DRINKS,
    ENTERTAINMENT,
    TRANSPORTATION,
    CLOTHES,
    MAKEUP,
    HAIR,
    RINGS,
    PHOTOS,
    OTHER;

    public static boolean isValidCategory(String input) {
        for (ExpenseCategory cat : ExpenseCategory.values()) {
            if (cat.name().equalsIgnoreCase(input)) {
                return true;
            }
        }
        return false;
    }
}
