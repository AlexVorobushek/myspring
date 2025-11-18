package core;

public interface BeanFactory {
    Object getBean(String name);   // по имени бина
    <T> T getBean(Class<T> clazz); // по классу бина
}
