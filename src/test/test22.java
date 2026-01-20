import lombok.extern.slf4j.Slf4j;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 线程池手搓练习 2026.1.2
 * 线程池 = 线程集合 + 阻塞队列
 */

public class test22 {

    public static void main(String[] args) {
        ThreadPool threadPool = new ThreadPool(5, 2, 1000,
                TimeUnit.MILLISECONDS, (queue, task) -> {
            //DIY：如果线程集合满了，那么就以阻塞等待的方式放入阻塞队列
            queue.put(task, queue.getTimeOut(), queue.getTimeUnit());
        });
        //创建10个任务玩
        for (int n = 0; n < 10; n++) {
            int i = n + 1;
            threadPool.execute(
                    //这就是要执行的 task 任务体
                    () -> System.out.println("这是任务 " + i)
            );
        }
    }

}

//线程池
@Slf4j(topic = "c.ThreadPool")
class ThreadPool {
    private final BlockingQueue<Runnable> queue;  //阻塞队列
    private final HashSet<Worker> workers = new HashSet<>();  //线程集合
    private final int coreSize;   //线程池最多线程数
    private final long timeOut;
    private final TimeUnit timeUnit;
    private final RejectPolicy<Runnable> rejectPolicy;  //拒绝策略


    public ThreadPool(int BlockingQueueCapacity, int coreSize, long timeOut, TimeUnit timeUnit, RejectPolicy<Runnable> rejectPolicy) {
        queue = new BlockingQueue<>(BlockingQueueCapacity, timeOut, timeUnit);
        this.coreSize = coreSize;
        this.timeOut = timeOut;
        this.timeUnit = timeUnit;
        this.rejectPolicy = rejectPolicy;  //自定义的阻塞放操作逻辑
        System.out.println("线程池初始化完成! 最大线程数量:" + coreSize +
                " , 阻塞队列最大容量:" + BlockingQueueCapacity + " , 阻塞取/放最大等待时长:" + timeOut + " , 时间单位:" + timeUnit);
    }

    //执行任务的方法
    public void execute(Runnable task) {
        synchronized (workers) {
            if (workers.size() < coreSize) {  //1.线程不繁忙(线程还没用完呢)
                Worker worker = new Worker(task);
                workers.add(worker);
                log.debug("创建了一个Worker线程 {}，并添加到线程集合中", worker);
                worker.start(); //启动任务
            } else {
                //2.线程繁忙
                queue.tryPut(task, rejectPolicy);
            }
        }
    }

    //经过包装后的线程
    class Worker extends Thread {
        Runnable task;  ///任务对象
        public Worker(Runnable task) {
            this.task = task;
        }
        @Override
        public void run() {
            //重用这个线程不断的执行指令
            //如果 1000ms 内取不到（队列空），queue.take(timeOut, timeUnit)方法回返回 null → 退出循环 → 移除自身
            while (this.task != null || (task = queue.take(timeOut, timeUnit)) != null) {
                try {
                    log.debug("Worker线程 {} 开始执行任务 {} 了", this, task);
                    task.run();  //最终启动任务的是这个方法，用本线程执行 task 任务
                    log.debug("Worker线程 {} 执行任务 {} 结束了", this, task);
                } catch (Exception e) {
                    e.printStackTrace();  //捕捉执行任务时候可能出现的异常
                } finally {
                    this.task = null;
                }
            }
            synchronized (workers) {
                workers.remove(this);
                log.debug("从线程集合中移除了一个Worker线程 {}", this);
            }
        }
    }
}

@FunctionalInterface
interface RejectPolicy<E> {
    void doRejectLogic(BlockingQueue<E> queue, E task);  //队列、任务
}

//阻塞队列
@Slf4j(topic = "c.BlockingQueue")
class BlockingQueue<E> {
    private final Deque<E> queue = new ArrayDeque<>();
    private final int capacity;  //容量上限
    private final long timeOut;
    private final TimeUnit timeUnit;

    public BlockingQueue(int capacity, long timeOut, TimeUnit timeUnit) {
        this.capacity = capacity;
        this.timeOut = timeOut;
        this.timeUnit = timeUnit;
    }

    public long getTimeOut() {
        return timeOut;
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    private final ReentrantLock lock = new ReentrantLock();  //可重入锁
    private final Condition emptyWaitSet = lock.newCondition();
    private final Condition fullyWaitSet = lock.newCondition();

    //取，从阻塞队列中取
    public E take() {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                try {
                    emptyWaitSet.await();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            E result = queue.removeFirst();
            log.debug("从阻塞队列中取走了一个任务 {}", result);
            fullyWaitSet.signalAll();
            return result;
        } finally {
            lock.unlock();
        }
    }

    //取，从阻塞队列中取，有时限
    public E take(long timeOut, TimeUnit timeUnit) {
        lock.lock();
        try {
            long nanos = timeUnit.toNanos(timeOut);
            while (queue.isEmpty()) {
                if (nanos <= 0) {
                    log.debug("线程阻塞取超时！阻塞队列中已无任务，该线程即将被释放");
                    return null;
                }
                try {
                    nanos = emptyWaitSet.awaitNanos(nanos);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            E result = queue.removeFirst();
            log.debug("从阻塞队列中取走了一个任务 {}", result);
            fullyWaitSet.signalAll();
            return result;
        } finally {
            lock.unlock();
        }
    }

    //放，往阻塞队列中放
    public void put(E task) {
        lock.lock();
        try {
            while (queue.size() == capacity) {
                try {
                    fullyWaitSet.await();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            queue.addLast(task);
            log.debug("添加了一个任务到阻塞队列中 {}", task);
            emptyWaitSet.signalAll();
        } finally {
            lock.unlock();
        }
    }

    //放，往阻塞队列中放，有时限
    public boolean put(E task, long timeOut, TimeUnit timeUnit) {
        lock.lock();
        try {
            long nanos = timeUnit.toNanos(timeOut);
            while (queue.size() == capacity) {
                if (nanos <= 0) {
                    log.debug("阻塞放任务 {} 超时！", task);
                    return false;
                }
                log.debug("任务 {} 等待放入阻塞队列，", task);
                try {
                    nanos = fullyWaitSet.awaitNanos(nanos);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            queue.addLast(task);
            log.debug("添加了一个任务到阻塞队列中 {}", task);
            emptyWaitSet.signalAll();
            return true;
        } finally {
            lock.unlock();
        }
    }

    //这是线程 Worker 使用满了的时候 又有新任务到来怎么处理的自定义方案
    public void tryPut(E task, RejectPolicy<E> rejectPolicy) {
        lock.lock();
        try {
            if (queue.size() == capacity) {  //1.阻塞队列满了
                log.debug("阻塞队列满了，对任务 {} 执行自定义拒绝策略", task);
                rejectPolicy.doRejectLogic(this, task);  //DIY的
            } else {  //2.阻塞队列还没满呢
                log.debug("阻塞队列未满，直接添加任务 {} 到阻塞队列", task);
                queue.addLast(task);
                emptyWaitSet.signalAll();
            }
        } finally {
            lock.unlock();
        }
    }
}
