package com.thatcuteone.nrcStandalone;


import com.thatcuteone.nrcStandalone.data.NoriskPack;
import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;

import javax.swing.*;


import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class Window {
    public static String showDropdownAndWait() {
        AtomicReference<String> selectedValue = new AtomicReference<>();

        try {
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
        } catch (Exception e) {
            log.error("error stuff with window happened",e);
        }


        // Create a modal dialog
        JDialog dialog = new JDialog();
        dialog.setTitle("Select Noriskclient Pack");
        dialog.setModal(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(400, 200);

        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                System.exit(0);
            }
        });

        // Create dropdown
        NRCInstaller nrcInstaller = NRCInstaller.getInstance();
        Map<String, NoriskPack> packs = nrcInstaller.getNRCPacks();
        List<Map.Entry<String, NoriskPack>> entryList = new ArrayList<>(packs.entrySet());

        List<String> priorityOrder = Arrays.asList("norisk-prod", "norisk-bughunter");

        entryList.sort((e1, e2) -> {
            int index1 = priorityOrder.indexOf(e1.getKey());
            int index2 = priorityOrder.indexOf(e2.getKey());

            if (index1 >= 0 && index2 >= 0) {
                // Both are priority - sort by their order in the list
                return Integer.compare(index1, index2);
            } else if (index1 >= 0) {
                // e1 is priority, e2 is not
                return -1;
            } else if (index2 >= 0) {
                // e2 is priority, e1 is not
                return 1;
            } else {
                // Neither is priority - alphabetical order
                return e1.getKey().compareTo(e2.getKey());
            }
        });


        JComboBox<Map.Entry<String, NoriskPack>> dropdown = getEntryJComboBox(entryList.toArray(new Map.Entry[0]));

        JButton confirmButton = new JButton("Confirm");
        confirmButton.addActionListener(e -> {
            Map.Entry<String, NoriskPack> selectedEntry = dropdown.getItemAt(dropdown.getSelectedIndex());
            if (selectedEntry != null) {
                selectedValue.set(selectedEntry.getKey());
            }
            dialog.dispose();
        });
        // Layout
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Select Noriskclient Pack:"), gbc);

        gbc.gridx = 1;
        panel.add(dropdown, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(confirmButton, gbc);

        dialog.add(panel);
        dialog.setLocationRelativeTo(null);

        dialog.setVisible(true);

        return selectedValue.get();
    }

    private static @NonNull JComboBox<Map.Entry<String, NoriskPack>> getEntryJComboBox(Map.Entry<String, NoriskPack>[] entryArray) {
        JComboBox<Map.Entry<String, NoriskPack>> dropdown = new JComboBox<>(entryArray);

        // Custom renderer for displayName
        dropdown.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                if (value instanceof Map.Entry<?, ?> entry) {
                    Object pack = entry.getValue();
                    String displayText;
                    if (pack instanceof NoriskPack noriskPack) {
                        displayText = noriskPack.getDisplayName();
                    } else {
                        displayText = pack.toString();
                    }
                    return super.getListCellRendererComponent(list, displayText, index, isSelected, cellHasFocus);
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });

        dropdown.setSelectedIndex(0);
        return dropdown;
    }
}