package gui.grabber;

import java.util.Objects;

public class Entity {
    private final String deviceType;
    private final String id;

    public Entity(String deviceType, String id) {
        this.deviceType = deviceType;
        this.id = id;
    }

    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Entity entity = (Entity) o;
        return Objects.equals(id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Entity{" +
                "id='" + id + '\'' +
                '}';
    }

    public String getDeviceType() {
        return deviceType;
    }
}
