package core.annotations;

import core.context.ApplicationContext;

public interface ApplicationContextAware {
    void setApplicationContext(ApplicationContext ctx);
}