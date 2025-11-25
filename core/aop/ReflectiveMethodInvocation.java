package core.aop;

import java.lang.reflect.Method;

public class ReflectiveMethodInvocation implements MethodInvocation {
    private final Object target;
    private final Method method;
    private final Object[] args;
    private final MethodInterceptor interceptor;
    
    public ReflectiveMethodInvocation(Object target, Method method, Object[] args, MethodInterceptor interceptor) {
        this.target = target;
        this.method = method;
        this.args = args;
        this.interceptor = interceptor;
    }

    @Override
    public Method getMethod() {
        return method;
    }

    @Override
    public Object[] getArguments() {
        return args;
    }

    @Override
    public Object getTarget() {
        return target;
    }

    @Override
    public Object proceed() throws Throwable {
        return method.invoke(target, args);
    }

    public Object invokeInterceptor() throws Throwable {
        return interceptor.invoke(this);
    }
}
