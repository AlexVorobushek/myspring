package core;

import java.beans.Introspector;
import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import core.annotations.Autowired;
import core.annotations.Component;

public class ApplicationContext implements BeanFactory {
    private final Map<String, BeanDefinition> beanDefinitionMap = new HashMap<>();

    public ApplicationContext(String basePackage) {
        scan(basePackage);
        instantiateBeans();
        injectDependencies();
    }

    @Override
    public Object getBean(String name) {
        return beanDefinitionMap.get(name).getBeanInstance();
    }

    @Override
    public <T> T getBean(Class<T> beanClass) {
        List<BeanDefinition> candidates = beanDefinitionMap.values().stream()
            .filter(
                definition -> beanClass.isAssignableFrom(definition.getBeanClass())
            ).toList();

        if (candidates.isEmpty())
            throw new RuntimeException("[ApplicationContext.getBean] Нет бина типа " + beanClass);

        if (candidates.size() > 1)
            throw new RuntimeException("[ApplicationContext.getBean] Существует несколько бинов " + beanClass);

        return beanClass.cast(candidates.getFirst().getBeanInstance());   
    }

    private void scan(String basePackage) {
        System.out.println("[ApplicationContext.scan]"+basePackage);
        String path = basePackage.replace('.', '/');
        URL resource = Thread.currentThread().getContextClassLoader().getResource(path);
        File dir = new File(resource.getFile());

        for (File file : Objects.requireNonNull(dir.listFiles())) {  // идем по скомпилированным файлам
            if (file.isDirectory()) {
                scan(basePackage + "." + file.getName());
            } else if (file.getName().endsWith(".class")) {
                String className = basePackage + "." + file.getName().replace(".class", "");
                try {
                    Class<?> clazz = Class.forName(className);
                    if (clazz.isAnnotationPresent(Component.class)) {
                        String beanName = Introspector.decapitalize(clazz.getSimpleName());  // получаем имя бина в виде myClass
                        beanDefinitionMap.put(beanName, new BeanDefinition(clazz));          // создаем новую запись о бине
                    }
                } catch (ClassNotFoundException e) {  // может возникнуть ошибка, если в файле MyClass.class нет класса с таким именем
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private void instantiateBeans() {  // создание экземпляров
        System.out.println("[ApplicationContext.instantiateBeans]");
        for (BeanDefinition definition : beanDefinitionMap.values()) {
            try {
                Object instance = definition.getBeanClass().getDeclaredConstructor().newInstance();
                definition.setBeanInstance(instance);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void injectDependencies() {
        System.out.println("[ApplicationContext.injectDependencies]");
        for (BeanDefinition definition : beanDefinitionMap.values()) {
            Object bean = definition.getBeanInstance();
            for (Field field : bean.getClass().getDeclaredFields()) {
                if (field.isAnnotationPresent(Autowired.class)) {
                    Object dependency = getBean(field.getType());
                    field.setAccessible(true);
                    try {
                        field.set(bean, dependency);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("[ApplicationContext.injectDependencies] Ошибка при внедрении зависимости: " + field, e);
                    }
                }
            }
        }
    }

    @Override
    public String toString() {
        return "Bean list: " + beanDefinitionMap.keySet();
    }
}
