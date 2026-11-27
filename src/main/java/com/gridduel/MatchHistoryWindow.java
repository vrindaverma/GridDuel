
package com.gridduel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MatchHistoryWindow extends JFrame {

    public MatchHistoryWindow(GameHistoryManager historyManager) {

        setTitle("Grid Duel - Match History");
        setSize(750, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {
            "Match No.",
            "Player X",
            "Player O",
            "Result",
            "Date and Time"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ArrayList<GameRecord> records =
                historyManager.getHistory();

        int matchNumber = 1;

        for (GameRecord record : records) {

            Object[] row = {
                matchNumber++,
                record.getPlayerX(),
                record.getPlayerO(),
                record.getResult(),
                record.getPlayedAt().toString()
            };

            model.addRow(row);
        }

        JTable table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(table);

        JLabel heading = new JLabel(
                "MATCH HISTORY",
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        add(heading, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
}
