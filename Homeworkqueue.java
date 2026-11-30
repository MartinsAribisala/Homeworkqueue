
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * Smart Homework Queue program.
 * Organizes homework assignments based on due dates and grade weight.
 */
public class Homeworkqueue {

    private PriorityQueue<Assignment> assignments;
    private ArrayList<Assignment> completedAssignments;
    private Scanner scanner;

    private final DateTimeFormatter dateFormat =
        DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /**
     * Starts the Smart Homework Queue application.
     */
    public static void main(String[] args) {
        Homeworkqueue planner = new Homeworkqueue();
        planner.run();
    }

    // ========== HELPER METHODS ==========

    /**
     * Searches the active queue for an assignment with the given name.
     * Returns the assignment if found, or null if it does not exist.
     */
    private Assignment findAssignment(String name) {
        for (Assignment assignment : assignments) {
            if (assignment.getName().equalsIgnoreCase(name)) {
                return assignment;
            }
        }

        return null;
    }

    /**
     * Requests a due date in DD-MM-YYYY format.
     * Repeats until the user enters a valid date.
     */
    private LocalDate getDueDate() {
        while (true) {
            try {
                System.out.print("Enter due date (DD-MM-YYYY): ");
                return LocalDate.parse(scanner.nextLine(), dateFormat);
            } catch (Exception e) {
                System.out.println("Invalid date. Use DD-MM-YYYY.");
            }
        }
    }

