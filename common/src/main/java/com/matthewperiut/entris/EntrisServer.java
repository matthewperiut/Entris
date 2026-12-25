package com.matthewperiut.entris;

import com.matthewperiut.entris.Payloads.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EntrisServer {
    private static final int MARGIN_OF_ERROR_SECONDS = 10;

    private static final class Session {
        AbstractContainerMenu menu;
        long started = System.currentTimeMillis();
        int levels;
        int score = -1;
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        player.connection.send(new ClientboundCustomPayloadPacket(payload));
    }

    /** True while an Entris game owns the item in this player's open table. */
    public static boolean inGame(net.minecraft.world.entity.player.Player player) {
        Session session = SESSIONS.get(player.getUUID());
        return session != null && session.menu == player.containerMenu;
    }

    public static int countBookShelves(net.minecraft.world.entity.player.Player player) {
        int count = 0;
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -8, -8), center.offset(8, 8, 8))) {
            if (player.level().getBlockState(pos).is(Blocks.BOOKSHELF))
                count++;
        }
        return count;
    }

    public static int maxLevels(int bookShelves) {
        return Math.min(30, (int) (4 + 1.74 * bookShelves));
    }

    private static int cost(int levels) {
        return (levels + 9) / 10;
    }

    public static void start(ServerPlayer player, int levels) {
        SESSIONS.remove(player.getUUID());
        if (!(player.containerMenu instanceof EnchantmentMenu menu) || levels < 1 || levels > 30) {
            send(player, new Payloads.Allow(false));
            return;
        }

        if (!player.hasInfiniteMaterials()) {
            ItemStack stack = menu.getSlot(0).getItem();
            if (levels > maxLevels(countBookShelves(player)) || stack.isEnchanted() || !stack.isEnchantable()
                    || stack.is(Items.BOOK) || menu.getGoldCount() < cost(levels) || player.experienceLevel < levels) {
                send(player, new Payloads.Allow(false));
                return;
            }
            // Lapis is paid up front; XP levels are only taken once the enchantment is applied.
            menu.getSlot(1).remove(cost(levels));
        }

        Session session = new Session();
        session.menu = menu;
        session.levels = levels;
        SESSIONS.put(player.getUUID(), session);
        ((SlotLock) menu.getSlot(0)).entris$setLocked(true);
        send(player, new Payloads.Allow(true));
    }

    public static void finish(ServerPlayer player, int score) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.menu != player.containerMenu || session.score >= 0) {
            send(player, new Payloads.Allow(false));
            return;
        }
        long allowed = (long) session.levels * EntrisConfig.load().secondsPerLevel() + MARGIN_OF_ERROR_SECONDS;
        if (score < 0 || (System.currentTimeMillis() - session.started) / 1000 > allowed) {
            SESSIONS.remove(player.getUUID());
            player.sendSystemMessage(Component.literal("INVALID ENTRIS TIMESTAMP"));
            send(player, new Payloads.Allow(false));
            return;
        }
        session.score = score;
        send(player, new Payloads.Score(score));
    }

    public static void enchant(ServerPlayer player, List<String> requested) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null || session.menu != player.containerMenu || session.score < 0) {
            send(player, new Payloads.Allow(false));
            return;
        }

        Config config = EntrisConfig.load();
        ItemStack stack = session.menu.getSlot(0).getItem();
        Map<Holder<Enchantment>, Integer> chosen = new LinkedHashMap<>();
        List<Holder<Enchantment>> available = Enchantments.available(player.level().registryAccess(), stack, config.disabledEnchantments());
        long points = 0;
        for (String entry : requested) {
            String[] parts = entry.split(" ");
            Holder<Enchantment> holder = available.stream()
                    .filter(h -> h.getRegisteredName().equals(parts[0])).findFirst().orElse(null);
            int level = parts.length == 2 && parts[1].matches("\\d{1,3}") ? Integer.parseInt(parts[1]) : 0;
            if (holder == null || level < 1 || level > holder.value().getMaxLevel() || chosen.containsKey(holder)
                    || !Enchantments.compatible(holder, chosen.keySet())) {
                send(player, new Payloads.Allow(false));
                return;
            }
            chosen.put(holder, level);
            points += (long) level * config.pointsPerEnchant();
        }
        if (points > session.score || stack.isEnchanted()) {
            send(player, new Payloads.Allow(false));
            return;
        }

        if (!chosen.isEmpty()) {
            chosen.forEach(stack::enchant);
            if (!player.hasInfiniteMaterials())
                player.giveExperienceLevels(-cost(session.levels));
            session.menu.getSlot(0).setChanged();
        }
        ((SlotLock) session.menu.getSlot(0)).entris$setLocked(false);
    }
}
