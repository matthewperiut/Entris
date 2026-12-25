package com.matthewperiut.entris;

/** Implemented on every Slot by SlotMixin. */
public interface SlotLock {
    void entris$setActive(boolean active);

    void entris$setLocked(boolean locked);
}
