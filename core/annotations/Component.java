package core.annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;

@Target(ElementType.TYPE)              // плохо понимаю, зачем
@Retention(RetentionPolicy.RUNTIME)    // плохо понимаю, зачем
public @interface Component {
    String value() default "";  // имя бина в контексте spring
}
