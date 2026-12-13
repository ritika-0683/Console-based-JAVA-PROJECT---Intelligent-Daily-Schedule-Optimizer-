
import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.util.concurrent.*;

public class DesktopNotifier {

    private static TrayIcon trayIcon;

    private static final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "Deadline-Notifier");
            t.setDaemon(true);
            return t;
        });

    // START NOTIFICATION SYSTEM
    public static void start() {

        setupDesktopNotification();

        scheduler.scheduleAtFixedRate(
            DesktopNotifier::checkDeadlines,
            0, 1, TimeUnit.MINUTES
        );

        System.out.println("Desktop reminder system started!");
    }

    // SETUP WINDOWS DESKTOP NOTIFICATION
    private static void setupDesktopNotification() {

        try {
            if (!SystemTray.isSupported()) {
                System.out.println("Desktop notifications are not supported.");
                return;
            }

            SystemTray tray = SystemTray.getSystemTray();

            BufferedImage image = new BufferedImage(
                16, 16, BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g = image.createGraphics();
            g.setColor(Color.BLUE);
            g.fillOval(2, 2, 12, 12);
            g.dispose();

            trayIcon = new TrayIcon(image, "INTELLIPLAN X");
            trayIcon.setImageAutoSize(true);

            tray.add(trayIcon);

        } catch (Exception e) {
            System.out.println("Notification setup error: " + e.getMessage());
        }
    }

    // CHECK TASK DEADLINES EVERY MINUTE
    private static void checkDeadlines() {
        System.out.println("DEBUG: Checking task deadlines...");

        String sql = "SELECT id, title, deadline FROM tasks " +
            "WHERE status = 'PENDING' " +
            "AND alert_sent = FALSE " +
            "AND deadline > NOW() " +
            "AND deadline <= DATE_ADD(NOW(), INTERVAL 24 HOUR)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String id = rs.getString("id");
                String title = rs.getString("title");
                Timestamp deadline = rs.getTimestamp("deadline");

                String message = "Task: " + title +
                    "\nDeadline: " + deadline;

                System.out.println("\n========== DEADLINE ALERT ==========");
                System.out.println(message);
                System.out.println("Your task is due within 24 hours!");
                System.out.println("====================================");

                if (trayIcon != null) {
                    trayIcon.displayMessage(
                        "INTELLIPLAN X - DEADLINE ALERT",
                        message,
                        TrayIcon.MessageType.WARNING
                    );
                }

                markAlertSent(con, id);
            }

        } catch (SQLException e) {
            System.out.println("Reminder error: " + e.getMessage());
        }
    }

    // PREVENT REPEATED ALERTS
    private static void markAlertSent(Connection con, String id)
            throws SQLException {

        String sql = "UPDATE tasks SET alert_sent = TRUE WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}

