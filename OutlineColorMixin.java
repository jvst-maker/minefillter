package pl.example.chatfilter.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.example.chatfilter.Glow;

@Mixin(Entity.class)
public class OutlineColorMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void chatfilter$color(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        Integer color = Glow.color(self);
        if (color != null) cir.setReturnValue(color);
    }
}
