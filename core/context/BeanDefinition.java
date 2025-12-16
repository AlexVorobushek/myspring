package core.context;

public class BeanDefinition {
    private Class<?> beanClass;
    private final ScopeType scope;
    private Object beanInstance;  // сам объект бина

    public BeanDefinition(Class<?> beanClass) {
        this.beanClass = beanClass;
        scope = ScopeType.SINGLETON;
    }

    public BeanDefinition(Class<?> beanClass, ScopeType scope) {
        this.beanClass = beanClass;
        this.scope = scope;
    }

    public ScopeType getScope() {
        return scope;
    }

    public Class<?> getBeanClass() {
        return beanClass;
    }

    public Object getBeanInstance() {
        return beanInstance;
    }

    public void setBeanInstance(Object beanInstance) {
        this.beanInstance = beanInstance;
    }
}
