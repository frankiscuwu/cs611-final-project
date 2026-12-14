package GUI;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;

/** App-wide look and feel and shared colors. */
final class Theme {

    static final Color SCARLET = new Color(0xCC0000);
    static final Color TAKEN = new Color(0x555555); // booked seats; also shown in the seat legend

    private Theme() {

    }

    static void install() {
        // FlatLaf derives its tab underline, focus ring, etc. from the accent color
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#CC0000"));
        FlatLightLaf.setup();

        UIManager.put("Button.arc", 999); //fully rounded Buttons
        UIManager.put("ToggleButton.arc", 12);

        UIManager.put("TabbedPane.underlineColor", SCARLET);
        UIManager.put("TabbedPane.inactiveUnderlineColor", SCARLET);

        // Selected rows, with or without keyboard focus
        for (String component : new String[]{"List", "Table"}) {
            UIManager.put(component + ".selectionBackground", SCARLET); // when a JPanel is selected, ex: the details table, the row selected is scarlet
            UIManager.put(component + ".selectionForeground", Color.WHITE);
            UIManager.put(component + ".selectionInactiveBackground", SCARLET); // when a movieslist row is selected, then the user clicks on a different jpanel, the row selected is still scarlet
            UIManager.put(component + ".selectionInactiveForeground", Color.WHITE);
        }

        // Toggle buttons are the seats: selected = yours, disabled = taken
        UIManager.put("ToggleButton.selectedBackground", SCARLET);
        UIManager.put("ToggleButton.selectedForeground", Color.WHITE);
        UIManager.put("ToggleButton.disabledBackground", TAKEN); // taken seats are dark gray
        UIManager.put("ToggleButton.disabledText", Color.WHITE);

        //rounded corners for search bar
        UIManager.put("TextComponent.arc", 999);
        
        // round the dropdown menu items
        UIManager.put("Component.arc", 999);
    }

    // main button for booking a showing.
    static void primary(JButton button) {
        button.putClientProperty("FlatLaf.style",
                "background: #CC0000; foreground: #FFFFFF; "
                        + "focusedBackground: #CC0000; hoverBackground: #B00000; pressedBackground: #900000");
    }

    // rounded white panel with a thin gray outline
    static void card(JPanel panel) {
        panel.putClientProperty("FlatLaf.style",
                "background: #FFFFFF; border: 14,16,14,16,#D8D8D8,1,16"); // padding, color, thickness, corner arc
    }
}
