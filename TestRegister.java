import upv.ipc.sportlib.SportActivityApp;
import java.time.LocalDate;

public class TestRegister {
    public static void main(String[] args) {
        try {
            SportActivityApp app = SportActivityApp.getInstance();
            boolean success = app.registerUser("a", "a@a.com", "a", LocalDate.of(2000,1,1), (String)null);
            System.out.println("Registration success: " + success);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
