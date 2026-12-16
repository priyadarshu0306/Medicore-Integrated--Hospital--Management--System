package service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Stack;

/**
 * STACK (LIFO - Last In, First Out):
 * Every admin action is pushed on top of the stack. When we show "recent activities",
 * the most recent action is on top, so it is displayed first - exactly how a stack works.
 */
public class ActivityService {

    private static final Stack<String> activities = new Stack<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void log(String message) {
        activities.push(LocalDateTime.now().format(FMT) + "  " + message);   // push = add on top
    }

    public static void showRecent(int limit) {
        System.out.println("\n--- Recent Administrative Activities (latest first) ---");
        if (activities.isEmpty()) {
            System.out.println("No activities yet in this session.");
            return;
        }
        // Stack extends Vector, so we walk from the top (end of the list) downwards.
        int shown = 0;
        for (int i = activities.size() - 1; i >= 0 && shown < limit; i--, shown++) {
            System.out.println("  " + activities.get(i));
        }
        System.out.println("Top of stack (peek): " + activities.peek());
    }

    public static void clear() {
        activities.clear();
    }
}
