import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * 控制线程交替执行 wait notify
 */

@Slf4j(topic = "c.test12")
public class test12 {
    public static void main(String[] args) {
        WaitNotify waitNotify = new WaitNotify(1, 5);  //同一个对象锁
        new Thread(() -> {
            waitNotify.print("a", 1, 2);
        }, "t1").start();
        new Thread(() -> {
            waitNotify.print("b", 2, 3);
        }, "t2").start();
        new Thread(() -> {
            waitNotify.print("c", 3, 1);
        }, "t3").start();
    }

}

@Slf4j(topic = "c.W")
class WaitNotify {
    //依据waitFlag(打印标记)来打印str，并更新这把锁的轮询标记
    public void print(String str, int waitFlag, int nextFlag) {
        for (int i = 0; i < loopNumber; i++) {
            synchronized (this) {
                while (this.flag != waitFlag) {
                    try {
                        this.wait();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                log.debug(str);
                this.flag = nextFlag;
                this.notifyAll();
            }
        }
    }

    private int flag;  //轮询标记，轮到谁打印
    private final int loopNumber;
    public WaitNotify(int flag, int loopNumber) {
        this.flag = flag;
        this.loopNumber = loopNumber;
    }
}
