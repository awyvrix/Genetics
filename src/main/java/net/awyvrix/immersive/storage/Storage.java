package net.awyvrix.immersive.storage;

public interface Storage<T> extends Data<T> {
    boolean isEmpty();
    void clear();
    default boolean canInsertCheck(T t) {
        return true;
    }
}