package com.doradux.tradesearchcycler;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class ForgeTradeListings {
    private static final String PREFIX = "net.minecraft.world.entity.npc.villager.VillagerTrades$";
    private static Object field(Object listing,String name) throws ReflectiveOperationException {
        var f = listing.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(listing);
    }
    @SuppressWarnings("unchecked")
    static TradeListingMetadata metadata(VillagerTrades.ItemListing listing) {
        try {
            if (listing.getClass().getName().equals(PREFIX+"EnchantBookForEmeralds")) {
                var tag = (TagKey<Enchantment>)field(listing,"tradeableEnchantments");
                int min = (Integer)field(listing,"minLevel");
                int max = (Integer)field(listing,"maxLevel");
                int xp = (Integer)field(listing,"villagerXp");
                return new TradeListingMetadata() {
                    public TagKey<Enchantment> tradeSearch$bookTag(){return tag;}
                    public int tradeSearch$bookMin(){return min;}
                    public int tradeSearch$bookMax(){return max;}
                    public int tradeSearch$bookXp(){return xp;}
                };
            }
            if (listing.getClass().getName().equals(PREFIX+"TreasureMapForEmeralds")) {
                int emerald = (Integer)field(listing,"emeraldCost");
                String name = (String)field(listing,"displayName");
                int uses = (Integer)field(listing,"maxUses");
                int xp = (Integer)field(listing,"villagerXp");
                var map = new ItemStack(Items.FILLED_MAP);
                map.set(DataComponents.CUSTOM_NAME,Component.translatable(name));
                var offer = new MerchantOffer(new ItemCost(Items.EMERALD,emerald),Optional.of(new ItemCost(Items.COMPASS)),map,uses,xp,0.2f);
                return new TradeListingMetadata() {
                    public MerchantOffer tradeSearch$previewMap(){return offer;}
                };
            }
            if (listing.getClass().getName().equals(PREFIX+"EnchantedItemForEmeralds")) {
                var item = ((ItemStack)field(listing,"itemStack")).copy();
                int emerald = Math.max(1,(Integer)field(listing,"baseEmeraldCost"));
                int uses = (Integer)field(listing,"maxUses");
                int xp = (Integer)field(listing,"villagerXp");
                float mult = (Float)field(listing,"priceMultiplier");
                var offer = new MerchantOffer(new ItemCost(Items.EMERALD,emerald),item,uses,xp,mult);
                return new TradeListingMetadata() {
                    public List<MerchantOffer> tradeSearch$previewOffers(Villager villager){return List.of(offer);}
                };
            }
            if (listing.getClass().getName().equals(PREFIX+"TippedArrowForItemsAndEmeralds")) {
                var toItem = (ItemStack)field(listing,"toItem");
                int toCount = (Integer)field(listing,"toCount");
                int emerald = Math.max(1,(Integer)field(listing,"emeraldCost"));
                int uses = (Integer)field(listing,"maxUses");
                int xp = (Integer)field(listing,"villagerXp");
                var fromItem = (Item)field(listing,"fromItem");
                int fromCount = Math.max(1,(Integer)field(listing,"fromCount"));
                float mult = (Float)field(listing,"priceMultiplier");
                return new TradeListingMetadata() {
                    public List<MerchantOffer> tradeSearch$previewOffers(Villager villager) {
                        List<MerchantOffer> out = new ArrayList<>();
                        var features = villager.level().enabledFeatures();
                        var brewing = villager.level().potionBrewing();
                        BuiltInRegistries.POTION.listElements().forEach(holder -> {
                            if (!holder.value().getEffects().isEmpty() && holder.value().isEnabled(features) && brewing.isBrewablePotion(holder)) {
                                ItemStack stack = new ItemStack(toItem.getItem(), toCount);
                                stack.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
                                out.add(new MerchantOffer(new ItemCost(Items.EMERALD,emerald),Optional.of(new ItemCost(fromItem,fromCount)),stack,uses,xp,mult));
                            }
                        });
                        return out;
                    }
                };
            }
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            // Dynamic or inaccessible factories are handled by the shared catalogue fallback.
        }
        return null;
    }
}
