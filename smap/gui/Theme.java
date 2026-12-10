package smap.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;

/** Shared colors and fonts so every screen looks consistent. */
final class Theme {
    static final Color GREEN = new Color(0x1F, 0x5F, 0x3F);
    static final Color GOLD = new Color(0xE0, 0xB0, 0x3A);
    static final Color LIGHT = new Color(0xF4, 0xF6, 0xF4);
    static final Color ROUTE = new Color(0xC6, 0x28, 0x28);
    static final Font TITLE = new Font("SansSerif", Font.BOLD, 18);
    static final Font HEADING = new Font("SansSerif", Font.BOLD, 14);
    static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    static final Font SMALL = new Font("SansSerif", Font.PLAIN, 11);

    private Theme() {
    }

    static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setFocusPainted(false);
        return b;
    }

    static JButton primary(String text) {
        JButton b = button(text);
        b.setBackground(GREEN);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return b;
    }

    static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY);
        return l;
    }

    static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(HEADING);
        return l;
    }
}
