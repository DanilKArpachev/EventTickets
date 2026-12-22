package org.example;

import org.example.db.DBConnection;
import org.example.repository.RepositoryFactory;
import org.example.service.BookingService;
import org.example.service.EventService;
import org.example.thread.HoldExpiryTask;
import org.example.ui.MainFrame;
import org.example.ui.Theme;

import javax.swing.*;

/** Точка входа: собирает приложение (репозитории → сервисы → поток → окно). */
public class Main {

    public static void main(String[] args) {
        Theme.install();                      // ставим FlatLaf до любых окон, включая сообщения об ошибках
        try {
            DBConnection.getInstance();      // сразу проверяем, что есть db.properties
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Настройка базы", JOptionPane.ERROR_MESSAGE);
            return;
        }
        EventService eventService = new EventService(RepositoryFactory.events(), RepositoryFactory.venues());
        BookingService bookingService = new BookingService(RepositoryFactory.seats(), RepositoryFactory.orders());
        HoldExpiryTask expiryTask = new HoldExpiryTask(bookingService);
        expiryTask.start();

        SwingUtilities.invokeLater(() -> new MainFrame(eventService, bookingService, expiryTask).setVisible(true));
    }
}
