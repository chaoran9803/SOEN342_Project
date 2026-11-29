package domain;

public class HumanRole extends Resource {

    private String roleName;

    public HumanRole(String resourceId, String name, String roleName) {
        super(resourceId, name);
        this.roleName = roleName;
    }

    public String getRoleName() {
        return roleName;
    }

    @Override
    public String getType() {
        return "Human role";
    }
}
