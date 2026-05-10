package com.mmu.ui;

import com.mmu.model.MemoryBlock;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import java.util.*;

/**
 * Canvas for drawing the memory map as one continuous vertical block.
 */
public class MemoryMapCanvas extends Canvas {
    private static final double PADDING_LEFT = 50;   // space for address labels
    private static final double PADDING_RIGHT = 10;
    private static final double PADDING_TOP = 10;
    private static final double PADDING_BOTTOM = 10;
    private static final double BLOCK_WIDTH = 140;
    private static final double FONT_SIZE = 10;
    private static final double ADDR_FONT_SIZE = 9;
    private static final double MIN_BLOCK_HEIGHT = 18;

    private Map<String, Color> pidColorMap;
    private Random random;

    public MemoryMapCanvas() {
        super(PADDING_LEFT + BLOCK_WIDTH + PADDING_RIGHT, 500);
        this.pidColorMap = new HashMap<>();
        this.random = new Random(42); // Fixed seed for consistent colors
        setStyle("-fx-border-color: #ccc; -fx-border-width: 1;");
    }

    /**
     * Draws the memory layout as one continuous vertical rectangular block.
     */
    public void draw(List<MemoryBlock> layout, int totalMemory) {
        GraphicsContext gc = getGraphicsContext2D();
        double canvasHeight = getHeight();
        double canvasWidth = getWidth();

        // Clear canvas
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvasWidth, canvasHeight);

        if (layout == null || layout.isEmpty() || totalMemory == 0) {
            return;
        }

        double drawableHeight = canvasHeight - PADDING_TOP - PADDING_BOTTOM;
        double scale = drawableHeight / totalMemory;

        // Draw each block at its proportional position
        for (MemoryBlock block : layout) {
            double y = PADDING_TOP + block.getStart() * scale;
            double blockHeight = block.getSize() * scale;
            if (blockHeight < MIN_BLOCK_HEIGHT) {
                blockHeight = MIN_BLOCK_HEIGHT;
            }

            drawBlock(gc, block, y, blockHeight);

            // Draw start address label on the left side
            gc.setFill(Color.web("#333"));
            gc.setFont(Font.font("Monospaced", ADDR_FONT_SIZE));
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.fillText(String.valueOf(block.getStart()), PADDING_LEFT - 5, y + 10);
        }

        // Draw the end address of the last block
        if (!layout.isEmpty()) {
            MemoryBlock last = layout.get(layout.size() - 1);
            double lastY = PADDING_TOP + (last.getStart() + last.getSize()) * scale;
            double adjustedLastY = Math.min(lastY, canvasHeight - PADDING_BOTTOM);
            gc.setFill(Color.web("#333"));
            gc.setFont(Font.font("Monospaced", ADDR_FONT_SIZE));
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.fillText(String.valueOf(totalMemory), PADDING_LEFT - 5, adjustedLastY);
        }

        // Draw outer border around the entire memory block
        gc.setTextAlign(TextAlignment.LEFT); // reset
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeRect(PADDING_LEFT, PADDING_TOP, BLOCK_WIDTH, drawableHeight);
    }

    private void drawBlock(GraphicsContext gc, MemoryBlock block, double y, double height) {
        Color color = getBlockColor(block);
        gc.setFill(color);
        gc.fillRect(PADDING_LEFT, y, BLOCK_WIDTH, height);

        // Draw cell border
        gc.setStroke(Color.web("#888"));
        gc.setLineWidth(0.5);
        gc.strokeRect(PADDING_LEFT, y, BLOCK_WIDTH, height);

        // Draw label text
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font(FONT_SIZE));

        // Choose text color based on block darkness
        if (block.getType() == MemoryBlock.BlockType.UNAVAILABLE) {
            gc.setFill(Color.WHITE);
        } else {
            gc.setFill(Color.BLACK);
        }

        String text = block.getLabel();
        if (height > 28) {
            gc.fillText(text, PADDING_LEFT + 5, y + 14);
            gc.fillText("(" + block.getSize() + ")", PADDING_LEFT + 5, y + 26);
        } else if (height > 15) {
            gc.fillText(text, PADDING_LEFT + 5, y + 13);
        }
    }

    private Color getBlockColor(MemoryBlock block) {
        switch (block.getType()) {
            case OS:
                return Color.web("#424242");
            case UNAVAILABLE:
                return Color.web("#616161");  // dark gray for reserved/OS memory
            case HOLE:
                return Color.web("#e0e0e0");  // light gray for free holes
            case ALLOCATED:
                String pid = block.getPid();
                if (!pidColorMap.containsKey(pid)) {
                    pidColorMap.put(pid, generateColor(pid));
                }
                return pidColorMap.get(pid);
            default:
                return Color.LIGHTGRAY;
        }
    }

    private Color generateColor(String pid) {
        random.setSeed(pid.hashCode());
        return Color.hsb(random.nextDouble() * 360, 0.7, 0.9);
    }
}
