package core.context;

import java.beans.Introspector;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.*;

import core.BeanFactory;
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
        createBeanInstances();
        injectDependencies();
        processorRegistry.registerDefaultProcessors();
        initializeBeans();



        System.out.println("  ██ [ApplicationContext] Started");
        System.out.println("                                                                                      ║");
        System.out.println("                         ═════════════════════════════════════════════════════════════╝\n\n\n\n");
    }


    private void loadBeanDefinitions(String basePackage) {
        List<Class<?>> classes = findAllClasses(basePackage);
        classes.stream()
            .filter(clazz -> clazz.isAnnotationPresent(Component.class))
            .forEach(clazz -> {
                String beanName = Introspector.decapitalize(clazz.getSimpleName());
                if (clazz.isAnnotationPresent(Scope.class))
                    beanDefinitionMap.put(beanName, new BeanDefinition(
                        clazz,
                        ScopeType.from(clazz.getAnnotation(Scope.class).value())
                    ));
                else
                    beanDefinitionMap.put(beanName, new BeanDefinition(clazz));
            });
    }

    private void createBeanInstances() {
        System.out.println("██ [ApplicationContext] Creating bean instances...");
        for (BeanDefinition definition : beanDefinitionMap.values()) {
            try {
                Object instance = definition.getBeanClass().getDeclaredConstructor().newInstance();
                definition.setBeanInstance(instance);
                System.out.println("    Created: " + definition.getBeanClass().getSimpleName());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void injectDependencies() {
        System.out.println("\n██ [ApplicationContext] Injecting dependencies...");
        for (BeanDefinition definition : beanDefinitionMap.values()) {
            Object bean = definition.getBeanInstance();
            String beanName = bean.getClass().getSimpleName();
            System.out.println("    Injecting into " + beanName);

            List<Field> fields = List.of(bean.getClass().getDeclaredFields());
            fields.stream()
                .filter(field -> field.isAnnotationPresent(Autowired.class))
                .forEach(field -> {
                    try {
                        Object dependency = getBean(field.getType());
                        field.setAccessible(true);
                        field.set(bean, dependency);
                        System.out.println("        " + field.getName() + " = " + dependency.getClass().getSimpleName());
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("[ApplicationContext.injectDependencies] Ошибка: " + field, e);
                    }
                });
        }
    }

    private void initializeBeans() {
        System.out.println("\n██ [ApplicationContext] Initializing beans...");
        
        // Сортируем бины по зависимостям
        List<String> sortedBeanNames = dependencySorter.sortByDependencies();
        System.out.println("  Bean initialization order (sorted by dependencies): " + sortedBeanNames);

        for (String beanName : sortedBeanNames) {
            BeanDefinition def = beanDefinitionMap.get(beanName);
            Object bean = def.getBeanInstance();

            // Инициализируем бин
            bean = beanInitializer.initializeBean(bean, beanName);
            def.setBeanInstance(bean);
        }
    }



    private List<Class<?>> findAllClasses(String basePackage) {
        String path = basePackage.replace('.', '/');
        URL resource = Thread.currentThread().getContextClassLoader().getResource(path);
        File dir = new File(resource.getFile());

        List<Class<?>> classes = new ArrayList<>();

        for (File file : Objects.requireNonNull(dir.listFiles())) {
            if (file.isDirectory()) {
                classes.addAll(findAllClasses(basePackage + "." + file.getName()));
            } else if (file.getName().endsWith(".class")) {
                String className = basePackage + "." + file.getName().replace(".class", "");
                try {
                    classes.add(Class.forName(className));
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return classes;
    }

    @Override
    public Object getBean(String name) {
        return beanDefinitionMap.get(name).getBeanInstance();
    }

    @Override
    public <T> T getBean(Class<T> beanClass) {
        List<BeanDefinition> candidates = beanDefinitionMap.values().stream()
            .filter(definition -> beanClass.isAssignableFrom(definition.getBeanClass()))
            .toList();

        if (candidates.isEmpty())
            throw new RuntimeException("[ApplicationContext.getBean] Нет бина типа " + beanClass);

        if (candidates.size() > 1)
            throw new RuntimeException("[ApplicationContext.getBean] Существует несколько бинов " + beanClass);

        return beanClass.cast(candidates.getFirst().getBeanInstance());
    }

    @Override
    public String toString() {
        return "Bean list: " + beanDefinitionMap.keySet();
    }

    public void close() {
        System.out.println("\n[ApplicationContext] Closing context...");
        for (String beanName : beanDefinitionMap.keySet()) {
            Object bean = beanDefinitionMap.get(beanName).getBeanInstance();

            // @PreDestroy
            for (Method method : bean.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(PreDestroy.class)) {
                    method.setAccessible(true);
                    try {
                        System.out.println("  ✓ @PreDestroy: " + beanName + "." + method.getName());
                        method.invoke(bean);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed @PreDestroy method on bean: " + beanName, e);
                    }
                }
            }

            // DisposableBean
            if (bean instanceof DisposableBean) {
                System.out.println("  ✓ DisposableBean.destroy(): " + beanName);
                ((DisposableBean) bean).destroy();
            }
        }
    }
}
