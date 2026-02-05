package com.rahul.simon;

import com.rahul.simon.ui.SimonFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimonFrame().setVisible(true));
    }

}
