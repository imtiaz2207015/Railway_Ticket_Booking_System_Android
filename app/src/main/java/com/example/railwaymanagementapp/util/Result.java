package com.example.railwaymanagementapp.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A generic class that holds a value with its loading status.
 * @param <T> The type of data
 */
public class Result<T> {
    
    @Nullable
    private final T data;
    
    @Nullable
    private final String error;
    
    private final boolean loading;

    private Result(@Nullable T data, @Nullable String error, boolean loading) {
        this.data = data;
        this.error = error;
        this.loading = loading;
    }

    public static <T> Result<T> success(@NonNull T data) {
        return new Result<>(data, null, false);
    }

    public static <T> Result<T> error(@NonNull String error) {
        return new Result<>(null, error, false);
    }

    public static <T> Result<T> loading() {
        return new Result<>(null, null, true);
    }

    public boolean isSuccess() {
        return data != null && error == null && !loading;
    }

    public boolean isError() {
        return error != null;
    }

    public boolean isLoading() {
        return loading;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getError() {
        return error;
    }
}