    /**
     * Requests a grade weight and only accepts values between 0 and 100.
     */
    private double getGradeWeight() {
        while (true) {
            try {
                System.out.print("Enter grade weight (0-100): ");
                double weight = Double.parseDouble(scanner.nextLine());

                if (weight >= 0 && weight <= 100) {
                    return weight;
                }

                System.out.println("Enter a percentage between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // ========== CONSTRUCTOR ==========

    /**
     * Creates the planner and initializes its data structures.
     */
    public Homeworkqueue() {
        Comparator<Assignment> priorityComparator =
            Comparator.comparingDouble(Assignment::getPriority)
                .reversed()
                .thenComparing(Assignment::getDueDate);

        assignments = new PriorityQueue<>(priorityComparator);
        completedAssignments = new ArrayList<>();
        scanner = new Scanner(System.in);
    }

    // ========== MENU ==========

    /**
     * Displays the menu and runs the program until the user exits.
     */
    public void run() {
        boolean running = true;

        while (running) {
            System.out.println("\n================================");
            System.out.println("       SMART HOMEWORK QUEUE");
            System.out.println("================================");
            System.out.println("1. Add Assignment");
            System.out.println("2. View Assignments");
            System.out.println("3. Remove Assignment");
            System.out.println("4. Update Assignment");
            System.out.println("5. Mark Assignment Completed");
            System.out.println("6. View Completed Assignments");
            System.out.println("7. Exit");
            System.out.println("================================");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addAssignment();
                    break;
                case "2":
                    viewAssignments();
                    break;
                case "3":
                    removeAssignment();
                    break;
                case "4":
                    updateAssignment();
                    break;
                case "5":
                    markCompleted();
                    break;
                case "6":
                    viewCompletedAssignments();
                    break;
                case "7":
                    running = false;
                    System.out.println("Thank you for using Smart Homework Queue!");
                    break;
                default:
                    System.out.println("Invalid choice. Please choose 1-7.");
            }
        }

        scanner.close();
    }

    // ========== 1. ADD ASSIGNMENT ==========

    /**
     * Gets assignment information and adds a new assignment to the queue.
     */
    public void addAssignment() {
        System.out.print("Enter assignment name: ");
        String name = scanner.nextLine();

        if (name.trim().isEmpty()) {
            System.out.println("Assignment name cannot be empty.");
            return;
        }

        LocalDate dueDate = getDueDate();
        double gradeWeight = getGradeWeight();

        Assignment assignment = new Assignment(name, dueDate, gradeWeight);
        assignments.add(assignment);

        System.out.println("Assignment added successfully!");
    }

    // ========== 2. VIEW ASSIGNMENTS ==========

    /**
     * Displays active assignments in priority order without changing the queue.
     */
    public void viewAssignments() {
        if (assignments.isEmpty()) {
            System.out.println("No active assignments found.");
            return;
        }

        PriorityQueue<Assignment> sortedAssignments =
            new PriorityQueue<>(assignments);

        System.out.println("\n========== ACTIVE ASSIGNMENTS ==========");

        while (!sortedAssignments.isEmpty()) {
            Assignment current = sortedAssignments.poll();

            System.out.println("\nAssignment: " + current.getName());
            System.out.println("Due Date: " +
                current.getDueDate().format(dateFormat));
            System.out.println("Grade Weight: " +
                current.getGradeWeight() + "%");
            System.out.println("Priority Score: " +
                String.format("%.2f", current.getPriority()));
            System.out.println("Priority Level: " +
                current.getPriorityLevel());
            System.out.println("----------------------------------------");
        }
    }

    // ========== 3. REMOVE ASSIGNMENT ==========

    /**
     * Finds an assignment by name and removes it from the active queue.
     */
    public void removeAssignment() {
        System.out.print("Enter assignment name to remove: ");
        String name = scanner.nextLine();

        boolean removed = assignments.removeIf(
            assignment -> assignment.getName().equalsIgnoreCase(name)
        );

        if (removed) {
            System.out.println("Assignment removed successfully!");
        } else {
            System.out.println("Assignment not found.");
        }
    }

    // ========== 4. UPDATE ASSIGNMENT ==========

    /**
     * Finds an assignment and allows the user to update its date or grade weight.
     */
    public void updateAssignment() {
        System.out.print("Enter assignment name to update: ");
        String name = scanner.nextLine();

        Assignment found = findAssignment(name);

        if (found == null) {
            System.out.println("Assignment not found.");
            return;
        }

        assignments.remove(found);

        System.out.println("1. Update Due Date");
        System.out.println("2. Update Grade Weight");
        System.out.print("Choose what to update: ");

        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            found.setDueDate(getDueDate());
            System.out.println("Due date updated!");
        } else if (choice.equals("2")) {
            found.setGradeWeight(getGradeWeight());
            System.out.println("Grade weight updated!");
        } else {
            System.out.println("Invalid choice. No changes made.");
        }

        assignments.add(found);
    }

    // ========== 5. MARK ASSIGNMENT COMPLETED ==========

    /**
     * Moves an active assignment into the completed assignments list.
     */
    public void markCompleted() {
        if (assignments.isEmpty()) {
            System.out.println("No active assignments to complete.");
            return;
        }

        System.out.print("Enter assignment name to mark completed: ");
        String name = scanner.nextLine();

        Assignment found = findAssignment(name);

        if (found != null) {
            assignments.remove(found);
            completedAssignments.add(found);
            System.out.println("Assignment marked as completed!");
        } else {
            System.out.println("Assignment not found.");
        }
    }

    // ========== 6. VIEW COMPLETED ASSIGNMENTS ==========

    /**
     * Displays all assignments that have been marked as completed.
     */
    public void viewCompletedAssignments() {
        if (completedAssignments.isEmpty()) {
            System.out.println("No completed assignments found.");
            return;
        }

        System.out.println("\n========== COMPLETED ASSIGNMENTS ==========");

        for (Assignment assignment : completedAssignments) {
            System.out.println("\nAssignment: " + assignment.getName());
            System.out.println("Due Date: " +
                assignment.getDueDate().format(dateFormat));
            System.out.println("Grade Weight: " +
                assignment.getGradeWeight() + "%");
            System.out.println("Status: Completed");
            System.out.println("-------------------------------------------");
        }
    }

    // ========== ASSIGNMENT CLASS ==========

    /**
     * Represents one homework assignment.
     * Stores the assignment name, due date, and grade weight.
     */
    private class Assignment {
        private String name;
        private LocalDate dueDate;
        private double gradeWeight;

        /**
         * Creates a new assignment with its name, due date, and grade weight.
         */
        public Assignment(String name, LocalDate dueDate, double gradeWeight) {
            this.name = name;
            this.dueDate = dueDate;
            this.gradeWeight = gradeWeight;
        }

        /**
         * Returns the assignment's name.
         */
        public String getName() {
            return name;
        }

        /**
         * Returns the assignment's due date.
         */
        public LocalDate getDueDate() {
            return dueDate;
        }

        /**
         * Returns the assignment's grade weight.
         */
        public double getGradeWeight() {
            return gradeWeight;
        }

        /**
         * Changes the assignment's due date.
         */
        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        /**
         * Changes the assignment's grade weight.
         */
        public void setGradeWeight(double gradeWeight) {
            this.gradeWeight = gradeWeight;
        }

        /**
         * Calculates priority based on grade weight and days until due.
         * A higher score means the assignment should be completed sooner.
         */
        public double getPriority() {
            long daysUntilDue = ChronoUnit.DAYS.between(
                LocalDate.now(), dueDate
            );

            return gradeWeight / Math.max(1, daysUntilDue);
        }

        /**
         * Returns a High, Medium, or Low priority label.
         */
        public String getPriorityLevel() {
            double priority = getPriority();

            if (priority >= 5) {
                return "High";
            } else if (priority >= 2) {
                return "Medium";
            } else {
                return "Low";
            }
        }
    }
}
