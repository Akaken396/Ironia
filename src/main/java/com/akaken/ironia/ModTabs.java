package com.akaken.ironia;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Ironia.MODID);

    // クリエタブそのものを登録
    public static final RegistryObject<CreativeModeTab> IRONIA_TAB =
            CREATIVE_TABS.register("ironia_tab",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("creativetab.ironia_tab"))
                            .icon(() -> new ItemStack(ModItems.BRACELET.get()))
                            .displayItems((parameters, output) -> {
                                // この中でタブに表示するアイテムを追加する
                                output.accept(ModItems.BRACELET.get());
                            })
                            .build()
            );

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}
