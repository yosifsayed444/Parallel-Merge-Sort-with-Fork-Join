package mergesort.gui;

import javax.swing.*;
import java.awt.*;

public class WorkerPanel extends JPanel {

    private final JLabel threadLabel;
    private final JLabel operationLabel;
    private final JLabel rangeLabel;
    private final JLabel recentActivityLabel;

    private final Timer completionTimer;

    public WorkerPanel(String threadName) {

        setLayout(new GridLayout(4, 1, 3, 3));

        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        threadLabel = new JLabel(threadName);
        operationLabel = new JLabel("Waiting for task...");
        rangeLabel = new JLabel("");
        recentActivityLabel = new JLabel("");

        threadLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        operationLabel.setFont(
                new Font("Arial", Font.PLAIN, 12));

        rangeLabel.setFont(
                new Font("Arial", Font.PLAIN, 11));

        recentActivityLabel.setFont(
                new Font("Arial", Font.ITALIC, 11));

        add(threadLabel);
        add(operationLabel);
        add(rangeLabel);
        add(recentActivityLabel);

        completionTimer = new Timer(700, e -> recentActivityLabel.setText(""));

        completionTimer.setRepeats(false);
    }

    public void updateActivity(WorkerEvent event) {

        switch (event.getType()) {

            case WorkerEvent.TASK_STARTED:
                break;

            case WorkerEvent.SPLITTING:
                operationLabel.setText("Splitting");
                updateRange(event);
                break;

            case WorkerEvent.SEQUENTIAL_SORTING:
                break;

            case WorkerEvent.MERGING:
                operationLabel.setText("Merging");
                updateRange(event);
                break;

            case WorkerEvent.TASK_COMPLETED:
                recentActivityLabel.setText(
                        "Completed current task");

                completionTimer.restart();
                break;

            default:
                operationLabel.setText(event.getType());
                updateRange(event);
        }
    }

    private void updateRange(WorkerEvent event) {

        rangeLabel.setText(
                "Range: [" + event.getLeft()
                        + " ... " + event.getRight() + "]");
    }

    public void finishVisualization() {

        completionTimer.stop();

        operationLabel.setText("Sorting completed");
        recentActivityLabel.setText("");
        rangeLabel.setText("");
    }
}
