import java.lang.reflect.*;
import java.net.URL;
import java.net.URLClassLoader;

public class Test2 {
    public static void main(String[] args) throws Exception {
        URL url = new URL("file:///c:/Users/luism/Escritorio/ProyectoIPC/ProyectoIPC/lib/IPC2026-1.0.0.jar");
        URLClassLoader loader = new URLClassLoader(new URL[]{url});
        
        Class<?> annotClass = loader.loadClass("upv.ipc.sportlib.Annotation");
        System.out.println("--- Constructors for Annotation ---");
        for (Constructor<?> c : annotClass.getConstructors()) {
            System.out.println(c);
        }
        System.out.println("--- Methods for Annotation ---");
        for (Method m : annotClass.getDeclaredMethods()) {
            System.out.println(m);
        }
        
        Class<?> typeClass = loader.loadClass("upv.ipc.sportlib.AnnotationType");
        System.out.println("--- Enum constants for AnnotationType ---");
        Object[] enumConstants = typeClass.getEnumConstants();
        if (enumConstants != null) {
            for (Object obj : enumConstants) {
                System.out.println(obj);
            }
        }
    }
}
