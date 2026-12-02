import java.util.ArrayList;
import java.util.Scanner;
import java.util.Arrays;
import java.io.File;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ArrayList<PracticeTask> tasks = new ArrayList<>();

    public static void main(String[] args) {

        initializeTasks();

        while (true) {
            System.out.println("\n====================================");
            System.out.println("      MUSIC PRACTICE ASSISTANT");
            System.out.println("====================================");
            System.out.println("1. View practice tasks");
            System.out.println("2. Add practice task");
            System.out.println("3. Generate practice schedule");
            System.out.println("4. Compare scheduling algorithms");
            System.out.println("5. Analyze MIDI performance");
            System.out.println("6. View MIDI files");
            System.out.println("0. Exit");

            int choice = readInteger("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        displayTasks();
                        break;
                    case 2:
                        addTask();
                        break;
                    case 3:
                        generateSchedule(false);
                        break;
                    case 4:
                        generateSchedule(true);
                        break;
                    case 5:
                        analyzePerformance();
                        break;
                    case 6:
                        displayMIDIFiles(getMIDIFiles());
                        break;
                    case 0:
                        System.out.println("Thank you for using the application!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void initializeTasks() {
        tasks.add(new PracticeTask("Scales", 10, 8));
        tasks.add(new PracticeTask("Arpeggios", 15, 10));
        tasks.add(new PracticeTask("Sight-reading", 20, 14));
        tasks.add(new PracticeTask("Difficult passage", 30, 20));
        tasks.add(new PracticeTask("Rhythm exercises", 10, 7));
        tasks.add(new PracticeTask("Repertoire practice", 25, 16));
        tasks.add(new PracticeTask("Technical exercises", 15, 9));
        tasks.add(new PracticeTask("Musical interpretation", 20, 13));
    }

    private static int readInteger(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static void displayTasks() {
        System.out.println("\nAVAILABLE PRACTICE TASKS");
        System.out.printf("%-5s %-25s %-10s %-8s %-8s%n",
                "No.", "Task", "Minutes", "Value", "Priority");

        for (int i = 0; i < tasks.size(); i++) {
            PracticeTask task = tasks.get(i);

            System.out.printf("%-5d %-25s %-10d %-8d %-8.2f%n",
                    i + 1, task.name, task.duration,
                    task.value, task.getPriority());
        }
    }

    private static void addTask() {
        System.out.print("Enter task name: ");
        String name = scanner.nextLine().trim();

        int duration = readInteger("Enter duration in minutes: ");
        int value = readInteger("Enter practice value: ");

        tasks.add(new PracticeTask(name, duration, value));
        System.out.println("Practice task added successfully.");
    }

    private static void generateSchedule(boolean compare) {
        int time = readInteger("Enter available practice time: ");

        if (time <= 0) {
            System.out.println("Practice time must be positive.");
            return;
        }

        int algorithm = 0;

        if (!compare) {
            System.out.println("1. Greedy - prioritizes value per minute");
            System.out.println("2. Dynamic Programming - maximizes total value");
            algorithm = readInteger("Choose an algorithm: ");

            if (algorithm != 1 && algorithm != 2) {
                System.out.println("Invalid algorithm.");
                return;
            }
        }

        if (compare || algorithm == 1) {
            GreedyScheduler greedy = new GreedyScheduler();

            for (PracticeTask task : tasks)
                greedy.addTask(task);

            System.out.println("\nGREEDY SCHEDULE");
            greedy.createSchedule(time);
        }

        if (compare || algorithm == 2) {
            DynamicProgrammingScheduler dp =
                    new DynamicProgrammingScheduler();

            for (PracticeTask task : tasks)
                dp.addTask(task);

            System.out.println("\nDYNAMIC PROGRAMMING SCHEDULE");
            dp.createSchedule(time);
        }
    }

    private static File[] getMIDIFiles() {
        File directory = new File("midi");

        File[] files = directory.listFiles(file ->
                file.isFile() &&
                (file.getName().toLowerCase().endsWith(".mid") ||
                 file.getName().toLowerCase().endsWith(".midi")));

        if (files == null)
            return new File[0];

        Arrays.sort(files, (a, b) ->
                a.getName().compareToIgnoreCase(b.getName()));

        return files;
    }

    private static void displayMIDIFiles(File[] files) {
        System.out.println("\nAVAILABLE MIDI FILES");

        if (files.length == 0) {
            System.out.println("No MIDI files found.");
            return;
        }

        for (int i = 0; i < files.length; i++)
            System.out.println((i + 1) + ". " + files[i].getName());
    }

    private static void analyzePerformance() throws Exception {
        File[] files = getMIDIFiles();
        displayMIDIFiles(files);

        if (files.length == 0)
            return;

        int reference = readInteger("Select reference file: ");
        int performance = readInteger("Select performance file: ");

        if (reference < 1 || reference > files.length ||
                performance < 1 || performance > files.length) {
            System.out.println("Invalid file selection.");
            return;
        }

        PerformanceAnalyzer analyzer = new PerformanceAnalyzer(
                files[reference - 1].getPath(),
                files[performance - 1].getPath());

        analyzer.analyzePerformance();
    }
}
