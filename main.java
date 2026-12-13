
import java.util.*;
import java.time.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.stream.*;

// ==========================================
// ENUMS
// ==========================================

enum TaskStatus {
    PENDING, COMPLETED, MISSED
}

enum EnergyLevel {
    LOW, MEDIUM, HIGH
}

enum TaskCategory {
    STUDY, ASSIGNMENT, PERSONAL
}

// ==========================================
// INTERFACE 1: PRIORITY STRATEGY
// ==========================================

interface PriorityStrategy {
    double calculatePriority(Task task);
}

// ==========================================
// INTERFACE 2: SCHEDULING STRATEGY
// ==========================================

interface SchedulingStrategy {
    List<ScheduleEntry> generateSchedule(
        List<Task> tasks, UserProfile user, LocalDate date
    );
}

// ==========================================
// USER PROFILE CLASS
// ==========================================

class UserProfile implements Serializable {

    private String name;
    private LocalTime wakeTime;
    private LocalTime sleepTime;
    private int dailyLimit;

    private ArrayList<TimeBlock> commitments =
        new ArrayList<>();

    public UserProfile(String name, LocalTime wake,
                       LocalTime sleep, int dailyLimit) {

        if (name == null || name.isBlank()
        || wake.equals(sleep)
        || dailyLimit <= 0) {

    throw new IllegalArgumentException("Invalid profile!");
}
        this.name = name;
        this.wakeTime = wake;
        this.sleepTime = sleep;
        this.dailyLimit = dailyLimit;
    }

    public void addCommitment(TimeBlock block) {
        commitments.add(block);
    }

    public String getName() {
        return name;
    }

    public LocalTime getWakeTime() {
        return wakeTime;
    }

    public LocalTime getSleepTime() {
        return sleepTime;
    }

    public int getDailyLimit() {
        return dailyLimit;
    }

    public List<TimeBlock> getCommitments() {
        return new ArrayList<>(commitments);
    }
}

// ==========================================
// TIME BLOCK CLASS
// ==========================================

class TimeBlock implements Serializable {

    private String title;
    private LocalTime start;
    private LocalTime end;

    public TimeBlock(String title, LocalTime start,
                     LocalTime end) {

       if (title == null || title.isBlank()
        || start.equals(end)) {

    throw new IllegalArgumentException("Invalid time block!");
}

        this.title = title;
        this.start = start;
        this.end = end;
    }

    public String getTitle() {
        return title;
    }

    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public boolean overlaps(LocalDateTime slotStart,
                        LocalDateTime slotEnd,
                        LocalDate scheduleDate) {

    for (int i = -1; i <= 1; i++) {

        LocalDate blockDate = scheduleDate.plusDays(i);

        LocalDateTime blockStart = blockDate.atTime(start);
        LocalDateTime blockEnd = blockDate.atTime(end);

        if (!end.isAfter(start)) {
            blockEnd = blockEnd.plusDays(1);
        }

        if (slotStart.isBefore(blockEnd)
                && slotEnd.isAfter(blockStart)) {
            return true;
        }
    }

    return false;
}
}

// ==========================================
// ABSTRACT CLASS: TASK
// ==========================================

abstract class Task implements Serializable {

    private String id;
    private String title;
    private int duration;
    private int importance;
    private int difficulty;

    private LocalDateTime deadline;

    private EnergyLevel energy;
    private TaskStatus status;

    public Task(String title, int duration,
                int importance, int difficulty,
                LocalDateTime deadline,
                EnergyLevel energy) {

        if (title == null || title.isBlank()
                || duration <= 0
                || importance < 1 || importance > 5
                || difficulty < 1 || difficulty > 5
                || deadline == null || energy == null) {
            throw new IllegalArgumentException("Invalid task details!");
        }

        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.title = title;
        this.duration = duration;
        this.importance = importance;
        this.difficulty = difficulty;
        this.deadline = deadline;
        this.energy = energy;
        this.status = TaskStatus.PENDING;
    }

