import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 自己手搓AtomicInteger原子整数类
 */

public class test17 {
    public static void main(String[] args) {
        MyAtomicInteger myAtomicInteger = new MyAtomicInteger(10);
        myAtomicInteger.increment(10);
        System.out.println(myAtomicInteger.getValue());

        myAtomicInteger.decrement(10);
        System.out.println(myAtomicInteger.getValue());
    }


}

class MyAtomicInteger {
    private volatile int value;   //volatile线程间可见
    private static final long valueOffset;  //value偏移量
    private static final Unsafe UNSAFE; // JDK 内部 Unsafe 实例，用于底层原子操作

    //静态代码块
    static {
        try {
            //1.获得Unsafe类对象
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");  //反射获得域
            theUnsafe.setAccessible(true);  //设置允许对private域访问
            UNSAFE = (Unsafe) theUnsafe.get(null);  //获得 Unsafe 对象(静态字段，所以用null)
            //2.获得 value 偏移量
            valueOffset = UNSAFE.objectFieldOffset(MyAtomicInteger.class.getDeclaredField("value"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public MyAtomicInteger(int value) {  //构造方法赋初值
        this.value = value;
    }

    public int getValue() {  //get 获取 value
        return value;
    }

    public void increment(int amount) {  // value += amount
        while (true) {
            int prev = this.value;
            int next = prev + amount;
            // CAS操作，要操作的对象，对象成员变量偏移量，旧值，新值
            if (UNSAFE.compareAndSwapInt(this, valueOffset, prev, next)) {
                break;
            }
        }
    }

    public void decrement(int amount) {  // value -= amount
        while (true) {
            int prev = this.value;
            int next = prev - amount;
            // CAS操作，要操作的对象，对象成员变量偏移量，旧值，新值
            if (UNSAFE.compareAndSwapInt(this, valueOffset, prev, next)) {
                break;
            }
        }
    }

}

