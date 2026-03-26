package com.thatcuteone.nrcStandalone;


import com.thatcuteone.nrcStandalone.data.NoriskPack;
import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;

import javax.swing.*;
import java.awt.*;

import java.util.Map;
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
        Map.Entry<String, NoriskPack>[] entryArray = packs.entrySet().toArray(new Map.Entry[0]);
        JComboBox<Map.Entry<String, NoriskPack>> dropdown = getEntryJComboBox(entryArray);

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