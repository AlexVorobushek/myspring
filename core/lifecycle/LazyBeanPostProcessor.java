package core.lifecycle;

import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentHashMap;

import core.annotations.Lazy;

/**
 * BeanPostProcessor для ленивой инициализации.
 * 
 * Если бин помечен @Lazy, то его InitializingBean.afterPropertiesSet()
 * будет вызван только при первом обращении к методу, а не при создании бина.
 */
public class LazyBeanPostProcessor implements BeanPostProcessor {

    // Отслеживаем какие бины уже инициализированы
    private final ConcurrentHashMap<String, Boolean> initializedBeans = new ConcurrentHashMap<>();

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        // Проверяем есть ли аннотация @Lazy
        if (!bean.getClass().isAnnotationPresent(Lazy.class)) {
            return bean;
        }

        // Проверяем есть ли интерфейсы (JDK Proxy требует интерфейсы)
        Class<?>[] interfaces = bean.getClass().getInterfaces();
        if (interfaces.length == 0) {
            System.out.println("[LazyBeanPostProcessor] ⚠️  " + beanName + 
                " has @Lazy but no interfaces - proxy cannot be created");
            return bean;
        }

        // Создаем ленивый прокси
        System.out.println("[LazyBeanPostProcessor] ✓ Creating lazy proxy for: " + beanName);

        return Proxy.newProxyInstance(
            bean.getClass().getClassLoader(),
            interfaces,
            (proxy, method, args) -> {
                // При первом вызове инициализируем
                if (!initializedBeans.containsKey(beanName)) {
                    System.out.println("[LazyBeanPostProcessor] ★ LAZY INIT: First call to " + 
                        method.getName() + " - initializing " + beanName);
                    
                    // Вызываем afterPropertiesSet если есть
                    if (bean instanceof InitializingBean) {
                        ((InitializingBean) bean).afterPropertiesSet();
                    }
                    
                    // Отмечаем что инициализировали
                    initializedBeans.put(beanName, true);
                }

                // Вызываем реальный метод
                return method.invoke(bean, args);
            }
        );
    }
}
