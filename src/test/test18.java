import lombok.extern.slf4j.Slf4j;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

/**
 *
 */
@Slf4j(topic = "c.test18")
public class test18 {

    public static void main(String[] args) throws NoSuchFieldException, IllegalAccessException {
        long valueOffset;  //value偏移量
        Unsafe UNSAFE; // JDK 内部 Unsafe 实例，用于底层原子操作
        String str1 = new String("AAA");
        String str2 = new String(str1);

        //反射获取Unsafe
        Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");  //获得域
        theUnsafe.setAccessible(true);
        UNSAFE = (Unsafe) theUnsafe.get(null);
        //value数组偏移量
        Field valueField = str1.getClass().getDeclaredField("value");  //获得域
        valueField.setAccessible(true);
        byte[] value = (byte[]) valueField.get(str1);  //拿到value数组
        valueOffset = UNSAFE.objectFieldOffset(valueField);  // //拿到value数组的偏移量

        //修改str1的底层 private final byte[] value 数组 的引用
        byte[] newValue = "BBB".getBytes();  //新的
        UNSAFE.compareAndSwapObject(str1, valueOffset, value, newValue);  //CAS

        System.out.println("str1: " + str1);
        System.out.println("str2: " + str2);

    }
}
