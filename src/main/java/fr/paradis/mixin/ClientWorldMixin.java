package fr.paradis.mixin;

import fr.paradis.Config;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void paradis$sky(Vec3d pos, float delta, CallbackInfoReturnable<Vec3d> cir) {
        int color = Config.SKY_COLORS[Config.get().sky];
        if (color < 0) return;
        Vec3d base = cir.getReturnValue();
        // La luminosité d'origine est conservée : la nuit reste la nuit
        double light = Math.min(1.0, Math.max(base.x, Math.max(base.y, base.z)) * 1.15);
        cir.setReturnValue(new Vec3d((color >> 16 & 255) / 255.0, (color >> 8 & 255) / 255.0, (color & 255) / 255.0).multiply(light));
    }
}
