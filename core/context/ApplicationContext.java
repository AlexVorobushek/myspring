package core.context;

import java.beans.Introspector;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.net.URL;
import java.util.*;

import core.BeanFactory;
import core.annotations.ApplicationContextAware;
import core.annotations.Autowired;
import core.annotations.Component;
import core.annotations.PreDestroy;
import core.annotations.Scope;
import core.lifecycle.DisposableBean;

public class ApplicationContext implements BeanFactory {

    private final Map<String, BeanDefinition> beanDefinitionMap = new LinkedHashMap<>();
    private final BeanPostProcessorRegistry processorRegistry;
    private final BeanInitializer beanInitializer;
    private final BeanDependencySorter dependencySorter;

    public ApplicationContext(String basePackage) {
        this.processorRegistry = new BeanPostProcessorRegistry();
        this.beanInitializer = new BeanInitializer(processorRegistry.getProcessors());
        this.dependencySorter = new BeanDependencySorter(beanDefinitionMap);

        loadBeanDefinitions(basePackage);

        processorRegistry.registerDefaultProcessors();

        initializeSingletons();

        System.out.println("██ [ApplicationContext] Started\n");
    }

    /* ============================================================
       Bean definition loading
       ============================================================ */

    private void loadBeanDefinitions(String basePackage) {
        List<Class<?>> classes = findAllClasses(basePackage);

        classes.stream()
            .filter(clazz -> clazz.isAnnotationPresent(Component.class))
            .forEach(clazz -> {
                String beanName = Introspector.decapitalize(clazz.getSimpleName());

                ScopeType scope = ScopeType.SINGLETON;
                if (clazz.isAnnotationPresent(Scope.class)) {
                    scope = ScopeType.from(clazz.getAnnotation(Scope.class).value());
                }

                beanDefinitionMap.put(beanName, new BeanDefinition(clazz, scope));
            });
    }

    /* ============================================================
       Singleton initialization
       ============================================================ */

    private void initializeSingletons() {
        System.out.println("██ [ApplicationContext] Initializing singletons...");

        List<String> sortedBeanNames = dependencySorter.sortByDependencies();

        for (String beanName : sortedBeanNames) {
            BeanDefinition def = beanDefinitionMap.get(beanName);

            if (def.getScope() == ScopeType.SINGLETON) {
                Object bean = createBean(beanName, def);
                def.setBeanInstance(bean);
                System.out.println("    Singleton ready: " + beanName);
            }
        }
        // подключение ApplicationContext
        for (BeanDefinition def : beanDefinitionMap.values()) {
            Object bean = def.getBeanInstance();
            if (bean instanceof ApplicationContextAware aware) {
                aware.setApplicationContext(this);
            }
        }
    }

    /* ============================================================
       Core bean creation pipeline
       ============================================================ */

    private Object createBean(String beanName, BeanDefinition def) {
        try {
            Object bean = def.getBeanClass()
                    .getDeclaredConstructor()
                    .newInstance();

            injectDependencies(bean);
            bean = beanInitializer.initializeBean(bean, beanName);

            return bean;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bean: " + beanName, e);
        }
    }

    private void injectDependencies(Object bean) {
        
        for (Field field : bean.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(Autowired.class)) {
                Object dependency = getBean(field.getType());
                field.setAccessible(true);
                try {
                    field.set(bean, dependency);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Failed to inject " + field, e);
                }
            }
        }
    }

    /* ============================================================
       getBean
       ============================================================ */

    @Override
    public Object getBean(String name) {
        BeanDefinition def = beanDefinitionMap.get(name);

        if (def == null)
            throw new RuntimeException("No bean named " + name);

        if (def.getScope() == ScopeType.SINGLETON) {
            return def.getBeanInstance();
        }

        // PROTOTYPE
        return createBean(name, def);
    }

    @Override
    public <T> T getBean(Class<T> beanClass) {
        List<Map.Entry<String, BeanDefinition>> candidates =
                beanDefinitionMap.entrySet().stream()
                        .filter(e -> beanClass.isAssignableFrom(e.getValue().getBeanClass()))
                        .toList();

        if (candidates.isEmpty())
            throw new RuntimeException("No bean of type " + beanClass);

        if (candidates.size() > 1)
            throw new RuntimeException("Multiple beans of type " + beanClass);

        return beanClass.cast(getBean(candidates.getFirst().getKey()));
    }

    /* ============================================================
       Shutdown
       ============================================================ */

    public void close() {
        System.out.println("\n[ApplicationContext] Closing...");

        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            BeanDefinition def = entry.getValue();

            if (def.getScope() != ScopeType.SINGLETON)
                continue;

            Object bean = def.getBeanInstance();

            for (Method method : bean.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(PreDestroy.class)) {
                    method.setAccessible(true);
                    try {
                        method.invoke(bean);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            if (bean instanceof DisposableBean disposable) {
                disposable.destroy();
            }
        }
    }

    /* ============================================================
       Utils
       ============================================================ */

    private List<Class<?>> findAllClasses(String basePackage) {
        String path = basePackage.replace('.', '/');
        URL resource = Thread.currentThread().getContextClassLoader().getResource(path);
        File dir = new File(resource.getFile());

        List<Class<?>> classes = new ArrayList<>();

        for (File file : Objects.requireNonNull(dir.listFiles())) {
            if (file.isDirectory()) {
                classes.addAll(findAllClasses(basePackage + "." + file.getName()));
            } else if (file.getName().endsWith(".class")) {
                try {
                    classes.add(Class.forName(
                            basePackage + "." + file.getName().replace(".class", "")
                    ));
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return classes;
    }
}
