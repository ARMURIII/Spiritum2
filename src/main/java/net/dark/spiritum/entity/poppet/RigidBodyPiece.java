package net.dark.spiritum.entity.poppet;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Rigid-body math adapted from Asterion's ragdolls. */
public final class RigidBodyPiece {
    public Vec3 position, velocity, angularVelocity;
    public final Vec3 half;
    public final double mass;
    public final Quaternionf orientation = new Quaternionf();
    public Vec3 childAnchor = Vec3.ZERO, parentAnchor = Vec3.ZERO;

    public RigidBodyPiece(Vec3 position, Vec3 velocity, Vec3 half, double mass, Vec3 spin) {
        this.position = position;
        this.velocity = velocity;
        this.half = half;
        this.mass = mass;
        this.angularVelocity = spin;
    }

    public Vec3 rotate(Vec3 local) {
        Vector3f v =
                orientation.transform(
                        new Vector3f((float) local.x, (float) local.y, (float) local.z));
        return new Vec3(v.x, v.y, v.z);
    }

    public AABB bounds() {
        Vec3 x = rotate(new Vec3(half.x, 0, 0)),
                y = rotate(new Vec3(0, half.y, 0)),
                z = rotate(new Vec3(0, 0, half.z));
        Vec3 h =
                new Vec3(
                        Math.abs(x.x) + Math.abs(y.x) + Math.abs(z.x),
                        Math.abs(x.y) + Math.abs(y.y) + Math.abs(z.y),
                        Math.abs(x.z) + Math.abs(y.z) + Math.abs(z.z));
        return new AABB(position.subtract(h), position.add(h));
    }

    public Vec3 inverseInertia(Vec3 torque) {
        Vector3f local =
                new Quaternionf(orientation)
                        .conjugate()
                        .transform(
                                new Vector3f((float) torque.x, (float) torque.y, (float) torque.z));
        double ix = Math.max(.002, mass / 3 * (half.y * half.y + half.z * half.z));
        double iy = Math.max(.002, mass / 3 * (half.x * half.x + half.z * half.z));
        double iz = Math.max(.002, mass / 3 * (half.x * half.x + half.y * half.y));
        local.set((float) (local.x / ix), (float) (local.y / iy), (float) (local.z / iz));
        orientation.transform(local);
        return new Vec3(local.x, local.y, local.z);
    }

    public void impulse(Vec3 point, Vec3 impulse) {
        velocity = velocity.add(impulse.scale(1 / mass));
        angularVelocity =
                angularVelocity.add(inverseInertia(point.subtract(position).cross(impulse)));
        if (angularVelocity.lengthSqr() > .81)
            angularVelocity = angularVelocity.normalize().scale(.9);
    }

    public static Vec3 reflect(Vec3 velocity, Vec3 normal) {
        Vec3 normalPart = normal.scale(velocity.dot(normal));
        return velocity.subtract(normalPart).scale(.78).subtract(normalPart.scale(.25));
    }
}
