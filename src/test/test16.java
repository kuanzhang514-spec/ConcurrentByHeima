import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntUnaryOperator;
import java.util.function.UnaryOperator;

public class test16 {
    public static void main(String[] args) {

        //AtomicReference
        AtomicReference<Integer> stringAtomicReference = new AtomicReference<>(5);
        Integer integer = stringAtomicReference.updateAndGet(new UnaryOperator<Integer>() {
            @Override
            public Integer apply(Integer integer) {
                return integer * 10;
            }
        });
        System.out.println(integer); // 输出: 50

        AtomicReference<Integer> stringAtomicReference1 = new AtomicReference<>(5);
        Integer integer1 = stringAtomicReference1.updateAndGet(value -> value * 10);  //lambda
        System.out.println(integer1); // 输出: 50


        //AtomicInteger
        AtomicInteger atomicInteger = new AtomicInteger(5);
        int result = atomicInteger.updateAndGet(new IntUnaryOperator() {
            @Override
            public int applyAsInt(int operand) {
                return operand * 10;
            }
        });
        System.out.println(result); // 输出: 50

        AtomicInteger atomicInteger1 = new AtomicInteger(5);
        int result1 = atomicInteger1.updateAndGet(value -> value * 10); //lambda
        System.out.println(result1);  // 输出: 50


    }
}
