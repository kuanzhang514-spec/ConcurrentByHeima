import lombok.extern.slf4j.Slf4j;

import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 演示哲学家进餐问题
 * 死锁
 */
public class Test10 {
    public static void main(String[] args) {
        Chopstick c1 = new Chopstick(1 + "");
        Chopstick c2 = new Chopstick(2 + "");
        Chopstick c3 = new Chopstick(3 + "");
        Chopstick c4 = new Chopstick(4 + "");
        Chopstick c5 = new Chopstick(5 + "");
        new Philosopher("苏格拉底", c1, c2).start();
        new Philosopher("柏拉图", c2, c3).start();
        new Philosopher("亚里士多德", c3, c4).start();
        new Philosopher("赫拉克利特", c4, c5).start();
        new Philosopher("阿基米德", c5, c1).start();
    }
}

//哲学家类
@Slf4j(topic = "c.Philosopher")
class Philosopher extends Thread {
    private Chopstick leftHand;  //左手
    private Chopstick rightHand;  //右手

    public Philosopher(String name, Chopstick leftHand, Chopstick rightHand) {
        super(name); //哲学家的名字
        this.leftHand = leftHand;
        this.rightHand = rightHand;
    }

    @Override
    public void run() {
        while (true) {
            //1.思考
//            log.debug("思考....");  // 添加这段代码会导致--->问题1
            //2.吃饭
            if (leftHand.tryLock()) {
                try {
                    ReentrantLock reentrantLock = new ReentrantLock();
                    Condition condition = reentrantLock.newCondition();
                    //此时已经获得了左筷子
                    if (rightHand.tryLock()) {
                        try {
                            //此时已经获得了右筷子
                            eating(); //俩筷子拿齐了，吃饭
                        } finally {
                            rightHand.unlock();  //吃完饭了释放右筷子
                        }
                    }
                } finally {
                    leftHand.unlock();//吃完饭了释放左筷子
                }
            } else {  //不添加这段代码会导致--->问题2
                //随机退避,避免活锁问题
                try {
                    TimeUnit.MILLISECONDS.sleep((long) (Math.random() * 100));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
//            synchronized (leftHand) {
//                //尝试拿左手筷子
//                synchronized (rightHand) {
//                    //尝试拿右手筷
//                    eating(); //俩筷子拿齐了，吃饭
//                }
//            }
    }

    public void eating() {  //吃饭
        log.debug("eating...............");
        try {
            TimeUnit.MILLISECONDS.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

//筷子类
class Chopstick extends ReentrantLock {  //筷子自身
    private final String name;

    public Chopstick(String name) {
        this.name = "筷子名字：" + name;
    }

    @Override
    public String toString() {
        return "Chopstick{" + name + '}';
    }
}
