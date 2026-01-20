import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.LockSupport;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 控制线程顺序执行
 * 1.wait notify
 * 2.park unpark
 * 3.reentrateLock
 */

@Slf4j(topic = "c.test11")
public class Test11 {

    //3.
    static boolean is = false;

    @Test
    public void test1() {
        ReentrantLock reentrantLock = new ReentrantLock();   //锁
        Condition condition = reentrantLock.newCondition();  //条件
        new Thread(() -> {
            try {
                reentrantLock.lock();
                while (!is) {  // 防止虚假唤醒
                    try {
                        condition.await();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                log.debug("1");
            } finally {
                reentrantLock.unlock();
            }
        }, "t1").start();
        new Thread(() -> {
            try {
                reentrantLock.lock();
                log.debug("2");
                is = true;
                condition.signal();
            } finally {
                reentrantLock.unlock();
            }
        }, "t2").start();
    }

    //2.
//    @Test
//    public void test2() {
//        Thread t1 = new Thread(() -> {
//            LockSupport.park();  //阻塞
//            log.debug("1");
//        }, "t1");
//        t1.start();
//
//        new Thread(() -> {
//            log.debug("2");
//            LockSupport.unpark(t1); //唤醒
//        }, "t2").start();
//    }

    //1.
//    public final static Object lock = new Object();
//    static boolean is = false;
//    @Test
//    public void test3() {
//        new Thread(() -> {
//            synchronized (lock) {
//                while (!is) { // 防止虚假唤醒
//                    try {
//                        lock.wait();
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
//                }
//                log.debug("1");
//            }
//        }, "t1").start();
//        new Thread(() -> {
//            synchronized (lock) {
//                log.debug("2");
//                is = true;
//                lock.notifyAll(); //唤醒
//            }
//        }, "t2").start();
//    }

}
