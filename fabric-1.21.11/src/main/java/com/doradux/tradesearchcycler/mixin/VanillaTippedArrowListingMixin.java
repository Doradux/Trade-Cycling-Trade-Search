package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.TradeListingMetadata;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(targets = "net.minecraft.world.entity.npc.villager.VillagerTrades$TippedArrowForItemsAndEmeralds")
public abstract class VanillaTippedArrowListingMixin implements TradeListingMetadata {
    @Shadow @Final private ItemStack toItem;
    @Shadow @Final private int toCount;
    @Shadow @Final private int emeraldCost;
    @Shadow @Final private int maxUses;
    @Shadow @Final private int villagerXp;
    @Shadow @Final private Item fromItem;
    @Shadow @Final private int fromCount;
    @Shadow @Final private float priceMultiplier;

    @Override
    public List<MerchantOffer> tradeSearch$previewOffers(Villager villager) {
        List<MerchantOffer> out = new ArrayList<>();
        var features = villager.level().enabledFeatures();
        var brewing = villager.level().potionBrewing();
        BuiltInRegistries.POTION.listElements().forEach(holder -> {
            if (!holder.value().getEffects().isEmpty() && holder.value().isEnabled(features) && brewing.isBrewablePotion(holder)) {
                ItemStack stack = new ItemStack(toItem.getItem(), toCount);
                stack.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
                out.add(new MerchantOffer(
                        new ItemCost(Items.EMERALD, Math.max(1, emeraldCost)),
                        Optional.of(new ItemCost(fromItem, Math.max(1, fromCount))),
                        stack, maxUses, villagerXp, priceMultiplier));
            }
        });
        return out;
    }
}
