package draylar.tiered.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import draylar.tiered.api.ModifierUtils;
import draylar.tiered.config.ConfigInit;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;

@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {

    @Unique
    private int tieredOfferCount;

    @Inject(method = "addOffersFromTradeSet", at = @At("HEAD"))
    private void addOffersFromTradeSetHeadMixin(ServerLevel level, MerchantOffers offers, ResourceKey<TradeSet> resourceKey, CallbackInfo info) {
        this.tieredOfferCount = offers.size();
    }

    @Inject(method = "addOffersFromTradeSet", at = @At("RETURN"))
    private void addOffersFromTradeSetMixin(ServerLevel level, MerchantOffers offers, ResourceKey<TradeSet> resourceKey, CallbackInfo info) {
        if (!ConfigInit.CONFIG.merchantModifier) {
            return;
        }
        int merchantLevel = (Object) this instanceof VillagerDataHolder villagerDataHolder ? villagerDataHolder.getVillagerData().level() : 1;
        for (int i = this.tieredOfferCount; i < offers.size(); i++) {
            ModifierUtils.setItemStackAttribute(null, offers.get(i).getResult(), false, merchantLevel);
        }
    }

}
