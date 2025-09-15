package com.akaken.ironia;

import com.mojang.logging.LogUtils;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import com.akaken.ironia.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;
import vazkii.botania.api.mana.ManaItemHandler;

@Mod.EventBusSubscriber(modid = Ironia.MODID)
public class ManaConverterHandler {

    private static final Logger LOGGER = LogUtils.getLogger();

    // Botania mana → Iron mana の変換レート
    private static final int BOTANIA_PER_IRON = 50;
    private static final int MAX_IRON_PER_TICK = 5;

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new ManaConverterHandler());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide) return;

        if (!hasBracelet(player)) return;

        // Botania mana を drain
        int manaToDrain = BOTANIA_PER_IRON * MAX_IRON_PER_TICK;

        // シミュレーションモードでマナを消費できるか確認する
        boolean canDrain = ManaItemHandler.instance().requestManaExact(
                player.getMainHandItem(),
                player,
                manaToDrain,
                true // シミュレーション
        );

        int drained = 0;
        if (canDrain) {
            // マナを消費できる場合、実際に消費し、消費量をdrainedに代入
            // requestManaExactはbooleanを返すため、消費成功が確定したらmanaToDrainをdrainedに代入
            ManaItemHandler.instance().requestManaExact(
                    player.getMainHandItem(),
                    player,
                    manaToDrain,
                    false // 実際の消費
            );
            drained = manaToDrain;
        }

        if (drained <= 0) return;

        // Iron mana に変換
        int ironToAdd = drained / BOTANIA_PER_IRON;
        if (ironToAdd > MAX_IRON_PER_TICK) ironToAdd = MAX_IRON_PER_TICK;

        // プレイヤーのMagicDataインスタンスを取得し、マナを追加する
        MagicData playerMagicData = MagicData.getPlayerMagicData(player);
        playerMagicData.addMana(ironToAdd);
    }

    private boolean hasBracelet(Player player) {
        // インベントリ全体チェック
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.BRACELET.get())) return true;
        }
        // オフハンド
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(ModItems.BRACELET.get())) return true;
        }
        // Curios スロット
        return CuriosApi.getCuriosHelper().findEquippedCurio(ModItems.BRACELET.get(), player).isPresent();
    }
}