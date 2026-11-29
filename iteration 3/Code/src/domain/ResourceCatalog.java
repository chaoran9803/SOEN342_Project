package domain;

import java.util.ArrayList;
import java.util.List;

public class ResourceCatalog {

    private List<Resource> resources = new ArrayList<>();

    public Resource findResource(String resourceId) {
        for (Resource resource : resources) {
            if (resource.getResourceId().equalsIgnoreCase(resourceId)) {
                return resource;
            }
        }
        return null;
    }

    public void add(Resource resource) {
        resources.add(resource);
    }

    public List<Resource> getResources() {
        return resources;
    }
}
