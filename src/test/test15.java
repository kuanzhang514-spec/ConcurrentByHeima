import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntUnaryOperator;
import java.util.function.UnaryOperator;

/**
 * 两阶段终止模式
 */
public class test15 {
    public static void main(String[] args) {

    }
}


@Slf4j(topic = "c.M")
class Monitor {
    Thread thread;
    private volatile static boolean stop = false;
    private volatile static boolean starting = false;

    public void start() {
        synchronized (this) {
            if (starting) {
                log.debug("启动过了");
                return;
            }
            starting = true;
        }
        thread = new Thread(() -> {
            while (true) {
                if (stop) {
                    log.debug("善后逻辑");
                    break;
                }
                try {
                    TimeUnit.MILLISECONDS.sleep(1000);
                    log.debug("监控逻辑");
                } catch (InterruptedException e) {
                    //
                }
            }
        }, "监控程序");
        thread.start();
    }

    public void stop() {
        stop = true;
        thread.interrupt();
    }

}

