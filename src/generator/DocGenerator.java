package generator;

import annotations.ClassInfo;
import annotations.ConstructorInfo;
import annotations.FieldInfo;
import annotations.Getter;
import annotations.MethodInfo;
import annotations.Param;
import annotations.Setter;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

public class DocGenerator {

    private final Class<?> clazz;

    public DocGenerator(Class<?> clazz) {
        this.clazz = clazz;
    }

    public void generate(String outputPath) {
        StringBuilder md = new StringBuilder();
        buildClassSection(md);
        buildIndexSection(md);
        buildFieldsSection(md);
        buildConstructorsSection(md);
        buildMethodsSection(md);
        writeFile(outputPath, md.toString());
        System.out.println("Documentación generada en: " + outputPath);
    }

    private void buildClassSection(StringBuilder md) {
        ClassInfo info = clazz.getAnnotation(ClassInfo.class);

        md.append("# ").append(clazz.getSimpleName()).append("\n\n");

        if (info == null) {
            md.append("> Esta clase no tiene la anotación `@ClassInfo`.\n\n");
            return;
        }

        md.append("## Información general\n\n");
        md.append("| Campo | Valor |\n");
        md.append("|-------|-------|\n");
        md.append("| **Nombre** | `").append(info.name()).append("` |\n");
        md.append("| **Autor** | ").append(info.author()).append(" |\n");
        md.append("| **Versión** | `").append(info.version()).append("` |\n");
        md.append("| **Descripción** | ").append(info.description()).append(" |\n");
        md.append("| **Ruta** | `").append(clazz.getName().replace('.', '/')).append(".java` |\n");

        if (info.isSubclass()) {
            md.append("| **Subclase de** | `").append(info.superclassName()).append("` |\n");
        }

        md.append("\n");
    }

    private void buildIndexSection(StringBuilder md) {
        md.append("## Índice\n\n");

        List<Field> annotatedFields = getAnnotatedFields();
        if (!annotatedFields.isEmpty()) {
            md.append("### Atributos\n\n");
            for (Field f : annotatedFields) {
                md.append("- [`").append(f.getName()).append("`](#")
                  .append(f.getName().toLowerCase()).append(")\n");
            }
            md.append("\n");
        }

        List<Constructor<?>> annotatedCtors = getAnnotatedConstructors();
        if (!annotatedCtors.isEmpty()) {
            md.append("### Constructores\n\n");
            for (Constructor<?> c : annotatedCtors) {
                String label = buildConstructorLabel(c);
                md.append("- [`").append(label).append("`](#")
                  .append(toAnchor(label)).append(")\n");
            }
            md.append("\n");
        }

        List<Method> annotatedMethods = getAnnotatedMethods();
        if (!annotatedMethods.isEmpty()) {
            md.append("### Métodos\n\n");
            for (Method m : annotatedMethods) {
                md.append("- [`").append(m.getName()).append("`](#")
                  .append(m.getName().toLowerCase()).append(")\n");
            }
            md.append("\n");
        }
    }

    private void buildFieldsSection(StringBuilder md) {
        List<Field> fields = getAnnotatedFields();
        if (fields.isEmpty()) return;

        md.append("---\n\n## Atributos\n\n");

        for (Field field : fields) {
            FieldInfo info = field.getAnnotation(FieldInfo.class);

            md.append("### `").append(field.getName()).append("`\n\n");
            md.append("`").append(field.getName()).append(": ")
              .append(field.getType().getSimpleName()).append("`\n\n");

            md.append("| Propiedad | Valor |\n");
            md.append("|-----------|-------|\n");
            md.append("| **Tipo** | `").append(field.getType().getSimpleName()).append("` |\n");
            md.append("| **Modificadores** | `").append(getModifiers(field.getModifiers())).append("` |\n");
            md.append("| **Descripción** | ").append(info.description()).append(" |\n");

            md.append("\n");
        }
    }

    private void buildConstructorsSection(StringBuilder md) {
        List<Constructor<?>> ctors = getAnnotatedConstructors();
        if (ctors.isEmpty()) return;

        md.append("---\n\n## Constructores\n\n");

        for (Constructor<?> ctor : ctors) {
            ConstructorInfo info = ctor.getAnnotation(ConstructorInfo.class);

            String label = buildConstructorLabel(ctor);
            md.append("### `").append(label).append("`\n\n");
            md.append("> Constructor de la clase `").append(clazz.getSimpleName()).append("`\n\n");
            md.append("**Descripción:** ").append(info.description()).append("\n\n");
            md.append("**Modificadores:** `").append(getModifiers(ctor.getModifiers())).append("`\n\n");

            // Leer @Param de cada parámetro del constructor
            buildParamsTableFromReflection(md, ctor.getParameters());

            md.append("\n");
        }
    }

