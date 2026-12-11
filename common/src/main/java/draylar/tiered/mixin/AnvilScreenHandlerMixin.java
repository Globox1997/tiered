package draylar.tiered.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import draylar.tiered.access.AnvilScreenHandlerAccess;
import draylar.tiered.util.TierNameHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

@Mixin(AnvilMenu.class)
public class AnvilScreenHandlerMixin implements AnvilScreenHandlerAccess {

    @Unique
    private BlockPos pos;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void initMixin(int syncId, Inventory inventory, ContainerLevelAccess context, CallbackInfo info) {
        context.execute((world, pos) -> {
            AnvilScreenHandlerMixin.this.setPos(pos);
        });

    }

    @WrapOperation(method = { "createResult", "createResultInternal" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHoverName()Lnet/minecraft/network/chat/Component;"))
    private Component createResultMixin(ItemStack stack, Operation<Component> original) {
        return TierNameHelper.withoutTierName(() -> original.call(stack));
    }

    @Override
    public BlockPos getPos() {
        return pos;
    }

    @Override
    public void setPos(BlockPos pos) {
        this.pos = pos;
    }

}
