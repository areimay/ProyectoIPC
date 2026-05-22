import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class PrintMethods {
    public static void main(String[] args) {
        try {
            System.out.println("=== SportActivityApp Methods ===");
            for (Method m : SportActivityApp.class.getDeclaredMethods()) {
                if (Modifier.isPublic(m.getModifiers())) {
                    System.out.println(m.toString());
                }
            }
            
            System.out.println("\n=== User Methods ===");
            for (Method m : User.class.getDeclaredMethods()) {
                if (Modifier.isPublic(m.getModifiers())) {
                    System.out.println(m.toString());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
