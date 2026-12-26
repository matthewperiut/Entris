package com.matthewperiut.entris.mixin;

import com.matthewperiut.entris.Enchantments;
import com.matthewperiut.entris.Entris;
import com.matthewperiut.entris.EntrisClient;
import com.matthewperiut.entris.EntrisServer;
import com.matthewperiut.entris.Payloads;
import com.matthewperiut.entris.SlotLock;
import com.matthewperiut.entris.client.EntrisScreen;
import com.matthewperiut.entris.client.LevelInput;
import com.matthewperiut.entris.client.ShowInventoryButton;
import com.matthewperiut.entris.game.TetrisGame;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> implements EntrisScreen {
    @Unique
    private static final int ENTRIS$PAGE_SIZE = 11;
    @Unique
    private static final Identifier ENTRIS$BACKGROUND = Entris.id("textures/gui/container/entris.png");
    @Unique
    private static final Identifier ENTRIS$INVENTORY = Entris.id("textures/gui/container/inventory.png");

    @Unique
    private final List<AbstractWidget> entris$vanillaWidgets = new ArrayList<>();
    @Unique
    private final List<AbstractWidget> entris$listWidgets = new ArrayList<>();
    @Unique
    private final List<Holder<Enchantment>> entris$available = new ArrayList<>();
    @Unique
    private final Map<Holder<Enchantment>, Integer> entris$chosen = new LinkedHashMap<>();
    @Unique
    private final LevelInput entris$level = new LevelInput();
    @Unique
    private TetrisGame entris$game = new TetrisGame();
    @Unique
    private Button entris$start;
    @Unique
    private ShowInventoryButton entris$showInventory;
    @Unique
    private Button entris$back;
    @Unique
    private boolean entris$picking;
    @Unique
    private boolean entris$left;
    @Unique
    private int entris$page;
    @Unique
    private int entris$maxLevels;
    @Unique
    private int entris$blink;

    public EnchantmentScreenMixin(EnchantmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void entris$init(CallbackInfo ci) {
        entris$vanillaWidgets.clear();
        for (Object child : children())
            if (child instanceof AbstractWidget widget)
                entris$vanillaWidgets.add(widget);
        entris$listWidgets.clear();

        entris$maxLevels = EntrisServer.maxLevels(EntrisServer.countBookShelves(minecraft.player));

        entris$showInventory = addRenderableWidget(new ShowInventoryButton(leftPos + 54, topPos + 46, button -> {
            entris$showInventory.open = !entris$showInventory.open;
            setFocused(null);
            entris$layout();
        }));
        entris$start = addRenderableWidget(Button.builder(Component.literal("START"), button -> {
            setFocused(null);
            entris$clearList();
            EntrisClient.send(new Payloads.Start(entris$level.number()));
        }).bounds(leftPos + 15, topPos + 106, 50, 12).build());
        entris$start.active = false;

        Component goBack = Component.literal("Take Me Back!");
        entris$back = addRenderableWidget(new PlainTextButton(leftPos + 1, topPos - 10, font.width(goBack), 10, goBack, button -> {
            entris$left = true;
            entris$clearList();
            entris$layout();
        }, font));

        entris$layout();
        entris$rebuildList();
    }

    /** Shows either the Entris widgets and slots, or the vanilla ones. */
    @Unique
    private void entris$layout() {
        boolean entris = !entris$left;
        Entris.clientEntrisActive = entris;
        for (AbstractWidget widget : entris$vanillaWidgets)
            widget.visible = !entris;
        entris$back.visible = entris && EntrisClient.config.allowNormalEnchanting();
        entris$showInventory.visible = entris;
        entris$start.visible = entris && !entris$showInventory.open;
        for (int i = 2; i < menu.slots.size(); i++)
            ((SlotLock) menu.slots.get(i)).entris$setActive(!entris || entris$showInventory.open);
    }

    @Inject(method = "containerTick", at = @At("TAIL"))
    private void entris$tick(CallbackInfo ci) {
        if (entris$left)
            return;
        for (AbstractWidget widget : entris$vanillaWidgets)
            widget.visible = false;
        entris$blink = (entris$blink + 1) % 10;
        entris$game.tick();
        entris$start.active = !entris$game.running() && entris$problem() == null && entris$level.number() > 0;
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/EnchantmentMenu;getGoldCount()I"), cancellable = true)
    private void entris$noVanillaHints(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!entris$left)
            ci.cancel();
    }

    /** Why a game cannot be started, or null. Mirrors the server's checks. */
    @Unique
    private String entris$problem() {
        if (minecraft.player.hasInfiniteMaterials())
            return null;
        int levels = entris$level.number();
        ItemStack stack = menu.getSlot(0).getItem();
        int lapis = (levels + 9) / 10;
        if (minecraft.player.experienceLevel < levels) return "NOT ENOUGH XP";
        if (levels > entris$maxLevels) return "^XP MORE BOOKS";
        if (stack.isEmpty()) return "NEED ITEM";
        if (stack.isEnchanted()) return "HAS ENCHANT";
        if (!stack.isEnchantable()) return "CANT ENCHANT";
        if (stack.is(Items.BOOK)) return "NO BOOKS";
        if (menu.getGoldCount() < lapis) return "NEEDS " + lapis + " LAPIS";
        return null;
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void entris$background(GuiGraphics graphics, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (entris$left)
            return;
        ci.cancel();
        graphics.blit(RenderPipelines.GUI_TEXTURED, ENTRIS$BACKGROUND, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
        entris$game.render(graphics, leftPos + 92, topPos + 155);
        entris$game.renderHold(graphics, leftPos + 45, topPos + 33);
        if (entris$showInventory.open)
            graphics.blit(RenderPipelines.GUI_TEXTURED, ENTRIS$INVENTORY, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
        else
            entris$game.renderNext(graphics, leftPos + 45, topPos + 134);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        if (entris$left) {
            super.renderLabels(graphics, mouseX, mouseY);
            return;
        }
        int dark = 0xFF404040;
        graphics.drawString(font, "Entris", titleLabelX + 18, titleLabelY, dark, false);
        graphics.drawString(font, "HOLD:", titleLabelX + 5, titleLabelY + 17, dark, false);
        if (entris$showInventory.open)
            return;

        graphics.drawString(font, "How much XP?", titleLabelX, titleLabelY + 70, dark, false);
        String typed = entris$level.text().isEmpty() && entris$blink > 4 ? "_" : entris$level.text();
        graphics.drawString(font, typed, titleLabelX, titleLabelY + 80, 0xFF55FFFF, false);
        int seconds = EntrisClient.config.secondsPerLevel() * entris$level.number();
        graphics.drawString(font, "    LVL = " + entris$time(seconds), titleLabelX, titleLabelY + 80, dark, false);

        String problem = entris$problem();
        if (problem != null && !entris$game.running())
            graphics.drawString(font, problem, titleLabelX, titleLabelY + 91, 0xFFFF5555, false);

        if (entris$game.running())
            graphics.drawString(font, "NEXT:", titleLabelX, titleLabelY + 118, dark, false);
        graphics.drawString(font, "TIME: " + entris$time(entris$game.secondsLeft()), titleLabelX, titleLabelY + 130, dark, false);
        graphics.drawString(font, "SCORE: " + entris$game.score, titleLabelX, titleLabelY + 139, dark, false);
    }

    @Unique
    private static String entris$time(int seconds) {
        return seconds / 60 + ":" + String.format("%02d", seconds % 60);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (entris$left || event.isEscape())
            return super.keyPressed(event);
        if (entris$picking && (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {
            entris$submit();
            return true;
        }
        // Game keys come first so a binding shared with the inventory key does not close the screen.
        if (entris$game.keyPressed(event))
            return true;
        if (minecraft.options.keyInventory.matches(event)) {
            onClose();
            return true;
        }
        entris$level.input(event.key());
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        entris$game.keyReleased(event);
        return super.keyReleased(event);
    }

    @Override
    public void removed() {
        Entris.clientEntrisActive = false;
        super.removed();
    }

    @Override
    public void entris$allow(boolean allow) {
        if (!allow) {
            onClose();
            return;
        }
        entris$game = new TetrisGame();
        entris$game.start(entris$level.number() * EntrisClient.config.secondsPerLevel());
    }

    @Override
    public void entris$score(int score) {
        entris$game.score = score;
        entris$clearList();
        entris$available.addAll(Enchantments.available(minecraft.level.registryAccess(),
                menu.getSlot(0).getItem(), EntrisClient.config.disabledEnchantments()));
        entris$picking = true;
        entris$rebuildList();
    }

    @Unique
    private void entris$clearList() {
        entris$picking = false;
        entris$page = 0;
        entris$available.clear();
        entris$chosen.clear();
        entris$rebuildList();
    }

    @Unique
    private void entris$rebuildList() {
        entris$listWidgets.forEach(widget -> removeWidget(widget)); // not this::removeWidget: mixin cannot remap it, crashes NeoForge
        entris$listWidgets.clear();
        if (!entris$picking)
            return;

        int pages = Math.max(1, (entris$available.size() + ENTRIS$PAGE_SIZE - 1) / ENTRIS$PAGE_SIZE);
        entris$page = Math.floorMod(entris$page, pages);
        int first = entris$page * ENTRIS$PAGE_SIZE;
        for (int i = first; i < Math.min(first + ENTRIS$PAGE_SIZE, entris$available.size()); i++) {
            Holder<Enchantment> holder = entris$available.get(i);
            int level = entris$chosen.getOrDefault(holder, 0);
            Component label = level == 0 ? holder.value().description() : Enchantment.getFullname(holder, level);
            Button button = entris$listButton(label, 92, 3 + 12 * (i - first), 81, () -> entris$pick(holder));
            button.active = level > 0 || Enchantments.compatible(holder, entris$chosen.keySet());
        }
        if (pages > 1) {
            entris$listButton(Component.literal("<"), 92, 138, 20, () -> entris$page--);
            entris$listButton(Component.literal((entris$page + 1) + "/" + pages), 113, 138, 39, () -> {
            }).active = false;
            entris$listButton(Component.literal(">"), 153, 138, 20, () -> entris$page++);
        }
        entris$listButton(Component.literal("ENCHANT"), 92, 150, 81, this::entris$submit);
    }

    @Unique
    private Button entris$listButton(Component label, int x, int y, int width, Runnable action) {
        Button button = addRenderableWidget(Button.builder(label, pressed -> {
            setFocused(null);
            action.run();
            entris$rebuildList();
        }).bounds(leftPos + x, topPos + y, width, 12).build());
        entris$listWidgets.add(button);
        return button;
    }

    /** Click buys the next level, shift-click refunds the enchantment. */
    @Unique
    private void entris$pick(Holder<Enchantment> holder) {
        int cost = EntrisClient.config.pointsPerEnchant();
        int level = entris$chosen.getOrDefault(holder, 0);
        if (minecraft.hasShiftDown()) {
            entris$game.score += level * cost;
            entris$chosen.remove(holder);
        } else if (level < holder.value().getMaxLevel() && entris$game.score >= cost
                && Enchantments.compatible(holder, entris$chosen.keySet())) {
            entris$chosen.put(holder, level + 1);
            entris$game.score -= cost;
        }
    }

    @Unique
    private void entris$submit() {
        List<String> requested = new ArrayList<>();
        entris$chosen.forEach((holder, level) -> requested.add(holder.getRegisteredName() + " " + level));
        EntrisClient.send(new Payloads.Enchant(requested));
        if (!requested.isEmpty())
            minecraft.player.playSound(SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 1.0F);
        entris$clearList();
    }
}
