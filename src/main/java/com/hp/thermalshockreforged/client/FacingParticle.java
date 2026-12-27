package com.hp.thermalshockreforged.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;

public abstract class FacingParticle extends TextureSheetParticle {
    protected FacingParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    public interface Facing {
        Facing LOOKAT_Y = (camera, partial) -> {
            var rotation = camera.rotation();
            var yaw = new Quaternion(0, rotation.j(), 0, rotation.r());
            yaw.normalize();
            return yaw;
        };
        Quaternion rotation(Camera camera, float partial);
    }

    protected Facing getFacingCameraMode() { return null; }

    @Override public void render(VertexConsumer vertices, Camera camera, float partial) {
        Facing facing = getFacingCameraMode();
        if (facing == null) {
            super.render(vertices, camera, partial);
            return;
        }
        Quaternion rotation = facing.rotation(camera, partial);
        if (roll != 0) rotation.mul(Vector3f.ZP.rotation(Mth.lerp(partial, oRoll, roll)));
        var eye = camera.getPosition();
        double px = Mth.lerp(partial, xo, x) - eye.x;
        double py = Mth.lerp(partial, yo, y) - eye.y;
        double pz = Mth.lerp(partial, zo, z) - eye.z;
        float size = getQuadSize(partial);
        int light = getLightColor(partial);
        for (int i = 0; i < 4; i++) {
            boolean left = i < 2;
            boolean top = i == 1 || i == 2;
            var corner = new Vector3f(left ? -size : size, top ? size : -size, 0);
            corner.transform(rotation);
            vertices.vertex(px + corner.x(), py + corner.y(), pz + corner.z())
                    .uv(left ? getU1() : getU0(), top ? getV0() : getV1())
                    .color(rCol, gCol, bCol, alpha).uv2(light).endVertex();
        }
    }
}
