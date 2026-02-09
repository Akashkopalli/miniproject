package model;

public class Entry<T> {
    private T value;
    private long expiryTime; // -1 = no expiry

    public Entry(T value) {
        this.value = value;
        this.expiryTime = -1; // No expiry
    }

    public Entry(T value, long ttlMillis) {
        this.value = value;
        this.expiryTime = System.currentTimeMillis() + ttlMillis;
    }

    public T getValue() { return value; }
    public long getExpiryTime() { return expiryTime; }

    public boolean isExpired() {
        if (expiryTime == -1) return false;
        return System.currentTimeMillis() > expiryTime;
    }
}