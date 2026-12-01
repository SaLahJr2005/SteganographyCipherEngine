package com.salah.steganography.view;

import com.salah.steganography.controller.SteganographyController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame {

    private final SteganographyController controller;

    // Encode tab fields
    private File selectedEncodeFile;
    private JLabel encodeFileLabel;
    private JLabel capacityLabel;
    private JTextArea messageArea;
    private JPasswordField encodePasswordField;

    // Decode tab fields
    private File selectedDecodeFile;
    private JLabel decodeFileLabel;
    private JPasswordField decodePasswordField;
    private JTextArea decodedMessageArea;

    public MainFrame() {
        this.controller = new SteganographyController();

        setTitle("Steganography & Cipher Engine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 480);
        setLocationRelativeTo(null); // Center on screen

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Encode (Hide Message)", createEncodePanel());
        tabbedPane.addTab("Decode (Extract Message)", createDecodePanel());
        add(tabbedPane);
    }

    private JPanel createEncodePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top: File picker + capacity info
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel fileRow = new JPanel(new BorderLayout(10, 0));

        JButton selectImageBtn = new JButton("Select Cover Image...");
        encodeFileLabel = new JLabel("No image selected");
        capacityLabel = new JLabel("Max capacity: -");

        selectImageBtn.addActionListener(e -> chooseEncodeImage());

        fileRow.add(selectImageBtn, BorderLayout.WEST);
        fileRow.add(encodeFileLabel, BorderLayout.CENTER);
        topPanel.add(fileRow);
        topPanel.add(capacityLabel);

        // Center: Secret message input
        messageArea = new JTextArea();
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Secret Message"));

        // Bottom: Password + Encode button
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        JPanel passwordRow = new JPanel(new BorderLayout(10, 0));
        passwordRow.add(new JLabel("Password:"), BorderLayout.WEST);
        encodePasswordField = new JPasswordField();
        passwordRow.add(encodePasswordField, BorderLayout.CENTER);

        JButton encodeBtn = new JButton("Encrypt & Save Stego PNG");
        encodeBtn.addActionListener(e -> handleEncode());

        bottomPanel.add(passwordRow, BorderLayout.NORTH);
        bottomPanel.add(encodeBtn, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void chooseEncodeImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images (PNG, JPG, BMP)", "png", "jpg", "jpeg", "bmp"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedEncodeFile = chooser.getSelectedFile();
            encodeFileLabel.setText(selectedEncodeFile.getName());
            try {
                int maxBytes = controller.getImageCapacity(selectedEncodeFile);
                capacityLabel.setText("Max capacity: " + maxBytes + " bytes");
            } catch (Exception ex) {
                capacityLabel.setText("Max capacity: Error reading image");
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleEncode() {
        if (selectedEncodeFile == null) {
            JOptionPane.showMessageDialog(this, "Please select a cover image first.", "Missing Image", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String message = messageArea.getText();
        String password = new String(encodePasswordField.getPassword());

        JFileChooser saveChooser = new JFileChooser();
        saveChooser.setDialogTitle("Save Stego Image As PNG");
        saveChooser.setSelectedFile(new File("stego_output.png"));

        if (saveChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File outputFile = saveChooser.getSelectedFile();
            if (!outputFile.getName().toLowerCase().endsWith(".png")) {
                outputFile = new File(outputFile.getAbsolutePath() + ".png");
            }

            try {
                controller.encode(selectedEncodeFile, outputFile, message, password);
                JOptionPane.showMessageDialog(this, "Message hidden and saved to:\n" + outputFile.getName(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Encoding Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createDecodePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top: File picker + password + Decode button
        JPanel topPanel = new JPanel(new GridLayout(3, 1, 5, 8));

        JPanel fileRow = new JPanel(new BorderLayout(10, 0));
        JButton selectStegoBtn = new JButton("Select Stego PNG...");
        decodeFileLabel = new JLabel("No image selected");
        selectStegoBtn.addActionListener(e -> chooseDecodeImage());
        fileRow.add(selectStegoBtn, BorderLayout.WEST);
        fileRow.add(decodeFileLabel, BorderLayout.CENTER);

        JPanel passwordRow = new JPanel(new BorderLayout(10, 0));
        passwordRow.add(new JLabel("Password:"), BorderLayout.WEST);
        decodePasswordField = new JPasswordField();
        passwordRow.add(decodePasswordField, BorderLayout.CENTER);

        JButton decodeBtn = new JButton("Extract & Decrypt Message");
        decodeBtn.addActionListener(e -> handleDecode());

        topPanel.add(fileRow);
        topPanel.add(passwordRow);
        topPanel.add(decodeBtn);

        // Center: Read-only output area
        decodedMessageArea = new JTextArea();
        decodedMessageArea.setEditable(false);
        decodedMessageArea.setLineWrap(true);
        decodedMessageArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(decodedMessageArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Decoded Message"));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void chooseDecodeImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Images", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedDecodeFile = chooser.getSelectedFile();
            decodeFileLabel.setText(selectedDecodeFile.getName());
            decodedMessageArea.setText(""); // Clear previous result
        }
    }

    private void handleDecode() {
        if (selectedDecodeFile == null) {
            JOptionPane.showMessageDialog(this, "Please select a stego PNG image first.", "Missing Image", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String password = new String(decodePasswordField.getPassword());

        try {
            String secretMessage = controller.decode(selectedDecodeFile, password);
            decodedMessageArea.setText(secretMessage);
        } catch (Exception ex) {
            decodedMessageArea.setText("");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Decoding Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}