package mergesort.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Visualizer extends JPanel {

    private int[] currentArray;
    private int left;
    private int right;
    private String eventType;
    private List<SortEvent> events;
    private int currentStep;

    public Visualizer() {

        setBackground(Color.WHITE);

        currentArray = new int[0];
        eventType = "";

        events = new java.util.ArrayList<>();
        currentStep = -1;
    }

    public void showEvent(SortEvent event) {

        currentArray = event.getArrayState();

        left = event.getLeft();
        right = event.getRight();

        eventType = event.getType();

        repaint();
    }

    public void setEvents(List<SortEvent> events) {

        this.events = new java.util.ArrayList<>(events);

        currentStep = -1;

        clearVisualization();
    }

    public void nextStep() {

        if (currentStep < events.size() - 1) {

            currentStep++;

            showEvent(events.get(currentStep));
        }
    }

    public void previousStep() {

        if (currentStep > 0) {

            currentStep--;

            showEvent(events.get(currentStep));
        }
    }

    public boolean canGoPrevious() {
        return currentStep > 0;
    }

    public boolean canGoNext() {
        return currentStep < events.size() - 1;
    }

    public void clearVisualization() {

        currentArray = new int[0];
        eventType = "";

        left = 0;
        right = 0;

        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        if (currentArray.length == 0) {
            graphics.drawString(
                    "Enter an array and start visualization.",
                    20, 30);
            return;
        }

        Graphics2D g2 = (Graphics2D) graphics;

        g2.setFont(new Font("Arial", Font.BOLD, 16));

        g2.drawString(
                "Operation: " + eventType,
                20, 30);

        int boxWidth = 55;
        int boxHeight = 45;
        int gap = 10;

        int totalWidth = currentArray.length * (boxWidth + gap) - gap;

        int startX = (getWidth() - totalWidth) / 2;
        int startY = 100;

        for (int i = 0; i < currentArray.length; i++) {

            int x = startX + i * (boxWidth + gap);

            if (i >= left && i <= right) {
                g2.setColor(new Color(173, 216, 230));
            } else {
                g2.setColor(Color.LIGHT_GRAY);
            }

            g2.fillRect(x, startY, boxWidth, boxHeight);

            g2.setColor(Color.BLACK);
            g2.drawRect(x, startY, boxWidth, boxHeight);

            String value = String.valueOf(currentArray[i]);

            FontMetrics metrics = g2.getFontMetrics();

            int textX = x + (boxWidth - metrics.stringWidth(value)) / 2;
            int textY = startY + (boxHeight + metrics.getAscent()) / 2 - 3;

            g2.drawString(value, textX, textY);
        }

        g2.setFont(new Font("Arial", Font.PLAIN, 13));

        g2.drawString(
                "Range: [" + left + " ... " + right + "]",
                20, 65);
    }

}
