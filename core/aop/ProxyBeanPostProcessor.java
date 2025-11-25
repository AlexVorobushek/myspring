package core.aop;

import core.lifecycle.BeanPostProcessor;

import java.lang.reflect.Proxy;

public class ProxyBeanPostProcessor implements BeanPostProcessor {

    private final MethodInterceptor interceptor;

    public ProxyBeanPostProcessor(MethodInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        // Если бин не реализует интерфейсы, JDK proxy не работает
        Class<?>[] interfaces = bean.getClass().getInterfaces();
        if (interfaces.length == 0)
            return bean;

        return Proxy.newProxyInstance(
                bean.getClass().getClassLoader(),
                interfaces,
                (proxy, method, args) -> {
                    ReflectiveMethodInvocation invocation =
                            new ReflectiveMethodInvocation(bean, method, args, interceptor);
                    return invocation.invokeInterceptor();
                }
        );
    }
}
