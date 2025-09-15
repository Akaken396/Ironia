package com.akaken.ironia;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Ironia.MODID)
public class Ironia {
    public static final String MODID = "ironia";

    public Ironia() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        // 登録処理
        ModItems.register(bus);
        ModTabs.register(bus);
        ManaConverterHandler.register(); // この行を追加
    }
}