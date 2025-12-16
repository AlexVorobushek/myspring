package core.context;

public enum ScopeType {
    SINGLETON,
    PROTOTYPE;

    public static ScopeType from(String value) {
        return value.equalsIgnoreCase("prototype")
                ? PROTOTYPE
                : SINGLETON;
    }
}
