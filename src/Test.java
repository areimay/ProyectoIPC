import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.MapRegion;
import java.io.File;

public class Test {
    public static void main(String[] args) {
        try {
            System.out.println("Current maps: " + SportActivityApp.getInstance().getMapRegions().size());
            
            // Create a dummy file
            File dummy = new File("dummy.jpg");
            if (!dummy.exists()) {
                dummy.createNewFile();
            }
            
            MapRegion added = SportActivityApp.getInstance().addMapRegion(
                "TestMapUpload",
                dummy,
                38.0, // latMin
                39.0, // latMax
                -1.0, // lonMin
                1.0   // lonMax
            );
            
            System.out.println("addMapRegion returned: " + (added == null ? "null" : added.getName()));
            if (added != null) {
                System.out.println("Image path: " + added.getImagePath());
                System.out.println("File length: " + new File(added.getImagePath()).length());
            }
            System.out.println("Maps after add: " + SportActivityApp.getInstance().getMapRegions().size());
            
            if (added != null) {
                System.out.println("Removing the dummy map...");
                SportActivityApp.getInstance().removeMapRegion(added);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
