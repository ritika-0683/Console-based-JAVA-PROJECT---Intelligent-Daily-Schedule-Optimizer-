
import java.sql.*;
import java.util.List;

public class TaskDAO {

    public static void saveTask(Task task) {

        String sql = "INSERT INTO tasks " +
            "(id, title, duration, importance, difficulty, deadline, energy, status, category) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "title=VALUES(title), duration=VALUES(duration), " +
            "importance=VALUES(importance), difficulty=VALUES(difficulty), " +
            "deadline=VALUES(deadline), energy=VALUES(energy), " +
            "status=VALUES(status), category=VALUES(category)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, task.getId());
            ps.setString(2, task.getTitle());
            ps.setInt(3, task.getDuration());
            ps.setInt(4, task.getImportance());
            ps.setInt(5, task.getDifficulty());
            ps.setTimestamp(6, Timestamp.valueOf(task.getDeadline()));
            ps.setString(7, task.getEnergy().name());
            ps.setString(8, task.getStatus().name());
            ps.setString(9, task.getCategory().name());

            ps.executeUpdate();

            System.out.println("Task saved to MySQL successfully!");

        } catch (Exception e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void saveAll(List<Task> tasks) {
        for (Task task : tasks) {
            saveTask(task);
        }
    }
}
