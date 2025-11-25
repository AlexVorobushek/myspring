package core.context;

import java.lang.reflect.Method;
import java.util.List;

import core.annotations.PostConstruct;
import core.lifecycle.BeanPostProcessor;
import core.lifecycle.InitializingBean;

public class BeanInitializer {
    private final List<BeanPostProcessor> postProcessors;

    public BeanInitializer(List<BeanPostProcessor> postProcessors) {
        this.postProcessors = postProcessors;
    }

    public Object initializeBean(Object bean, String beanName) {
        System.out.println("\n░░ Initializing: " + beanName);

        bean = executePreInitialization(bean, beanName);
        bean = executeInitializingBean(bean);
        bean = executePostConstruct(bean, beanName);
        bean = executePostInitialization(bean, beanName);

        return bean;
    }

    private Object executePreInitialization(Object bean, String beanName) {
        System.out.println("    [ 1] postProcessBeforeInitialization");
        for (BeanPostProcessor processor : postProcessors) {
            bean = processor.postProcessBeforeInitialization(bean, beanName);
        }
        System.out.println("    [/1]\n");
        return bean;
    }

    private Object executeInitializingBean(Object bean) {
        System.out.println("    [ 2] InitializingBean.afterPropertiesSet()");
        if (bean instanceof InitializingBean) {
            System.out.println("      Found InitializingBean");
            ((InitializingBean) bean).afterPropertiesSet();
        }
        System.out.println("    [/2]\n");
        return bean;
    }

    private Object executePostConstruct(Object bean, String beanName) {
        System.out.println("    [ 3] @PostConstruct methods");
        boolean hasPostConstruct = false;

        for (Method method : bean.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(PostConstruct.class)) {
                hasPostConstruct = true;
                System.out.println("      ✓ Found @PostConstruct: " + method.getName());
                method.setAccessible(true);
                try {
                    method.invoke(bean);
                } catch (Exception e) {
                    throw new RuntimeException("Failed @PostConstruct method on bean: " + 
                        bean.getClass().getSimpleName(), e);
                }
            }
        }

        if (!hasPostConstruct) {
            System.out.println("      (no @PostConstruct methods)");
        }
        System.out.println("    [/3]\n");
        return bean;
    }

    private Object executePostInitialization(Object bean, String beanName) {
        System.out.println("    [ 4] postProcessAfterInitialization (AOP)");
        for (BeanPostProcessor processor : postProcessors) {
            bean = processor.postProcessAfterInitialization(bean, beanName);
        }
        System.out.println("    [/4]\n");
        return bean;
    }
}
