package silly.homak.tritium;

import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

public class TritiumUtil {

    public static final Color COLOR_FOLLY = new Color(255, 0, 79);
    public static final Color COLOR_ZERO = new Color(0, 0, 0, 0);

    // Math utils

    public static Vec3d rotateX(Vec3d v, double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new Vec3d(
                v.x,
                v.y * c - v.z * s,
                v.y * s + v.z * c
        );
    }

    public static Vec3d rotateY(Vec3d v, double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new Vec3d(
                v.x * c + v.z * s,
                v.y,
                -v.x * s + v.z * c
        );
    }

    public static Vec3d rotateZ(Vec3d v, double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new Vec3d(
                v.x * c - v.y * s,
                v.x * s + v.y * c,
                v.z
        );
    }

    // Buffer read/write utils

    public static void writeVec3d(PacketByteBuf buf, Vec3d v) {
        buf.writeDouble(v.x);
        buf.writeDouble(v.y);
        buf.writeDouble(v.z);
    }

    public static Vec3d readVec3d(PacketByteBuf buf) {
        return new Vec3d(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble()
        );
    }

    public static void writeEntity(PacketByteBuf buf, Entity entity) {
        buf.writeUuid(entity.getUuid());
    }

    public static Entity readEntity(PacketByteBuf buf, ServerWorld world) {
        return world.getEntity(buf.readUuid());
    }
}
