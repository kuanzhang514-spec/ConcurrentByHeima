import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

/**
 * 华罗庚泡茶问题
 */

@Slf4j(topic = "c.test3")
public class test3 {

    @Test
    public void demo2() {
        Runnable r2 = () -> {
            log.debug("                开始准备茶叶");
            timeSleep(4);
            log.debug("                结束准备茶叶");
        };
        Thread t2 = new Thread(r2, "线程2");

        Runnable r1 = () -> {
            log.debug("开始洗水壶");
            timeSleep(1);
            log.debug("结束洗水壶");
            log.debug("开始烧开水");
            t2.start();    //与此同时这时准备茶叶
            timeSleep(15);
            log.debug("结束烧开水");
        };
        Thread t1 = new Thread(r1, "线程1");
        t1.start();

        try {
            t1.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        try {
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        log.debug("可以泡茶了");
    }


    @Test
    public void demo1() {

        Thread t2 = new Thread() {
            @Override
            public void run() {
                log.debug("                开始准备茶叶");
                timeSleep(4);
                log.debug("                结束准备茶叶");
            }
        };
        t2.setName("线程2");

        Thread t1 = new Thread() {
            @Override
            public void run() {
                log.debug("开始洗水壶");
                timeSleep(1);
                log.debug("结束洗水壶");
                log.debug("开始烧开水");
                t2.start();  //与此同时这时准备茶叶
                timeSleep(15);
                log.debug("结束烧开水");
            }
        };
        t1.setName("线程1");

        t1.start();
        try {
            t1.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        try {
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        log.debug("可以泡茶了");
    }

    public void timeSleep(int secondTime) {  //睡眠几秒钟
        try {
            TimeUnit.SECONDS.sleep(secondTime);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


}
