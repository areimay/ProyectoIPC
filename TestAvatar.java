import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;
import java.io.File;

public class TestAvatar {
    public static void main(String[] args) throws Exception {
        SportActivityApp app = SportActivityApp.getInstance();
        boolean ok = app.login("a", "Tester_123!");
        if (!ok) {
            System.out.println("Login failed");
            return;
        }
        User u = app.getCurrentUser();
        System.out.println("Current avatar path: " + u.getAvatarPath());
        
        // try to update it
        try {
            app.updateCurrentUser(u.getEmail(), u.getPassword(), u.getBirthDate(), "dummy_path.png");
            System.out.println("Update success. New path: " + app.getCurrentUser().getAvatarPath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
