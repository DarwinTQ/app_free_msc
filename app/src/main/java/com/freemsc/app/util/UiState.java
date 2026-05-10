package com.freemsc.app.util;

import androidx.annotation.Nullable;

public class UiState<T> {

    public enum State {
        LOADING,
        SUCCESS,
        EMPTY,
        ERROR
    }

    public final State state;
    @Nullable
    public final T data;
    @Nullable
    public final String errorMessage;

    private UiState(State state, @Nullable T data, @Nullable String errorMessage) {
        this.state = state;
        this.data = data;
        this.errorMessage = errorMessage;
    }

    public static <T> UiState<T> loading() {
        return new UiState<>(State.LOADING, null, null);
    }

    public static <T> UiState<T> success(@Nullable T data) {
        return new UiState<>(State.SUCCESS, data, null);
    }

    public static <T> UiState<T> empty() {
        return new UiState<>(State.EMPTY, null, null);
    }

    public static <T> UiState<T> error(@Nullable String message) {
        return new UiState<>(State.ERROR, null, message);
    }

    public boolean isLoading() { return state == State.LOADING; }
    public boolean isSuccess() { return state == State.SUCCESS; }
    public boolean isEmpty()   { return state == State.EMPTY; }
    public boolean isError()   { return state == State.ERROR; }
}
