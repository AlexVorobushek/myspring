package app.src;

public interface Mediator<T, J> {
    public void notify(T sender, J message);
}
