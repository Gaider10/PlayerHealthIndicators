package me.andrew.healthindicators.mixin;

import me.andrew.healthindicators.HealthRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements HealthRenderState {
    @Unique
    private float healthindicators$health = Float.NaN;

    @Override
    public float healthindicators$getHealth() {
        return this.healthindicators$health;
    }

    @Override
    public void healthindicators$setHealth(float health) {
        this.healthindicators$health = health;
    }
}
