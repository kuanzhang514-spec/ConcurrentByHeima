import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.concurrent.locks.LockSupport;

@Slf4j(topic = "c.test4")
public class test4 {
    @Test
    public void demo() {
        Room room = new Room(); //锁空间
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 5000; i++) {
                room.increment();
            }
        }, "++线程");
        t1.start();

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 5000; i++) {
                room.decrement();
            }
        }, "--线程");
        t2.start();
        try {
            t1.join();
            t2.join();  //等这俩都执行完
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println(room.getCount());  //打印结果
    }

    @Test
    public void test3() throws InterruptedException {
        Thread t1 = new Thread(() -> {
            log.debug("park...");
            LockSupport.park();  //执行到这里时，t1线程阻塞且打断标记为false
            log.debug("unpark...");
            log.debug("打断状态：{}", Thread.currentThread().isInterrupted());


        }, "t1");
        t1.start();
        Thread.sleep(500);
        t1.interrupt();  //打断，使得t1线程代码从阻塞处开始向下指向
    }
}


