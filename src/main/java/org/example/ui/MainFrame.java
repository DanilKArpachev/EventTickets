package org.example.ui;

import org.example.service.BookingService;
import org.example.service.EventService;
import org.example.thread.Background;
import org.example.thread.HoldExpiryTask;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/** Главное окно: шапка с меню и страницы. */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menuBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, JButton> menu = new LinkedHashMap<>();

    public MainFrame(EventService eventService, BookingService bookingService, HoldExpiryTask expiryTask) {
        super("Билеты на ивенты");
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(14, 28, 14, 28)));
        header.add(Theme.label("Билеты на ивенты", 22, true, Theme.INK), BorderLayout.WEST);
        menuBar.setOpaque(false);
        header.add(menuBar, BorderLayout.EAST);

        addPage("Афиша", new EventsPage(eventService, bookingService));
        addPage("Мои билеты", new TicketsPage(bookingService));
        addPage("Админ-панель", new AdminPage(eventService));
        // Новые страницы («Статистика») подключаются здесь же

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        open("Афиша");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                expiryTask.stop();
                Background.shutdown();
            }
        });
    }

    private void addPage(String name, Page page) {
        pages.put(name, page);
        content.add(page, name);
        JButton button = Theme.secondary(name);
        button.addActionListener(e -> open(name));
        menu.put(name, button);
        menuBar.add(button);
    }

    private void open(String name) {
        for (Map.Entry<String, JButton> item : menu.entrySet()) {
            boolean active = item.getKey().equals(name);
            ((Theme.FlatButton) item.getValue()).setFill(active ? Theme.INK : new Color(0xE9E6DF));
            item.getValue().setForeground(active ? Color.WHITE : Theme.INK);
        }
        cards.show(content, name);
        pages.get(name).onOpen();
    }
}