    public abstract TaskCategory getCategory();

    public abstract double getCategoryWeight();

    public void complete() {
        status = TaskStatus.COMPLETED;
    }

    public void miss() {
        status = TaskStatus.MISSED;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getDuration() {
        return duration;
    }

    public int getImportance() {
        return importance;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public EnergyLevel getEnergy() {
        return energy;
    }

    public TaskStatus getStatus() {
        return status;
    }
}

// ==========================================
// INHERITANCE: STUDY TASK
// ==========================================

class StudyTask extends Task {

    public StudyTask(String title, int duration,
                     int importance, int difficulty,
                     LocalDateTime deadline,
                     EnergyLevel energy) {

        super(title, duration, importance,
              difficulty, deadline, energy);
    }

    @Override
    public TaskCategory getCategory() {
        return TaskCategory.STUDY;
    }

    @Override
    public double getCategoryWeight() {
        return 1.2;
    }
}

// ==========================================
// INHERITANCE: ASSIGNMENT TASK
// ==========================================

class AssignmentTask extends Task {

    public AssignmentTask(String title, int duration,
                          int importance, int difficulty,
                          LocalDateTime deadline,
                          EnergyLevel energy) {

        super(title, duration, importance,
              difficulty, deadline, energy);
    }

    @Override
    public TaskCategory getCategory() {
        return TaskCategory.ASSIGNMENT;
    }

    @Override
    public double getCategoryWeight() {
        return 1.5;
    }
}

// ==========================================
// INHERITANCE: PERSONAL TASK
// ==========================================

class PersonalTask extends Task {

    public PersonalTask(String title, int duration,
                        int importance, int difficulty,
                        LocalDateTime deadline,
                        EnergyLevel energy) {

        super(title, duration, importance,
              difficulty, deadline, energy);
    }

    @Override
    public TaskCategory getCategory() {
        return TaskCategory.PERSONAL;
    }

    @Override
    public double getCategoryWeight() {
        return 1.0;
    }
}

// ==========================================
// PRIORITY ENGINE
// ==========================================

class SmartPriorityEngine implements PriorityStrategy {

    @Override
    public double calculatePriority(Task task) {

        long hours = Duration.between(
            LocalDateTime.now(),
            task.getDeadline()
        ).toHours();

        double urgency;

        if (hours < 0)
            urgency = 50;
        else if (hours <= 3)
            urgency = 40;
        else if (hours <= 12)
            urgency = 30;
        else if (hours <= 24)
            urgency = 20;
        else if (hours <= 72)
            urgency = 10;
        else
            urgency = 5;

        return urgency
            + task.getImportance() * 10
            + task.getDifficulty() * 4
            + task.getCategoryWeight() * 5;
    }
}

// ==========================================
// SCHEDULE ENTRY
// ==========================================

class ScheduleEntry implements Serializable {

    private Task task;
    private LocalDateTime start;
    private LocalDateTime end;

    public ScheduleEntry(Task task, LocalDateTime start,
                         LocalDateTime end) {

        this.task = task;
        this.start = start;
        this.end = end;
    }

    public Task getTask() {
        return task;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}

// ==========================================
// INTELLIGENT SCHEDULER
// ==========================================

class IntelligentScheduler implements SchedulingStrategy {

    private PriorityStrategy priorityEngine;

    public IntelligentScheduler(PriorityStrategy engine) {
        this.priorityEngine = engine;
    }

    @Override
    public List<ScheduleEntry> generateSchedule(
        List<Task> tasks, UserProfile user, LocalDate date) {

        List<ScheduleEntry> schedule = new ArrayList<>();

        PriorityQueue<Task> queue = new PriorityQueue<>(
            (a, b) -> Double.compare(
                priorityEngine.calculatePriority(b),
                priorityEngine.calculatePriority(a)
            )
        );

        for (Task task : tasks) {
            if (task.getStatus() == TaskStatus.PENDING
                    && !task.getDeadline().isBefore(
                        LocalDateTime.of(date, user.getWakeTime()))) {
                queue.offer(task);
            }
        }

        int allocated = 0;

        while (!queue.isEmpty()) {

            Task task = queue.poll();

            if (allocated + task.getDuration()
                    > user.getDailyLimit()) {
                continue;
            }

            ScheduleEntry entry = findSlot(
                task, user, date, schedule
            );

            if (entry != null) {
                schedule.add(entry);
                allocated += task.getDuration();
            }
        }

        schedule.sort(
            Comparator.comparing(ScheduleEntry::getStart)
        );

        return schedule;
    }

    
private ScheduleEntry findSlot(
        Task task, UserProfile user,
        LocalDate date, List<ScheduleEntry> schedule) {

    
    // Calculate wake and sleep time
    LocalDateTime wakeDateTime =
            LocalDateTime.of(date, user.getWakeTime());

    LocalDateTime sleepDateTime =
            LocalDateTime.of(date, user.getSleepTime());

    if (!sleepDateTime.isAfter(wakeDateTime)) {
        sleepDateTime = sleepDateTime.plusDays(1);
    }

   
    

        for (LocalDateTime start = wakeDateTime;
             !start.isAfter(sleepDateTime);
             start = start.plusMinutes(15)) {

            LocalDateTime end =
                    start.plusMinutes(task.getDuration());

            if (end.isAfter(sleepDateTime))
                continue;

            if (task.getDeadline().isBefore(end))
                continue;

            if (date.equals(LocalDate.now())
                    && start.isBefore(LocalDateTime.now()))
                continue;

            // Check peak hours
            

            

            boolean conflict = false;

            // Check fixed commitments
            for (TimeBlock block : user.getCommitments()) {

                if (block.overlaps(start, end, date)) {
                    conflict = true;
                    break;
                }
            }

            if (conflict)
                continue;

            // Check other scheduled tasks
            for (ScheduleEntry entry : schedule) {

                if (start.isBefore(entry.getEnd())
                        && end.isAfter(entry.getStart())) {

                    conflict = true;
                    break;
                }
            }

            if (!conflict) {
                return new ScheduleEntry(task, start, end);
            }
        }
    

    return null;
}

}

// ==========================================
// STORAGE MANAGER
// ==========================================

class StorageManager {

    public static void save(String file, Object object) {

        try (ObjectOutputStream out =
            new ObjectOutputStream(new FileOutputStream(file))) {

            out.writeObject(object);

        } catch (IOException e) {
            System.out.println("Saving error: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T load(String file, T defaultValue) {

        File f = new File(file);

        if (!f.exists())
            return defaultValue;

        try (ObjectInputStream in =
            new ObjectInputStream(new FileInputStream(file))) {

            return (T) in.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Loading error: " + e.getMessage());
            return defaultValue;
        }
    }
}

// ==========================================
// ANALYTICS ENGINE
// ==========================================

class AnalyticsEngine {

    public CompletableFuture<Void> generateReport(
        List<Task> tasks) {

        return CompletableFuture.runAsync(() -> {

            long total = tasks.size();

            long completed = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .count();

            long pending = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING)
                .count();
 
            long missed = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.MISSED)
                .count();

            double score = total == 0 ? 0 :
                completed * 100.0 / total;

            System.out.println("\n========== ANALYTICS ==========");
            System.out.println("Total Tasks: " + total);
            System.out.println("Completed: " + completed);
            System.out.println("Pending: " + pending);
            System.out.println("Missed: " + missed);
            System.out.printf("Productivity Score: %.2f%%\n", score);
            System.out.println("===============================");

        });
    }
}

// ==========================================
// MAIN APPLICATION
// ==========================================

public class Main {

    static Scanner sc = new Scanner(System.in);

    static UserProfile user;

    static ArrayList<Task> tasks;

    static List<ScheduleEntry> currentSchedule =
        new ArrayList<>();

    public static void main(String[] args) {

        user = StorageManager.load("profile.dat", null);

        tasks = StorageManager.load(
            "tasks.dat", new ArrayList<Task>()
        );

        if (user == null)
            user = createProfile();
        DesktopNotifier.start();

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("         INTELLIPLAN X");
            System.out.println(" INTELLIGENT DAILY SCHEDULER");
            System.out.println("==================================");

            System.out.println("Welcome, " + user.getName());

            System.out.println("\n1. Add Task");
            System.out.println("2. Add Fixed Commitment");
            System.out.println("3. Generate Daily Schedule");
            System.out.println("4. Update Task Status");
            System.out.println("5. View All Tasks");
            System.out.println("6. Productivity Analytics");
            System.out.println("7. Reschedule Remaining Tasks");
            System.out.println("8. View Current Schedule");
            System.out.println("9. Reset Application (Clear All Data)");
            System.out.println("0. Save and Exit");

            System.out.print("\nEnter choice: ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
                continue;
            }

            try {

                switch (choice) {

                    case 1:
                        addTask();
                        break;

                    case 2:
                        addCommitment();
                        break;

                    case 3:
                        generateSchedule();
                        break;

                    case 4:
                        updateTask();
                        break;

                    case 5:
                        viewTasks();
                        break;

                    case 6:
                        new AnalyticsEngine()
                            .generateReport(tasks).join();
                        break;

                    case 7:
                        generateSchedule();
                        System.out.println(
                            "Remaining pending tasks rescheduled."
                        );
                        break;

                    case 8:
                        viewSchedule();
                        break;

                    case 9:
                         resetApplication();
                         break;

                    case 0:
                        saveData();
                        running = false;
                        System.out.println("Data saved. Goodbye!");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (DateTimeException |
                     IllegalArgumentException e) {

                System.out.println("Invalid input: " + e.getMessage());

            }
        }

        sc.close();
    }

    // CREATE PROFILE

    static UserProfile createProfile() {

        System.out.println("\nCREATE YOUR PERSONAL PROFILE");

        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Wake time (HH:mm): ");
        LocalTime wake = LocalTime.parse(sc.nextLine());

        System.out.print("Sleep time (HH:mm): ");
        LocalTime sleep = LocalTime.parse(sc.nextLine());

        System.out.print("Daily work limit (hours): ");
        int limit = Integer.parseInt(sc.nextLine());

        return new UserProfile(
            name, wake, sleep,
        limit * 60
        );
    }

    // ADD TASK

    static void addTask() {

        System.out.println("\n1. Study");
        System.out.println("2. Assignment");
        System.out.println("3. Personal");

        System.out.print("Select category: ");
        int type = Integer.parseInt(sc.nextLine());

        System.out.print("Task title: ");
        String title = sc.nextLine();

        System.out.print("Duration (minutes): ");
        int duration = Integer.parseInt(sc.nextLine());

        System.out.print("Importance (1-5): ");
        int importance = Integer.parseInt(sc.nextLine());

        System.out.print("Difficulty (1-5): ");
        int difficulty = Integer.parseInt(sc.nextLine());

        System.out.print("Deadline (yyyy-MM-ddTHH:mm): ");
        LocalDateTime deadline =
            LocalDateTime.parse(sc.nextLine());

        System.out.println("Energy: 1.LOW  2.MEDIUM  3.HIGH");
        int e = Integer.parseInt(sc.nextLine());

        if (e < 1 || e > 3)
            throw new IllegalArgumentException("Invalid energy level.");

        EnergyLevel energy = EnergyLevel.values()[e - 1];

        Task task;

        switch (type) {

            case 1:
                task = new StudyTask(
                    title, duration, importance,
                    difficulty, deadline, energy);
                break;

            case 2:
                task = new AssignmentTask(
                    title, duration, importance,
                    difficulty, deadline, energy);
                break;

            case 3:
                task = new PersonalTask(
                    title, duration, importance,
                    difficulty, deadline, energy);
                break;

            default:
                throw new IllegalArgumentException("Invalid category.");
        }

        tasks.add(task);
        TaskDAO.saveTask(task);

        System.out.println("Task added successfully!");
        System.out.println("Generated ID: " + task.getId());
    }

    // ADD FIXED COMMITMENT

    static void addCommitment() {

        System.out.print("Commitment title: ");
        String title = sc.nextLine();

        System.out.print("Start time (HH:mm): ");
        LocalTime start = LocalTime.parse(sc.nextLine());

        System.out.print("End time (HH:mm): ");
        LocalTime end = LocalTime.parse(sc.nextLine());

        user.addCommitment(
            new TimeBlock(title, start, end)
        );

        System.out.println("Commitment added successfully!");
    }

    // GENERATE SCHEDULE

    static void generateSchedule() {

        System.out.print("Schedule date (yyyy-MM-dd): ");

        LocalDate date = LocalDate.parse(sc.nextLine());

        SchedulingStrategy scheduler =
            new IntelligentScheduler(
                new SmartPriorityEngine()
            );

        currentSchedule = scheduler.generateSchedule(
            tasks, user, date
        );

        viewSchedule();
    }

    // VIEW SCHEDULE

    static void viewSchedule() {

        System.out.println("\n========== YOUR DAILY SCHEDULE ==========");

        if (currentSchedule.isEmpty()) {
            System.out.println("No schedule generated.");
            return;
        }

        for (ScheduleEntry entry : currentSchedule) {

           System.out.printf(
    "%s - %s | %s | %s%n",
    entry.getStart(),
    entry.getEnd(),
    entry.getTask().getTitle(),
    entry.getTask().getCategory()
);
        }

        System.out.println("=========================================");
    }

    // UPDATE TASK

    static void updateTask() {

        System.out.print("Enter Task ID: ");
        String id = sc.nextLine();

        Task task = tasks.stream()
            .filter(t -> t.getId().equals(id))
            .findFirst()
            .orElse(null);

        if (task == null) {
            System.out.println("Task not found.");
            return;
        }

        System.out.println("1. Completed");
        System.out.println("2. Missed");

        int choice = Integer.parseInt(sc.nextLine());

        if (choice == 1) {
            task.complete();
            TaskDAO.saveTask(task);
            System.out.println("Task completed!");
        } else if (choice == 2) {
            task.miss();
            TaskDAO.saveTask(task);
            System.out.println("Task marked missed!");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    // DISPLAY TASKS

    static void viewTasks() {

        System.out.println("\n========== ALL TASKS ==========");

        if (tasks.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }

        for (Task task : tasks) {

            System.out.println("\nID: " + task.getId());
            System.out.println("Name: " + task.getTitle());
            System.out.println("Category: " + task.getCategory());
            System.out.println("Importance: " + task.getImportance());
            System.out.println("Difficulty: " + task.getDifficulty());
            System.out.println("Deadline: " + task.getDeadline());
            System.out.println("Status: " + task.getStatus());
        }
    }

    // SAVE DATA

    static void saveData() {

        StorageManager.save("profile.dat", user);
        StorageManager.save("tasks.dat", tasks);
    }
    // RESET APPLICATION

static void resetApplication() {

    System.out.println("\nWARNING: All saved data will be deleted!");
    System.out.print("Are you sure? (yes/no): ");

    String confirmation = sc.nextLine();

    if (confirmation.equalsIgnoreCase("yes")) {

        tasks.clear();
        currentSchedule.clear();

        user = null;

        new File("profile.dat").delete();
        new File("tasks.dat").delete();

        System.out.println("\nAll data cleared!");
        System.out.println("Creating a fresh profile...");

        user = createProfile();

        saveData();

        System.out.println("\nApplication reset successfully!");

    } else {

        System.out.println("\nReset cancelled. Your data is safe.");
    }
}
}
