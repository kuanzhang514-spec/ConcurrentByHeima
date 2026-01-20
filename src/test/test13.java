import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 控制线程交替执行 reentrantLock
 */
public class test13 {
    public static void main(String[] args) {
        AwaitSignal awaitSignal = new AwaitSignal(5);
        Condition a = awaitSignal.newCondition();
        Condition b = awaitSignal.newCondition();
        Condition c = awaitSignal.newCondition();
        new Thread(() -> {
            awaitSignal.print("a", a, b);
        }, "t1").start();
        new Thread(() -> {
            awaitSignal.print("b", b, c);
        }, "t2").start();
        new Thread(() -> {
            awaitSignal.print("c", c, a);
        }, "t3").start();
        try {
            TimeUnit.MILLISECONDS.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        awaitSignal.lock();
        try {
            a.signal();
        } finally {
            awaitSignal.unlock();
        }
    }
}

@Slf4j(topic = "c.AS")
class AwaitSignal extends ReentrantLock {
    private final int loopNumber;  //循环次数

    public AwaitSignal(int loopNumber) {
        this.loopNumber = loopNumber;
    }

    public void print(String str, Condition c, Condition nextC) {
        for (int i = 0; i < loopNumber; i++) {
            lock(); //加锁
            try {
                c.await();
                log.debug(str); //打印
                nextC.signal();
            } catch (InterruptedException interruptedException) {
                interruptedException.printStackTrace();
            } finally {
                unlock();  //解锁
            }
        }
    }
}
