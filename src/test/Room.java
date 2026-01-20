/**
 * 保护共享变量count的类
 * 实现加锁的count++ 与 count--
 */

public class Room {
    private static int count = 0;  //共享变量

    public void increment() {
        synchronized (this) {
            count++;
        }
    }

    public void decrement() {
        synchronized (this) {
            count--;
        }
    }

    public int getCount() {
        synchronized (this) {
            return count;
        }
    }
}




