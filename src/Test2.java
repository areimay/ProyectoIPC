import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.MapRegion;
import java.io.File;

public class Test2 {
    public static void main(String[] args) {
        try {
            File dummy = new File("dummy.jpg");
            if (!dummy.exists()) {
                dummy.createNewFile();
            }
            
            System.out.println("Test 1: Valid coordinates");
            MapRegion m1 = SportActivityApp.getInstance().addMapRegion("M1", dummy, 1.0, 2.0, 1.0, 2.0);
            System.out.println("M1 added: " + (m1 != null));
            
            System.out.println("Test 2: Duplicate name");
            MapRegion m2 = SportActivityApp.getInstance().addMapRegion("M1", dummy, 3.0, 4.0, 3.0, 4.0);
            System.out.println("M2 added (duplicate): " + (m2 != null));
            
            System.out.println("Test 3: South > North");
            MapRegion m3 = SportActivityApp.getInstance().addMapRegion("M3", dummy, 4.0, 3.0, 5.0, 6.0);
            System.out.println("M3 added (South > North): " + (m3 != null));
            
            System.out.println("Test 4: West > East");
            MapRegion m4 = SportActivityApp.getInstance().addMapRegion("M4", dummy, 5.0, 6.0, 8.0, 7.0);
            System.out.println("M4 added (West > East): " + (m4 != null));
            
            if (m1 != null) SportActivityApp.getInstance().removeMapRegion(m1);
        } catch (Exception e) {
            System.out.println("Exception caught!");
            e.printStackTrace();
        }
    }
}
