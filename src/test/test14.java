import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

/**
 * 控制线程交替执行 park unpark
 */
public class test14 {
    static Thread t1;
    static Thread t2;
    static Thread t3;
    public static void main(String[] args) {
        ParkUnPark parkUnPark = new ParkUnPark(5);
        t1 = new Thread(() -> {
            parkUnPark.print("a", t2);
        }, "t1");
        t2 = new Thread(() -> {
            parkUnPark.print("b", t3);
        }, "t2");
        t3 = new Thread(() -> {
            parkUnPark.print("c", t1);
        }, "t3");
        t1.start();
        t2.start();
        t3.start();
        try {
            TimeUnit.MILLISECONDS.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        LockSupport.unpark(t1);
    }
}

@Slf4j(topic = "c.PUP")
class ParkUnPark {
    int loopNumber;

    public void print(String str, Thread next) {
        for (int i = 0; i < loopNumber; i++) {
            LockSupport.park();
            log.debug(str);
            LockSupport.unpark(next);
        }
    }

    public ParkUnPark(int loopNumber) {
        this.loopNumber = loopNumber;
    }
}