    private void buildMethodsSection(StringBuilder md) {
        List<Method> methods = getAnnotatedMethods();
        if (methods.isEmpty()) return;

        md.append("---\n\n## Métodos\n\n");

        for (Method method : methods) {
            MethodInfo info = method.getAnnotation(MethodInfo.class);
            Getter getter   = method.getAnnotation(Getter.class);
            Setter setter   = method.getAnnotation(Setter.class);

            md.append("### `").append(method.getName()).append("`\n\n");
            md.append("`").append(buildMethodSignature(method)).append("`\n\n");

            // Mostrar si es getter (@Getter independiente)
            if (getter != null) {
                md.append("> Getter del atributo `").append(getter.fieldName()).append("`\n\n");
            }
            // Mostrar si es setter (@Setter independiente)
            if (setter != null) {
                md.append("> Setter del atributo `").append(setter.fieldName()).append("`\n\n");
            }
            if (info.isOverridden()) {
                md.append("> Sobreescribe método de `").append(info.overriddenFrom()).append("`\n\n");
            }

            md.append("| Propiedad | Valor |\n");
            md.append("|-----------|-------|\n");
            md.append("| **Descripción** | ").append(info.description()).append(" |\n");
            md.append("| **Tipo de retorno** | `").append(method.getReturnType().getSimpleName()).append("` |\n");
            md.append("| **Retorna** | ").append(info.returnDescription()).append(" |\n");
            md.append("| **Modificadores** | `").append(getModifiers(method.getModifiers())).append("` |\n");

            md.append("\n");

            // Leer @Param de cada parámetro del método
            buildParamsTableFromReflection(md, method.getParameters());

            md.append("\n");
        }
    }

    // Lee @Param de cada Parameter usando reflexión
    private void buildParamsTableFromReflection(StringBuilder md, Parameter[] parameters) {
        if (parameters.length == 0) return;

        md.append("**Parámetros:**\n\n");
        md.append("| # | Nombre | Tipo | Descripción |\n");
        md.append("|---|--------|------|-------------|\n");

        for (int i = 0; i < parameters.length; i++) {
            Parameter param = parameters[i];
            Param annotation = param.getAnnotation(Param.class);

            String name = annotation != null ? annotation.name() : param.getName();
            String desc = annotation != null ? annotation.description() : "";

            md.append("| ").append(i + 1)
              .append(" | `").append(name).append("`")
              .append(" | `").append(param.getType().getSimpleName()).append("`")
              .append(" | ").append(desc)
              .append(" |\n");
        }
        md.append("\n");
    }

    private List<Field> getAnnotatedFields() {
        List<Field> result = new ArrayList<>();
        for (Field f : clazz.getDeclaredFields()) {
            if (f.isAnnotationPresent(FieldInfo.class)) result.add(f);
        }
        return result;
    }

    private List<Constructor<?>> getAnnotatedConstructors() {
        List<Constructor<?>> result = new ArrayList<>();
        for (Constructor<?> c : clazz.getDeclaredConstructors()) {
            if (c.isAnnotationPresent(ConstructorInfo.class)) result.add(c);
        }
        return result;
    }

    private List<Method> getAnnotatedMethods() {
        List<Method> result = new ArrayList<>();
        for (Method m : clazz.getDeclaredMethods()) {
            if (m.isAnnotationPresent(MethodInfo.class)) result.add(m);
        }
        return result;
    }

    private String buildMethodSignature(Method m) {
        StringBuilder sig = new StringBuilder();
        sig.append(getModifiers(m.getModifiers())).append(" ");
        sig.append(m.getReturnType().getSimpleName()).append(" ");
        sig.append(m.getName()).append("(");
        Class<?>[] params = m.getParameterTypes();
        for (int i = 0; i < params.length; i++) {
            sig.append(params[i].getSimpleName());
            if (i < params.length - 1) sig.append(", ");
        }
        sig.append(")");
        return sig.toString();
    }

    private String buildConstructorLabel(Constructor<?> c) {
        StringBuilder label = new StringBuilder();
        label.append(clazz.getSimpleName()).append("(");
        Class<?>[] params = c.getParameterTypes();
        for (int i = 0; i < params.length; i++) {
            label.append(params[i].getSimpleName());
            if (i < params.length - 1) label.append(", ");
        }
        label.append(")");
        return label.toString();
    }

    private String getModifiers(int mod) {
        return Modifier.toString(mod).isEmpty() ? "package-private" : Modifier.toString(mod);
    }

    private String toAnchor(String text) {
        return text.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim().replace(' ', '-');
    }

    private void writeFile(String path, String content) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.print(content);
        } catch (IOException e) {
            System.err.println("Error al escribir el archivo: " + e.getMessage());
        }
    }
}