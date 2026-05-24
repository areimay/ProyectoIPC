import java.util.zip.ZipInputStream;
import java.util.zip.ZipEntry;
import java.io.FileInputStream;

public class Test {
    public static void main(String[] args) throws Exception {
        ZipInputStream zip = new ZipInputStream(new FileInputStream("c:\\Users\\luism\\Escritorio\\ProyectoIPC\\ProyectoIPC\\lib\\IPC2026-1.0.0.jar"));
        for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
            if (!entry.isDirectory() && entry.getName().endsWith(".class") && entry.getName().contains("Annotation")) {
                System.out.println(entry.getName());
            }
        }
    }
}
