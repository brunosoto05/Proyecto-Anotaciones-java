package annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface MethodInfo {

    String description();
    String[] params() default {};
    String returnDescription() default "void";
    boolean isGetter() default false;
    boolean isSetter() default false;
    String fieldName() default "";
    boolean isOverridden() default false;
    String overriddenFrom() default "";
}