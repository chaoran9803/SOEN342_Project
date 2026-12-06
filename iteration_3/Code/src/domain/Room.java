package domain;

public class Room extends Resource {

    private String roomNumber;

    public Room(String resourceId, String name, String roomNumber) {
        super(resourceId, name);
        this.roomNumber = roomNumber;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    @Override
    public String getType() {
        return "Room";
    }
}
