import java.lang.reflect.*;
import java.net.URL;
import java.net.URLClassLoader;

public class Test3 {
    public static void main(String[] args) throws Exception {
        URL url = new URL("file:///c:/Users/luism/Escritorio/ProyectoIPC/ProyectoIPC/lib/IPC2026-1.0.0.jar");
        URLClassLoader loader = new URLClassLoader(new URL[]{url});
        
        Class<?> activityClass = loader.loadClass("upv.ipc.sportlib.Activity");
        System.out.println("--- Methods for Activity ---");
        for (Method m : activityClass.getDeclaredMethods()) {
            if (m.getName().toLowerCase().contains("annotation")) {
                System.out.println(m);
            }
        }
        
        Class<?> appClass = loader.loadClass("upv.ipc.sportlib.SportActivityApp");
        System.out.println("--- Methods for SportActivityApp ---");
        for (Method m : appClass.getDeclaredMethods()) {
            if (m.getName().toLowerCase().contains("annotation")) {
                System.out.println(m);
            }
        }
    }
}
