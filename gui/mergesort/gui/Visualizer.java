package mergesort.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Visualizer extends JPanel {

    private static final int SLOT_WIDTH = 110;
    private static final int LEFT_MARGIN = 40;
    private static final int TOP_MARGIN = 35;
    private static final int LEVEL_GAP = 125;
    private static final int NODE_HEIGHT = 64;
    private int animationDuration = 400;
    private static final int ANIMATION_FRAME_DELAY = 16;

    private Timer animationTimer;
    private long animationStartTime;
    private float animationProgress;
    private boolean animating;
    private boolean animationPaused;
    private long animationPausedAt;

    private int[] initialArray;
    private int[] currentArray;

    private TreeNode root;
    private final Map<Long, TreeNode> nodes;

    private String eventType;
    private long activeNodeKey;
    private static final int MERGE_HIGHLIGHT_DURATION = 700;

    private final Map<Long, Long> mergeHighlights;
    private Timer mergeHighlightTimer;
    private long pendingMergeHighlightKey = -1;
    private double cameraX;
    private double cameraY;
    private double cameraZoom = 1.0;
    private double targetCameraX;
    private double targetCameraY;
    private double targetCameraZoom = 1.0;
    private double cameraStartX;
    private double cameraStartY;
    private double cameraStartZoom;

    public Visualizer() {

        setBackground(Color.WHITE);

        initialArray = new int[0];
        currentArray = new int[0];

        nodes = new HashMap<>();
        mergeHighlights = new HashMap<>();

        eventType = "";
        activeNodeKey = -1;

        setPreferredSize(new Dimension(800, 170));

        animationProgress = 0;
        animating = false;

        animationTimer = new Timer(
                ANIMATION_FRAME_DELAY,
                e -> updateAnimation());

        mergeHighlightTimer = new Timer(
                ANIMATION_FRAME_DELAY,
                e -> updateMergeHighlights());

        mergeHighlightTimer.start();
    }

    public void setInitialArray(int[] array) {

        initialArray = array.clone();
        currentArray = array.clone();

        nodes.clear();
        mergeHighlights.clear();
        pendingMergeHighlightKey = -1;

        eventType = "Starting array";
        activeNodeKey = -1;
        animating = false;
        animationPaused = false;

        if (animationTimer.isRunning()) {
            animationTimer.stop();
        }

        if (array.length > 0) {

            root = new TreeNode(
                    0,
                    array.length - 1,
                    0,
                    array.clone(),
                    LEFT_MARGIN + array.length * SLOT_WIDTH / 2,
                    TOP_MARGIN);

            nodes.put(getNodeKey(0, array.length - 1), root);

        } else {
            root = null;
        }

        if (root != null) {

            cameraX = root.currentX;
            cameraY = root.currentY + NODE_HEIGHT / 2.0;

            targetCameraX = cameraX;
            targetCameraY = cameraY;

            cameraZoom = 1.0;
            targetCameraZoom = 1.0;
        }

        updatePreferredSize();
        repaint();
    }

    public void showEvent(SortEvent event) {

        if (event == null || root == null) {
            return;
        }

        int left = event.getLeft();
        int middle = event.getMiddle();
        int right = event.getRight();

        if (left < 0 || right >= initialArray.length
                || left > middle || middle >= right) {
            return;
        }

        TreeNode parent = nodes.get(getNodeKey(left, right));

        if (parent == null) {
            return;
        }

        eventType = event.getType();
        activeNodeKey = getNodeKey(left, right);
        targetCameraX = parent.currentX;
        targetCameraY = parent.currentY + NODE_HEIGHT / 2.0;

        if (SortEvent.SPLIT.equals(event.getType())) {

            createChildNode(parent, left, middle, parent.depth + 1);
            createChildNode(parent, middle + 1, right, parent.depth + 1);
            updatePreferredSize();
            targetCameraZoom = calculateCameraZoom();

            startAnimation();

            updatePreferredSize();

        } else if (SortEvent.MERGE.equals(event.getType())) {

            int[] mergedValues = event.getMergedValues();

            pendingMergeHighlightKey = getNodeKey(left, right);
            targetCameraZoom = calculateCameraZoom();

            startAnimation();

            if (mergedValues != null
                    && mergedValues.length == right - left + 1) {

                parent.values = mergedValues.clone();

                System.arraycopy(
                        mergedValues,
                        0,
                        currentArray,
                        left,
                        mergedValues.length);
            }
        }

        repaint();
    }

    private void createChildNode(
            TreeNode parent,
            int left,
            int right,
            int depth) {

        long key = getNodeKey(left, right);

        if (nodes.containsKey(key)) {
            return;
        }

        int[] values = Arrays.copyOfRange(
                initialArray,
                left,
                right + 1);

        TreeNode child = new TreeNode(
                left,
                right,
                depth,
                values,
                parent.currentX,
                parent.currentY);

        child.targetX = LEFT_MARGIN
                + (left + right + 1) * SLOT_WIDTH / 2;

        child.targetY = TOP_MARGIN + depth * LEVEL_GAP;

        nodes.put(key, child);

        if (left == parent.left) {
            parent.leftChild = child;
        } else {
            parent.rightChild = child;
        }
    }

    private long getNodeKey(int left, int right) {
        return ((long) left << 32) | (right & 0xffffffffL);
    }

    private void updatePreferredSize() {

        int width = LEFT_MARGIN * 2
                + initialArray.length * SLOT_WIDTH;

        int maxDepth = 0;

        for (TreeNode node : nodes.values()) {
            maxDepth = Math.max(maxDepth, node.depth);
        }

        int height = TOP_MARGIN * 2
                + (maxDepth + 1) * LEVEL_GAP;

        setPreferredSize(new Dimension(
                Math.max(width, 800),
                Math.max(height, 170)));

        revalidate();
    }

    private double calculateCameraZoom() {

        if (nodes.isEmpty()) {
            return 1.0;
        }

        double minX = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE;

        double minY = Double.MAX_VALUE;
        double maxY = Double.MIN_VALUE;

        for (TreeNode node : nodes.values()) {

            int nodeWidth = 110;

            double left = node.targetX - nodeWidth / 2.0;
            double right = node.targetX + nodeWidth / 2.0;

            minX = Math.min(minX, left);
            maxX = Math.max(maxX, right);

            minY = Math.min(minY, node.targetY);
            maxY = Math.max(maxY, node.targetY + NODE_HEIGHT);
        }

        double treeWidth = maxX - minX;
        double treeHeight = maxY - minY;
        targetCameraX = (minX + maxX) / 2.0;
        targetCameraY = (minY + maxY) / 2.0;

        double availableWidth = getWidth() - 80;
        double availableHeight = getHeight() - 100;

        if (availableWidth <= 0 || availableHeight <= 0) {
            return 1.0;
        }

        double zoomX = availableWidth / treeWidth;
        double zoomY = availableHeight / treeHeight;

        return Math.min(1.0, Math.min(zoomX, zoomY));
    }

    public void clearVisualization() {

        initialArray = new int[0];
        currentArray = new int[0];

        root = null;
        nodes.clear();
        mergeHighlights.clear();
        pendingMergeHighlightKey = -1;

        eventType = "";
        activeNodeKey = -1;

        updatePreferredSize();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g2 = (Graphics2D) graphics.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (root == null) {

                g2.setColor(Color.DARK_GRAY);
                g2.drawString(
                        "Enter an array and start visualization.",
                        20,
                        30);

                return;
            }

            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.setColor(Color.BLACK);

            g2.drawString(
                    "Operation: " + eventType,
                    20,
                    25);
            g2.translate(
                    getWidth() / 2.0,
                    getHeight() / 2.0);

            g2.scale(cameraZoom, cameraZoom);

            g2.translate(-cameraX, -cameraY);

            for (TreeNode node : nodes.values()) {

                if (node.leftChild != null) {
                    drawConnection(g2, node, node.leftChild);
                }

                if (node.rightChild != null) {
                    drawConnection(g2, node, node.rightChild);
                }
            }

            for (TreeNode node : nodes.values()) {
                drawNode(g2, node);
            }

        } finally {
            g2.dispose();
        }
    }

    private void drawConnection(
            Graphics2D g2,
            TreeNode parent,
            TreeNode child) {

        int parentX = getNodeCenterX(parent);
        int parentY = getNodeY(parent) + NODE_HEIGHT;

        int childX = getNodeCenterX(child);
        int childY = getNodeY(child);

        g2.setColor(new Color(150, 150, 150));
        g2.setStroke(new BasicStroke(2));

        g2.drawLine(
                parentX,
                parentY,
                childX,
                childY);
    }

    private void drawNode(
            Graphics2D g2,
            TreeNode node) {

        int width = getNodeWidth(g2, node);
        int x = getNodeCenterX(node) - width / 2;
        int y = getNodeY(node);

        long nodeKey = getNodeKey(node.left, node.right);

        boolean active = nodeKey == activeNodeKey;
        boolean mergeHighlighted = mergeHighlights.containsKey(nodeKey);

        if (active && SortEvent.SPLIT.equals(eventType)) {
            g2.setColor(new Color(190, 220, 245));

        } else if (mergeHighlighted
                || (active && SortEvent.MERGE.equals(eventType))) {

            g2.setColor(new Color(190, 235, 200));

        } else {
            g2.setColor(new Color(235, 235, 235));
        }

        g2.fillRoundRect(
                x,
                y,
                width,
                NODE_HEIGHT,
                12,
                12);

        g2.setColor(active ? Color.BLACK : Color.GRAY);

        float borderWidth = active
                ? 2.5f + 2.0f * animationProgress
                : 1.0f;

        g2.setStroke(new BasicStroke(borderWidth));

        g2.drawRoundRect(
                x,
                y,
                width,
                NODE_HEIGHT,
                12,
                12);

        g2.setFont(new Font("Arial", Font.BOLD, 13));

        String range = "[" + node.left + " - " + node.right + "]";

        FontMetrics metrics = g2.getFontMetrics();

        int rangeX = getNodeCenterX(node)
                - metrics.stringWidth(range) / 2;

        g2.setColor(Color.BLACK);

        g2.drawString(
                range,
                rangeX,
                y + 23);

        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        String values = getValuesText(node.values);

        metrics = g2.getFontMetrics();

        int valuesX = getNodeCenterX(node)
                - metrics.stringWidth(values) / 2;

        g2.drawString(
                values,
                valuesX,
                y + 46);
    }

    private int getNodeWidth(
            Graphics2D g2,
            TreeNode node) {

        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        FontMetrics metrics = g2.getFontMetrics();

        String values = getValuesText(node.values);

        return Math.max(
                82,
                metrics.stringWidth(values) + 24);
    }

    private String getValuesText(int[] values) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < values.length; i++) {

            if (i > 0) {
                result.append(", ");
            }

            result.append(values[i]);
        }

        return result.toString();
    }

    private int getNodeCenterX(TreeNode node) {
        return Math.round(node.currentX);
    }

    private int getNodeY(TreeNode node) {
        return Math.round(node.currentY);
    }

    private static class TreeNode {

        private final int left;
        private final int right;
        private final int depth;

        private int[] values;

        private TreeNode leftChild;
        private TreeNode rightChild;
        private float currentX;
        private float currentY;

        private float startX;
        private float startY;

        private float targetX;
        private float targetY;

        private TreeNode(
                int left,
                int right,
                int depth,
                int[] values,
                float x,
                float y) {

            this.left = left;
            this.right = right;
            this.depth = depth;
            this.values = values;

            currentX = x;
            currentY = y;

            startX = x;
            startY = y;

            targetX = x;
            targetY = y;
        }
    }

    private void addMergeHighlight(long nodeKey) {

        mergeHighlights.put(
                nodeKey,
                System.currentTimeMillis() + MERGE_HIGHLIGHT_DURATION);

        repaint();
    }

    private void updateMergeHighlights() {

        if (animationPaused) {
            return;
        }

        long currentTime = System.currentTimeMillis();

        boolean changed = mergeHighlights.entrySet().removeIf(
                entry -> currentTime >= entry.getValue());

        if (changed) {
            repaint();
        }
    }

    private void startAnimation() {

        animationStartTime = System.currentTimeMillis();
        animationProgress = 0;
        animating = true;
        cameraStartX = cameraX;
        cameraStartY = cameraY;
        cameraStartZoom = cameraZoom;
        animationPaused = false;

        for (TreeNode node : nodes.values()) {

            node.startX = node.currentX;
            node.startY = node.currentY;
        }

        if (!animationTimer.isRunning()) {
            animationTimer.start();
        }
    }

    private void updateAnimation() {

        long elapsed = System.currentTimeMillis() - animationStartTime;

        float progress = Math.min(
                1.0f,
                (float) elapsed / animationDuration);

        float smoothProgress = progress * progress
                * (3 - 2 * progress);

        animationProgress = smoothProgress;
        cameraX = cameraStartX
                + (targetCameraX - cameraStartX) * smoothProgress;

        cameraY = cameraStartY
                + (targetCameraY - cameraStartY) * smoothProgress;
        cameraZoom = cameraStartZoom
                + (targetCameraZoom - cameraStartZoom) * smoothProgress;

        for (TreeNode node : nodes.values()) {

            node.currentX = node.startX
                    + (node.targetX - node.startX) * smoothProgress;

            node.currentY = node.startY
                    + (node.targetY - node.startY) * smoothProgress;
        }

        repaint();

        if (progress >= 1.0f) {

            animationTimer.stop();
            animating = false;
            activeNodeKey = -1;

            if (pendingMergeHighlightKey != -1) {
                addMergeHighlight(pendingMergeHighlightKey);
                pendingMergeHighlightKey = -1;
            }

            repaint();
        }
    }

    public boolean isAnimating() {
        return animating;
    }

    public void setAnimationPaused(boolean paused) {

        if (animationPaused == paused) {
            return;
        }

        animationPaused = paused;

        if (paused) {

            animationPausedAt = System.currentTimeMillis();

            if (animating) {
                animationTimer.stop();
            }

        } else {

            long pauseDuration = System.currentTimeMillis() - animationPausedAt;

            if (animating) {
                animationStartTime += pauseDuration;
                animationTimer.start();
            }

            if (!mergeHighlights.isEmpty()) {

                for (Map.Entry<Long, Long> entry : mergeHighlights.entrySet()) {

                    entry.setValue(entry.getValue() + pauseDuration);
                }
            }
        }
    }

    public void setAnimationDuration(int duration) {
        animationDuration = duration;
    }
}
