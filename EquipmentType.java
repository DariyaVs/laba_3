public enum EquipmentType {
    STOVE("Плита", 2),
    OVEN("Духовка", 1),
    GRILL("Гриль", 1);

    private final String title;
    private final int defaultCount;

    EquipmentType(String title, int defaultCount) {
        this.title = title;
        this.defaultCount = defaultCount;
    }

    public String getTitle() {
        return title;
    }

    public int getDefaultCount() {
        return defaultCount;
    }
}
