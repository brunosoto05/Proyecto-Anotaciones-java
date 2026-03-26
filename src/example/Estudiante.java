package example;

import annotations.ClassInfo;
import annotations.ConstructorInfo;
import annotations.FieldInfo;
import annotations.Getter;
import annotations.MethodInfo;
import annotations.Param;
import annotations.Setter;

@ClassInfo(
    name        = "Estudiante",
    author      = "Juan Pérez",
    description = "Representa a un estudiante universitario con sus datos académicos y personales.",
    version     = "2.1",
    isSubclass  = true,
    superclassName = "Persona"
)
public class Estudiante extends Persona {

    @FieldInfo(description = "Identificador único del estudiante en el sistema universitario.")
    private int id;

    @FieldInfo(description = "Nombre completo del estudiante.")
    private String nombre;

    @FieldInfo(description = "Carrera universitaria en la que está inscrito el estudiante.")
    private String carrera;

    @FieldInfo(description = "Promedio académico del estudiante en escala de 0 a 100.")
    private double promedio;

    @FieldInfo(description = "Número de créditos acumulados por el estudiante.")
    private int creditos;

    private boolean activo;

    @ConstructorInfo(
        description = "Constructor por defecto. Crea un estudiante con valores vacíos."
    )
    public Estudiante() {
        this.id       = 0;
        this.nombre   = "";
        this.carrera  = "";
        this.promedio = 0.0;
        this.creditos = 0;
    }

    @ConstructorInfo(
        description = "Constructor completo. Inicializa todos los atributos del estudiante."
    )
    public Estudiante(
        @Param(name = "id",       description = "Identificador único del estudiante.")       int id,
        @Param(name = "nombre",   description = "Nombre completo del estudiante.")           String nombre,
        @Param(name = "carrera",  description = "Carrera universitaria del estudiante.")     String carrera,
        @Param(name = "promedio", description = "Promedio académico inicial.")               double promedio,
        @Param(name = "creditos", description = "Créditos acumulados al momento del registro.") int creditos
    ) {
        this.id       = id;
        this.nombre   = nombre;
        this.carrera  = carrera;
        this.promedio = promedio;
        this.creditos = creditos;
    }

    @MethodInfo(
        description       = "Obtiene el identificador único del estudiante.",
        returnDescription = "El id del estudiante como entero."
    )
    @Getter(fieldName = "id")
    public int getId() {
        return id;
    }

    @MethodInfo(
        description       = "Obtiene el nombre completo del estudiante.",
        returnDescription = "El nombre del estudiante como String."
    )
    @Getter(fieldName = "nombre")
    public String getNombre() {
        return nombre;
    }

    @MethodInfo(
        description       = "Obtiene la carrera universitaria del estudiante.",
        returnDescription = "La carrera del estudiante como String."
    )
    @Getter(fieldName = "carrera")
    public String getCarrera() {
        return carrera;
    }

    @MethodInfo(
        description       = "Obtiene el promedio académico del estudiante.",
        returnDescription = "El promedio como double en escala de 0 a 100."
    )
    @Getter(fieldName = "promedio")
    public double getPromedio() {
        return promedio;
    }

    @MethodInfo(
        description       = "Obtiene los créditos acumulados del estudiante.",
        returnDescription = "El número de créditos como entero."
    )
    @Getter(fieldName = "creditos")
    public int getCreditos() {
        return creditos;
    }

    @MethodInfo(
        description = "Actualiza el nombre del estudiante."
    )
    @Setter(fieldName = "nombre")
    public void setNombre(
        @Param(name = "nombre", description = "Nuevo nombre completo del estudiante.") String nombre
    ) {
        this.nombre = nombre;
    }

    @MethodInfo(
        description = "Actualiza la carrera del estudiante."
    )
    @Setter(fieldName = "carrera")
    public void setCarrera(
        @Param(name = "carrera", description = "Nueva carrera universitaria del estudiante.") String carrera
    ) {
        this.carrera = carrera;
    }

    @MethodInfo(
        description = "Actualiza el promedio académico del estudiante."
    )
    @Setter(fieldName = "promedio")
    public void setPromedio(
        @Param(name = "promedio", description = "Nuevo valor del promedio (0 a 100).") double promedio
    ) {
        this.promedio = promedio;
    }

    @MethodInfo(
        description = "Actualiza los créditos acumulados del estudiante."
    )
    @Setter(fieldName = "creditos")
    public void setCreditos(
        @Param(name = "creditos", description = "Nuevo número de créditos acumulados.") int creditos
    ) {
        this.creditos = creditos;
    }

    @MethodInfo(
        description       = "Determina si el estudiante está en buen estado académico (promedio >= 70).",
        returnDescription = "true si el promedio es mayor o igual a 70, false en caso contrario."
    )
    public boolean estaAprobado() {
        return this.promedio >= 70.0;
    }

    @MethodInfo(
        description       = "Calcula el nivel académico del estudiante según sus créditos acumulados.",
        returnDescription = "String con el nivel: 'Primer año', 'Segundo año', 'Tercer año', 'Cuarto año o más'."
    )
    public String calcularNivel() {
        if (creditos < 30)       return "Primer año";
        else if (creditos < 60)  return "Segundo año";
        else if (creditos < 90)  return "Tercer año";
        else                     return "Cuarto año o más";
    }

    @MethodInfo(
        description       = "Agrega créditos al total acumulado del estudiante.",
        returnDescription = "El nuevo total de créditos después de la suma."
    )
    public int agregarCreditos(
        @Param(name = "nuevosCreditos", description = "Cantidad de créditos a agregar al total actual.") int nuevosCreditos
    ) {
        this.creditos += nuevosCreditos;
        return this.creditos;
    }

    @MethodInfo(
        description       = "Devuelve una representación en texto del estudiante con todos sus datos.",
        returnDescription = "String con el formato: 'Estudiante{id, nombre, carrera, promedio, creditos}'.",
        isOverridden      = true,
        overriddenFrom    = "Object"
    )
    @Override
    public String toString() {
        return "Estudiante{" + "id=" + id + ", nombre='" + nombre + '\'' + ", carrera='" + carrera + '\'' + ", promedio=" + promedio + ", creditos=" + creditos + '}';
    }

    @MethodInfo(
        description       = "Presenta al estudiante en formato legible. Sobreescribe el método de Persona.",
        returnDescription = "void",
        isOverridden      = true,
        overriddenFrom    = "Persona"
    )
    @Override
    public void presentarse() {
        System.out.println("Hola, soy " + nombre + " y estudio " + carrera + ".");
    }
}