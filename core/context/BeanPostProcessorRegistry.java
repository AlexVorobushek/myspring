package core.context;

import java.util.ArrayList;
import java.util.List;

import core.aop.ProxyBeanPostProcessor;
import core.lifecycle.BeanPostProcessor;
import core.lifecycle.LazyBeanPostProcessor;

public class BeanPostProcessorRegistry {
    private final List<BeanPostProcessor> postProcessors;

    public BeanPostProcessorRegistry() {
        this.postProcessors = new ArrayList<>();
    }

    public void registerDefaultProcessors() {
        postProcessors.add(new LazyBeanPostProcessor());
        
        postProcessors.add(new ProxyBeanPostProcessor(
            invocation -> {
                System.out.println("AOP: before " + invocation.getMethod().getName());
                Object result = invocation.proceed();
                System.out.println("AOP: after " + invocation.getMethod().getName());
                return result;
            }));
    }

    public void addProcessor(BeanPostProcessor processor) {
        postProcessors.add(processor);
    }

    public List<BeanPostProcessor> getProcessors() {
        return postProcessors;
    }
}
