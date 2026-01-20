//import lombok.extern.slf4j.Slf4j;
//
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicInteger;
//import java.util.concurrent.locks.Condition;
//import java.util.concurrent.locks.ReentrantLock;
//
///**
// * BlockingQueue阻塞队列
// * 这是数据结构的时候的方法
// */
//
//public class Test20 {
//}
//
//@Slf4j(topic = "c.BQ")
//class BlockingQueue<T> {
//    private final T[] arr;  //底层数组
//    private AtomicInteger size = new AtomicInteger();  //逻辑容量,原子类型
//    private int capacity = 10;  //物理容量
//    private int head = 0;  //头指针
//    private int tail = 0;  //尾指针，为了逻辑上把数组当作一个循环数组
//
//    public BlockingQueue() {
//        arr = (T[]) new Object[this.capacity];
//        size.set(0);
//    }
//
//    public BlockingQueue(int capacity) {
//        this.capacity = capacity;
//        arr = (T[]) new Object[capacity];
//        size.set(0);
//    }
//
//    //头锁
//    private ReentrantLock headLock = new ReentrantLock();
//    private Condition headLockCondition = headLock.newCondition();
//
//    //尾锁
//    private ReentrantLock tailLock = new ReentrantLock();
//    private Condition tailLockCondition = tailLock.newCondition();
//
//
//    //入队
//    public void offer(T content) throws InterruptedException {
//        tailLock.lockInterruptibly();
//        int c;
//        try {
//            while (isFully()) {  //防止虚假唤醒
//                tailLockCondition.await();
//            }
//            arr[tail] = content;
//            tail = inc(tail);
//            c = size.incrementAndGet();
//            if (c < this.capacity) {
//                tailLockCondition.signalAll();  //唤醒自己的
//            }
//        } finally {
//            tailLock.unlock();
//        }
//
//        if (c - 1 == 0) {
//            headLock.lock();
//            try {
//                headLockCondition.signalAll();  //唤醒出队线程
//            } finally {
//                headLock.unlock();
//            }
//        }
//    }
//
//    //入队,有等待时限
//    public void offer(T content, long timeOut) throws InterruptedException {
//        tailLock.lockInterruptibly();
//        int c;
//        long begin = System.currentTimeMillis();
//        long waitTime = timeOut;  //还需等待的时间
//        try {
//            while (isFully()) {  //防止虚假唤醒
//                if (waitTime < 0) {
//                    log.debug("等待时间超限!");
//                    return;
//                }
//                tailLockCondition.await(waitTime, TimeUnit.MILLISECONDS);
//                waitTime = timeOut - (System.currentTimeMillis() - begin);   //更新还需等待的时间
//            }
//            arr[tail] = content;
//            tail = inc(tail);
//            c = size.incrementAndGet();
//            if (c < this.capacity) {
//                tailLockCondition.signalAll();  //唤醒自己的
//            }
//        } finally {
//            tailLock.unlock();
//        }
//
//        if (c - 1 == 0) {
//            headLock.lock();
//            try {
//                headLockCondition.signalAll();  //唤醒出队线程
//            } finally {
//                headLock.unlock();
//            }
//        }
//    }
//
//
//    //出队
//    public T poll() throws InterruptedException {
//        headLock.lockInterruptibly();
//        int c;
//        T result;
//        try {
//            while (isEmpty()) {  //防止虚假唤醒
//                headLockCondition.await();
//            }
//            result = arr[head];
//            head = inc(head);
//            c = size.decrementAndGet();
//            if (c > 0) {
//                headLockCondition.signalAll();  //唤醒自己的
//            }
//        } finally {
//            headLock.unlock();
//        }
//
//        if (c + 1 == this.capacity) {
//            tailLock.lock();
//            try {
//                tailLockCondition.signalAll();  //唤醒入队线程
//            } finally {
//                tailLock.unlock();
//            }
//        }
//
//        return result;
//    }
//
//    //出队,有等待时限
//    public T poll(long timeOut) throws InterruptedException {
//        headLock.lockInterruptibly();
//        long begin = System.currentTimeMillis();
//        long waitTime = timeOut;
//        int c;
//        T result;
//        try {
//            while (isEmpty()) {  //防止虚假唤醒
//                if (waitTime < 0) {
//                    log.debug("等待时间超限!");
//                    return null;
//                }
//                headLockCondition.await(waitTime, TimeUnit.MILLISECONDS);
//                waitTime = timeOut - (System.currentTimeMillis() - begin);
//            }
//            result = arr[head];
//            head = inc(head);
//            c = size.decrementAndGet();
//            if (c > 0) {
//                headLockCondition.signalAll();  //唤醒自己的
//            }
//        } finally {
//            headLock.unlock();
//        }
//
//        if (c + 1 == this.capacity) {
//            tailLock.lock();
//            try {
//                tailLockCondition.signalAll();  //唤醒入队线程
//            } finally {
//                tailLock.unlock();
//            }
//        }
//
//        return result;
//    }
//
//    public boolean isEmpty() {
//        return size.get() == 0;
//    }
//
//    public boolean isFully() {
//        return size.get() == this.capacity;
//    }
//
//    public int inc(int i) {
//        if (i + 1 < this.capacity) {
//            return i + 1;
//        }
//        return 0;
//    }
//}
