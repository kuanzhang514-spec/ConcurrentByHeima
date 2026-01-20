import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/**
 * 2025.12.20 创建线程相关
 */
@Slf4j(topic = "c.test1")
public class test1 {
    @Test
    public void demo1() {
        Thread t = new Thread() {
            @Override
            public void run() {
                log.debug("running");
            }
        };
        t.setName("demo1-thread1");
        t.start();
        log.debug("running");
    }

    @Test
    public void demo2() {
        Runnable r = new Runnable() {
            @Override
            public void run() {
                log.debug("running");
            }
        };
        Thread t = new Thread(r);
        t.setName("demo2-thread2");
        t.start();
        log.debug("running");
    }

    @Test
    public void demo3() throws ExecutionException, InterruptedException {
        FutureTask<Integer> task = new FutureTask<>(new Callable<Integer>() {
            @Override
            public Integer call() throws Exception {
                log.debug("running");
                return 100;  //Integer是返回值类型
            }
        });
        Thread t = new Thread(task, "t");
        t.start();
        //主线程会阻塞等待执行线程的返回值
        log.debug("获取return结果：{}", task.get());
    }

}
