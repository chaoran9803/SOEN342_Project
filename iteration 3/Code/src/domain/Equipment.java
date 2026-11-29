package domain;

public class Equipment extends Resource {

    public Equipment(String resourceId, String name) {
        super(resourceId, name);
    }

    @Override
    public String getType() {
        return "Equipment";
    }
}
