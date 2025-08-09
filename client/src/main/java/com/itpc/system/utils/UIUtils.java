package com.itpc.system.utils;

import javax.swing.*;
import java.awt.*;

public class UIUtils {
    public static ImageIcon createScaledIcon(String path, int width, int height) {
        try {
            ImageIcon icon = new ImageIcon(UIUtils.class.getResource(path));
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    public static void centerWindow(Window window) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        window.setLocation(
            (screenSize.width - window.getWidth()) / 2,
            (screenSize.height - window.getHeight()) / 2
        );
    }
}