
package pro.cyrent.anticheat.impl;

public class Buffer {
    private float value;

    public void decreaseBy(float amount) {
        this.value -= amount;
    }

    private int intValue;

    public int increase() {
        return ++intValue;
    }
}