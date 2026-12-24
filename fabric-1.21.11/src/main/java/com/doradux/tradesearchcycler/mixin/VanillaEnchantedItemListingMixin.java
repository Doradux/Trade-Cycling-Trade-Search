package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.TradeListingMetadata;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import java.util.List;

@Mixin(targets = "net.minecraft.world.entity.npc.villager.VillagerTrades$EnchantedItemForEmeralds")
public abstract class VanillaEnchantedItemListingMixin implements TradeListingMetadata {
    @Shadow @Final private ItemStack itemStack;
    @Shadow @Final private int baseEmeraldCost;
    @Shadow @Final private int maxUses;
    @Shadow @Final private int villagerXp;
    @Shadow @Final private float priceMultiplier;

    @Override
    public List<MerchantOffer> tradeSearch$previewOffers(Villager villager) {
        return List.of(new MerchantOffer(
                new ItemCost(Items.EMERALD, Math.max(1, baseEmeraldCost)),
                itemStack.copy(), maxUses, villagerXp, priceMultiplier));
    }
}
