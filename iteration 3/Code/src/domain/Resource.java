package domain;

public abstract class Resource {

    private String resourceId;
    private String name;

    public Resource(String resourceId, String name) {
        this.resourceId = resourceId;
        this.name = name;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getName() {
        return name;
    }

    public abstract String getType();

    @Override
    public String toString() {
        return resourceId + "  " + getType() + ": " + name;
    }
}
