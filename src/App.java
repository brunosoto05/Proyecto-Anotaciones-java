import example.Estudiante;
import generator.DocGenerator;

public class App {

    public static void main(String[] args) {

        Class<?> clazz = Estudiante.class;

        String outputFile = clazz.getSimpleName() + ".md";

        System.out.println("Generando documentación para: " + clazz.getName());
        System.out.println("Archivo de salida: " + outputFile);

        DocGenerator generator = new DocGenerator(clazz);
        generator.generate(outputFile);
    }
}