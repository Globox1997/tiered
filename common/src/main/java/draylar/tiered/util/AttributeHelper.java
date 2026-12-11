package draylar.tiered.util;

import draylar.tiered.api.CustomEntityAttributes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AttributeHelper {

    public static boolean shouldMeeleCrit(Player playerEntity) {
        AttributeInstance instance = playerEntity.getAttribute(CustomEntityAttributes.CRIT_CHANCE);
        if (instance != null) {
            float critChance = 0.0f;
            for (AttributeModifier modifier : instance.getModifiers()) {
                float amount = (float) modifier.amount();
                critChance += amount;
            }
            return playerEntity.getRandom().nextDouble() < critChance;
        }
        return false;
    }

    public static float getExtraDigSpeed(Player playerEntity, float oldDigSpeed) {
        AttributeInstance instance = playerEntity.getAttribute(CustomEntityAttributes.DIG_SPEED);
        if (instance != null) {
            float extraDigSpeed = oldDigSpeed;
            for (AttributeModifier modifier : instance.getModifiers()) {
                float amount = (float) modifier.amount();

                if (modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                    extraDigSpeed += amount;
                } else {
                    extraDigSpeed *= (amount + 1);
                }
            }
            return extraDigSpeed;
        }

        return oldDigSpeed;
    }

    public static float getExtraRangeDamage(Player playerEntity, float oldDamage) {
        return getExtraRangeDamage(playerEntity, ItemStack.EMPTY, oldDamage);
    }

    public static float getExtraRangeDamage(Player playerEntity, ItemStack weaponStack, float oldDamage) {
        Collection<AttributeModifier> modifiers = getModifiers(playerEntity, weaponStack, CustomEntityAttributes.RANGE_ATTACK_DAMAGE);
        if (modifiers.isEmpty()) {
            return oldDamage;
        }
        float rangeDamage = oldDamage;
        for (AttributeModifier modifier : modifiers) {
            float amount = (float) modifier.amount();

            if (modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                rangeDamage += amount;
            } else {
                rangeDamage *= (amount + 1.0f);
            }
        }
        return Math.min(rangeDamage, Integer.MAX_VALUE);
    }

    public static float getExtraCritDamage(Player playerEntity, float oldDamage) {
        return getExtraCritDamage(playerEntity, ItemStack.EMPTY, oldDamage);
    }

    public static float getExtraCritDamage(Player playerEntity, ItemStack weaponStack, float oldDamage) {
        Collection<AttributeModifier> modifiers = getModifiers(playerEntity, weaponStack, CustomEntityAttributes.CRIT_CHANCE);
        if (modifiers.isEmpty()) {
            return oldDamage;
        }
        float customChance = 0.0f;
        for (AttributeModifier modifier : modifiers) {
            customChance += (float) modifier.amount();
        }
        if (playerEntity.level().getRandom().nextFloat() > (1.0f - Math.abs(customChance))) {
            float extraCrit = oldDamage;
            if (customChance < 0.0f) {
                extraCrit = extraCrit / 2.0f;
            }
            return oldDamage + Math.min(customChance > 0.0f ? extraCrit : -extraCrit, Integer.MAX_VALUE);
        }
        return oldDamage;
    }

    private static Collection<AttributeModifier> getModifiers(Player playerEntity, ItemStack weaponStack, Holder<Attribute> attribute) {
        if (weaponStack.isEmpty() || ItemStack.matches(weaponStack, playerEntity.getMainHandItem()) || ItemStack.matches(weaponStack, playerEntity.getOffhandItem())) {
            AttributeInstance instance = playerEntity.getAttribute(attribute);
            return instance != null ? instance.getModifiers() : List.of();
        }
        List<AttributeModifier> modifiers = new ArrayList<>();
        weaponStack.forEachModifier(EquipmentSlot.MAINHAND, (holder, modifier) -> {
            if (holder.is(attribute)) {
                modifiers.add(modifier);
            }
        });
        return modifiers;
    }

}
