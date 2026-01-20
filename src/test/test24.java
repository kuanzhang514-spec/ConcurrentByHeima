import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.AbstractQueuedSynchronizer;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

/**
 * AQS 不可重入锁
 */

@Slf4j(topic = "c.test24")
public class test24 {
    @Test
    public void test() throws InterruptedException {
        MyLock lock = new MyLock();

        Thread t1 = new Thread(() -> {
            lock.lock();
            try {
                log.debug("locking...");
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                log.debug("unlocking...");
                lock.unlock();
            }
        }, "t1");

        Thread t2 = new Thread(() -> {
            lock.lock();
            try {
                log.debug("locking...");
            } finally {
                log.debug("unlocking...");
                lock.unlock();
            }
        }, "t2");

        t1.start();
        t2.start();

        // 等待两个线程执行完毕
        t1.join();
        t2.join();
    }
}

//自定义不可重入锁
class MyLock implements Lock {
    private final MySync mySync = new MySync(); //这里不能设置成静态的，否则所有的 MyLock 实例共享同一个同步器

    //自定义同步器，继承AQS
    static class MySync extends AbstractQueuedSynchronizer {
        //加锁，保障并发安全
        @Override
        protected boolean tryAcquire(int arg) {
            if (compareAndSetState(0, 1)) {  //CAS + volatile
                setExclusiveOwnerThread(Thread.currentThread());  //设置同步器的主人
                return true;
            }
            return false;
        }
        //释放锁
        @Override
        protected boolean tryRelease(int arg) {
            if (getExclusiveOwnerThread() != Thread.currentThread()) {  //判断是不是锁的主人
                return false;
            }
            setExclusiveOwnerThread(null);  //置空同步器的主人
            setState(0);  //对volatile变量写操作加写屏障，所以才把代码放这里
            return true;
        }
        //创建条件变量
        protected Condition newCondition() {
            return new ConditionObject();
        }
        //获取同步器状态
        @Override
        protected boolean isHeldExclusively() {
            return getState() == 1;
        }

    }

    @Override
    public void lock() {
        mySync.acquire(1);
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        mySync.acquireInterruptibly(1);
    }

    @Override
    public boolean tryLock() {
        return mySync.tryAcquire(1);
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        return mySync.tryAcquireNanos(1, unit.toNanos(time));
    }

    @Override
    public void unlock() {
        mySync.release(1);

    }

    @Override
    public Condition newCondition() {
        return mySync.newCondition();
    }
}
