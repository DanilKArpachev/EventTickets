package org.example.thread;

import javax.swing.SwingUtilities;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * МНОГОПОТОЧНОСТЬ: запросы к базе идут в фоновом потоке, чтобы окно не зависало.
 * Поток один, поэтому запросы выполняются строго в том порядке, в котором их отправили.
 * Результат возвращается в поток интерфейса через SwingUtilities.invokeLater.
 */
public final class Background {

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(
            task -> new Thread(task, "database-worker"));

    private Background() {}

    public static <T> void run(Callable<T> task, Consumer<T> onSuccess, Consumer<Exception> onError) {
        EXECUTOR.submit(() -> {
            try {
                T result = task.call();
                SwingUtilities.invokeLater(() -> onSuccess.accept(result));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> onError.accept(e));
            }
        });
    }

    /** Доделать начатое и завершиться. */
    public static void shutdown() { EXECUTOR.shutdown(); }
}
