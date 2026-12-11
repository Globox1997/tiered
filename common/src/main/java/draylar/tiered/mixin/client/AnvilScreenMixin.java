package draylar.tiered.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import draylar.tiered.util.TierNameHelper;
import net.libz.api.Tab;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin implements Tab {

    @Override
    public Class<?> getParentScreenClass() {
        return this.getClass();
    }

    @WrapOperation(method = { "slotChanged", "onNameChanged" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHoverName()Lnet/minecraft/network/chat/Component;"))
    private Component getHoverNameMixin(ItemStack stack, Operation<Component> original) {
        return TierNameHelper.withoutTierName(() -> original.call(stack));
    }

}
