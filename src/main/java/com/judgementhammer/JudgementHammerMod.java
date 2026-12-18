package com.judgementhammer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public class JudgementHammerMod implements ModInitializer {
    public static final String MOD_ID = "judgement_hammer";

    // Name gradient: dark -> white. (Pure black is invisible on the dark tooltip,
    // so it starts at a very dark grey. Change these two numbers to taste.)
    private static final int NAME_FROM = 0x2A2A2A;
    private static final int NAME_TO   = 0xFFFFFF;

    public static final ResourceKey<Item> ITEM_KEY =
            ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "judgement_hammer"));

    public static Item JUDGEMENT_HAMMER;
    public static SoundEvent HAMMER_HIT;

    /** Builds text where every letter is a slightly different colour between two RGB values. */
    private static Component gradient(String text, int from, int to) {
        MutableComponent out = Component.empty();
        int n = text.length();
        for (int i = 0; i < n; i++) {
            float t = n == 1 ? 0f : (float) i / (n - 1);
            int r = (int) (((from >> 16) & 0xFF) * (1 - t) + ((to >> 16) & 0xFF) * t);
            int g = (int) (((from >> 8) & 0xFF) * (1 - t) + ((to >> 8) & 0xFF) * t);
            int b = (int) ((from & 0xFF) * (1 - t) + (to & 0xFF) * t);
            int rgb = (r << 16) | (g << 8) | b;
            out.append(Component.literal(String.valueOf(text.charAt(i)))
                    .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))));
        }
        return out;
    }

    @Override
    public void onInitialize() {
        // Custom hit sound
        Identifier soundId = Identifier.fromNamespaceAndPath(MOD_ID, "hammer_hit");
        HAMMER_HIT = Registry.register(BuiltInRegistries.SOUND_EVENT, soundId,
                SoundEvent.createVariableRangeEvent(soundId));

        // Same stats the vanilla mace is built with (set directly, because the vanilla
        // item's components aren't available yet while mods are initializing).
        Item.Properties props = new Item.Properties()
                .setId(ITEM_KEY)
                .rarity(Rarity.EPIC)
                .durability(500)
                .component(DataComponents.TOOL, MaceItem.createToolProperties())
                .attributes(MaceItem.createAttributes())
                .repairable(Items.BREEZE_ROD)
                .enchantable(15)
                .component(DataComponents.LORE, new ItemLore(List.of(
                        Component.literal("A mace with a verdict").withStyle(ChatFormatting.GRAY)
                )));

        JUDGEMENT_HAMMER = Registry.register(BuiltInRegistries.ITEM, ITEM_KEY, new JudgementHammerItem(props));

        // Gradient name. Set through Fabric's default-component event, because the item's
        // constructor overwrites an ITEM_NAME given in the properties.
        DefaultItemComponentEvents.MODIFY.register(context ->
                context.modify(JUDGEMENT_HAMMER, builder ->
                        builder.set(DataComponents.ITEM_NAME, gradient("Judgement Hammer", NAME_FROM, NAME_TO))));

        Judgement.register();
    }
}
