package com.datnamedoo.www.signaling;

import java.util.ArrayList;
import java.util.function.Consumer;


public class Signal <T> {
    public ArrayList<Consumer<T>> callbacks;

    // initializes list for callbacks
    public Signal() {
        this.callbacks= new ArrayList<>();
    }

    // adds a consumer function to the list
    public void connect (Consumer<T> callback) {
        if (!callbacks.contains(callback)) callbacks.add(callback);
    }

    // checks to see if callback is in list and if so removes it
    public void disconnect (Consumer<T> callback) {
        if (callbacks.contains(callback)) callbacks.remove(callback);
    }

    // passes data to all added callbacks
    public void emit(T data) {
        for (Consumer<T> callback : callbacks) {
            callback.accept(data);
        }
    }


}
