import upv.ipc.sportlib.*;
import java.time.LocalDate;
public class Test {
    public static void main(String[] args) {
        try {
            boolean reg = SportActivityApp.getInstance().registerUser("testuser1", "test@domain.com", "Test_123!", LocalDate.of(2000, 1, 1), (String)null);
            System.out.println("Registered: " + reg);
            boolean login = SportActivityApp.getInstance().login("testuser1", "Test_123!");
            System.out.println("Login: " + login);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
