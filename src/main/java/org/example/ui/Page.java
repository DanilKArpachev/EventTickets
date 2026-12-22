package org.example.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Общая основа страниц. Новая страница = новый наследник + одна строка addPage в MainFrame. */
public abstract class Page extends JPanel {

    protected Page() {
        super(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 28, 20, 28));
    }

    /** Вызывается каждый раз, когда страницу открывают. */
    public abstract void onOpen();
}
