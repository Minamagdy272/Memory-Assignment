package com.mmu.ui;

import com.mmu.model.MemoryBlock;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import java.util.*;

/**
 * Canvas for drawing the memory map.
 */
public class MemoryMapCanvas extends Canvas {
    private static final double PADDING = 10;
    private static final double BLOCK_WIDTH = 120;
    private static final double FONT_SIZE = 10;
    private static final double MIN_BLOCK_HEIGHT = 15;

    private Map<String, Color> pidColorMap;
    private Random random;

    public MemoryMapCanvas() {
        super(BLOCK_WIDTH + 2 * PADDING, 500);
        this.pidColorMap = new HashMap<>();
        this.random = new Random(42); // Fixed seed for consistent colors
        setStyle("-fx-border-color: #ccc; -fx-border-width: 1;");
    }

    /**
     * Draws the memory layout.
     */
    public void draw(List<MemoryBlock> layout, int totalMemory) {
        GraphicsContext gc = getGraphicsContext2D();
        double height = getHeight();
        double width = getWidth();

        // Clear canvas
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, width, height);

        if (layout == null || layout.isEmpty() || totalMemory == 0) {
            return;
        }

        double scale = (height - 2 * PADDING) / totalMemory;

        double currentY = PADDING;

        for (MemoryBlock block : layout) {
            double blockHeight = block.getSize() * scale;
            if (blockHeight < MIN_BLOCK_HEIGHT) {
                blockHeight = MIN_BLOCK_HEIGHT;
            }

            drawBlock(gc, block, currentY, blockHeight);
            currentY += blockHeight;
        }

        // Draw border
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeRect(PADDING, PADDING, BLOCK_WIDTH, height - 2 * PADDING);
    }

    private void drawBlock(GraphicsContext gc, MemoryBlock block, double y, double height) {
        Color color = getBlockColor(block);
        gc.setFill(color);
        gc.fillRect(PADDING, y, BLOCK_WIDTH, height);

        // Draw border
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(PADDING, y, BLOCK_WIDTH, height);

        // Draw label
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(FONT_SIZE));
        String text = block.getLabel();
        if (height > 25) {
            gc.fillText(text, PADDING + 5, y + 15);
            gc.fillText("(" + block.getSize() + ")", PADDING + 5, y + 25);
        } else if (height > 15) {
            gc.fillText(text, PADDING + 5, y + 12);
        }
    }

    private Color getBlockColor(MemoryBlock block) {
        switch (block.getType()) {
            case OS:
                return Color.web("#424242");
            case HOLE:
                return Color.web("#e0e0e0");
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

