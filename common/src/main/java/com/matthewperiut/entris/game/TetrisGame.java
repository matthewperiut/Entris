package com.matthewperiut.entris.game;

import com.matthewperiut.entris.Entris;
import com.matthewperiut.entris.EntrisClient;
import com.matthewperiut.entris.Payloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class TetrisGame {
    public enum Tile {
        NONE, BLUE, GREEN, LIGHT_BLUE, ORANGE, PURPLE, RED, YELLOW
    }

    private static final ResourceLocation[] TILES = Arrays.stream(Tile.values()).skip(1)
            .map(tile -> Entris.id("textures/gui/sprites/container/enchanting_table/tile_" + tile.name().toLowerCase(java.util.Locale.ROOT) + ".png"))
            .toArray(ResourceLocation[]::new);

    private final Tile[][] screen = new Tile[10][24];
    private final LinkedList<Tetromino.Shape> bag = new LinkedList<>();
    private final Random random = new Random();

    private Tetromino current;
    private Tetromino held;
    private boolean holdUsed;
    private int currentX, currentY;
    private boolean started;
    private boolean over;
    private boolean scoreSent;
    private boolean leftHeld, rightHeld, downHeld;
    private int repeatDelay;
    private int dropTimer;
    private int ticksLeft;
    public int score;

    public TetrisGame() {
        for (Tile[] column : screen)
            Arrays.fill(column, Tile.NONE);
    }

    public void start(int seconds) {
        started = true;
        ticksLeft = seconds * 20;
        spawn();
    }

    public boolean running() {
        return started && !over;
    }

    public int secondsLeft() {
        return ticksLeft / 20;
    }

    public void tick() {
        if (!started)
            return;
        if (over || ticksLeft <= 0) {
            over = true;
            if (!scoreSent) {
                EntrisClient.send(new Payloads.Finish(score));
                scoreSent = true;
            }
            return;
        }
        ticksLeft--;

        if (repeatDelay > 0) {
            repeatDelay--;
        } else {
            if (leftHeld && move(-1, 0))
                sound("move");
            if (rightHeld && move(1, 0))
                sound("move");
            repeatDelay = 1;
        }

        if (++dropTimer >= (downHeld ? 1 : 20)) {
            if (move(0, -1)) {
                sound("tick");
            } else {
                place();
                sound("finalize");
                next();
            }
            dropTimer = 0;
        }
    }

    public boolean keyPressed(int key, int scan) {
        if (!running())
            return false;
        if (EntrisClient.LEFT.matches(key, scan)) {
            if (!leftHeld) {
                if (move(-1, 0))
                    sound("move");
                leftHeld = true;
                repeatDelay = 3;
            }
        } else if (EntrisClient.RIGHT.matches(key, scan)) {
            if (!rightHeld) {
                if (move(1, 0))
                    sound("move");
                rightHeld = true;
                repeatDelay = 3;
            }
        } else if (EntrisClient.DOWN.matches(key, scan)) {
            downHeld = true;
        } else if (EntrisClient.HARD_DROP.matches(key, scan)) {
            while (move(0, -1)) ;
            place();
            sound("hard_drop");
            next();
        } else if (EntrisClient.ROTATE_LEFT.matches(key, scan)) {
            rotate(1);
        } else if (EntrisClient.ROTATE_RIGHT.matches(key, scan) || EntrisClient.UP.matches(key, scan)) {
            rotate(-1);
        } else if (EntrisClient.HOLD.matches(key, scan)) {
            hold();
        }
        return true;
    }

    public void keyReleased(int key, int scan) {
        if (EntrisClient.LEFT.matches(key, scan))
            leftHeld = false;
        if (EntrisClient.RIGHT.matches(key, scan))
            rightHeld = false;
        if (EntrisClient.DOWN.matches(key, scan))
            downHeld = false;
    }

    private void next() {
        clearLines();
        spawn();
        holdUsed = false;
    }

    private void spawn() {
        // Keep at least one shape queued so there is always a next piece to preview.
        while (bag.size() < 2) {
            List<Tetromino.Shape> shapes = new ArrayList<>(Arrays.asList(Tetromino.Shape.values()));
            Collections.shuffle(shapes, random);
            bag.addAll(shapes);
        }
        current = new Tetromino(bag.poll());
        resetPosition();
    }

    private void resetPosition() {
        currentX = 4;
        currentY = 18;
        if (!current.isValidPosition(screen, currentX, currentY))
            over = true;
    }

    private boolean move(int dx, int dy) {
        if (!current.isValidPosition(screen, currentX + dx, currentY + dy))
            return false;
        currentX += dx;
        currentY += dy;
        return true;
    }

    private void rotate(int direction) {
        Tetromino rotated = current.rotate(direction);
        for (int[] offset : Tetromino.getKickOffsets(current.getShape(), current.getRotationState(), direction)) {
            if (rotated.isValidPosition(screen, currentX + offset[0], currentY + offset[1])) {
                current = rotated;
                currentX += offset[0];
                currentY += offset[1];
                sound("rotate");
                return;
            }
        }
    }

    private void hold() {
        if (holdUsed)
            return;
        Tetromino previous = held;
        held = new Tetromino(current.getShape());
        if (previous == null) {
            spawn();
        } else {
            current = previous;
            resetPosition();
        }
        sound("swap");
        holdUsed = true;
    }

    private void place() {
        for (int y = 0; y < current.getTiles().length; y++) {
            for (int x = 0; x < current.getTiles()[y].length; x++) {
                Tile tile = current.getTileAt(x, y);
                int boardX = currentX + x, boardY = currentY + y;
                if (tile != Tile.NONE && boardY >= 0 && boardY < 24 && boardX >= 0 && boardX < 10)
                    screen[boardX][boardY] = tile;
            }
        }
    }

    private void clearLines() {
        int cleared = 0;
        for (int row = 0; row < 24; row++) {
            boolean full = true;
            for (int x = 0; x < 10; x++)
                full &= screen[x][row] != Tile.NONE;
            if (!full)
                continue;
            cleared++;
            for (int y = row; y < 23; y++)
                for (int x = 0; x < 10; x++)
                    screen[x][y] = screen[x][y + 1];
            for (int x = 0; x < 10; x++)
                screen[x][23] = Tile.NONE;
            row--;
        }
        score += new int[]{0, 100, 300, 500, 800}[Math.min(cleared, 4)];
    }

    /** x, y is the bottom-left tile of the board. */
    public void render(GuiGraphics graphics, int x, int y) {
        if (!started)
            return;
        for (int column = 0; column < 10; column++)
            for (int row = 0; row < 20; row++)
                if (screen[column][row] != Tile.NONE)
                    tile(graphics, screen[column][row], x + column * 8, y - row * 8, 1.0F);
        if (over)
            return;
        int landing = currentY;
        while (current.isValidPosition(screen, currentX, landing - 1))
            landing--;
        piece(graphics, current, currentX, landing, x, y, 0.4F);
        piece(graphics, current, currentX, currentY, x, y, 1.0F);
    }

    public void renderHold(GuiGraphics graphics, int x, int y) {
        if (held != null)
            piece(graphics, held, 0, 0, x, y, 1.0F);
    }

    public void renderNext(GuiGraphics graphics, int x, int y) {
        if (running() && !bag.isEmpty())
            piece(graphics, new Tetromino(bag.peek()), 0, 0, x, y, 1.0F);
    }

    private static void piece(GuiGraphics graphics, Tetromino piece, int x, int y, int offsetX, int offsetY, float alpha) {
        for (int j = 0; j < piece.getTiles().length; j++) {
            for (int i = 0; i < piece.getTiles()[j].length; i++) {
                Tile tile = piece.getTileAt(i, j);
                if (tile != Tile.NONE && y + j >= 0 && y + j < 20 && x + i >= 0 && x + i < 10)
                    tile(graphics, tile, offsetX + (x + i) * 8, offsetY - (y + j) * 8, alpha);
            }
        }
    }

    private static void tile(GuiGraphics graphics, Tile tile, int x, int y, float alpha) {
        graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        graphics.blit(TILES[tile.ordinal() - 1], x, y, 0, 0, 8, 8, 8, 8);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void sound(String name) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(
                SoundEvent.createVariableRangeEvent(Entris.id(name)), 1.0F, 1.0F));
    }
}
