package net.awyvrix.immersive.storage;

public interface Data<T> {
    T get();
    void set(T value);
}