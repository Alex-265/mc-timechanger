package at.alex.timechanger.mixin;

import at.alex.timechanger.CommonClass;
import at.alex.timechanger.config.data.WeatherState;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Level.class)
public class LevelMixin {
    @Shadow
    protected float oRainLevel;
    @Shadow
    protected float rainLevel;
    @Shadow
    protected float oThunderLevel;
    @Shadow
    protected float thunderLevel;

    @Shadow
    public boolean canHaveWeather() {
        return false;
    }

    @Unique
    private float getOriginalRainLevel(float a) {
        return Mth.lerp(a, this.oRainLevel, this.rainLevel);
    }

    @Unique
    private float getOriginalThunderLevel(float a) {
        return Mth.lerp(a, this.oThunderLevel, this.thunderLevel) * this.getOriginalRainLevel(a);
    }

    @ModifyReturnValue(method = "getRainLevel", at = @At("RETURN"))
    private float getRainLevel(float original) {
        if (CommonClass.CONFIG.weatherEnabled) {
            return CommonClass.CONFIG.weather == WeatherState.CLEAR ? 0 : 1F;
        }
        return original;
    }

    @ModifyReturnValue(method = "getThunderLevel", at = @At("RETURN"))
    private float getThunderLevel(float original) {
        if (CommonClass.CONFIG.weatherEnabled) {
            return CommonClass.CONFIG.weather == WeatherState.THUNDER ? 1F : 0;
        }
        return original;
    }

    @ModifyReturnValue(method = "isRaining", at = @At("RETURN"))
    private boolean isRaining(boolean original) {
        if (CommonClass.CONFIG.weatherEnabled && this.canHaveWeather()) {
            return (double) this.getOriginalRainLevel(1.0f) > 0.2;
        }
        return original;
    }

    @ModifyReturnValue(method = "isThundering", at = @At("RETURN"))
    private boolean isThundering(boolean original) {
        if (CommonClass.CONFIG.weatherEnabled && this.canHaveWeather()) {
            return (double) this.getOriginalThunderLevel(1.0f) > 0.9;
        }
        return original;
    }

}
