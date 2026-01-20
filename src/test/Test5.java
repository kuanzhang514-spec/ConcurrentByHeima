//import lombok.extern.slf4j.Slf4j;
//
//import java.util.concurrent.TimeUnit;
//
///**
// * 测试
// * 模式之保护性暂停
// */
//
//
//@Slf4j(topic = "c.test5")
//public class Test5 {
//    public static void main(String[] args) {
//        /*
//         * 保护性暂停（Guarded Suspension） 设计模式，
//         * 用于协调两个线程之间的协作：一个线程等待某个结果（消费者），另一个线程在稍后产生该结果（生产者）。
//         */
//        GuardedObject guardedObject = new GuardedObject();  //桥梁
//        //线程1是使用结果的线程
//        new Thread(() -> {
//            log.debug("等待结果.......");
//            Object response = guardedObject.get(5000);  //结果
//            log.debug("结果是：{}", response);
//        }, "线程1").start();
//        //线程2是产生结果的线程
//        new Thread(() -> {
//            log.debug("正在准备结果");
//            try {
//                TimeUnit.MILLISECONDS.sleep(1000);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//            log.debug("产生了结果，complete了");
//            guardedObject.complete(new Object()); //模拟给予一个结果
//        }, "线程2").start();
//    }
//}
//
//@Slf4j(topic = "c.test5")
//class GuardedObject {
//    private Object response;  //结果
//    private final Object lock = new Object(); //锁
//
//    public Object get(long timeOut) {
//        synchronized (lock) {
//            long begin = System.currentTimeMillis(); //开始时间
//            long waitTime = 0;
//            while (this.response == null) {
//                long l = timeOut - waitTime; //剩余时间
//                if (l <= 0) {
//                    log.debug("等待最大时间了");
//                    break;
//                }
//                try {
//                    lock.wait(l);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//                waitTime = System.currentTimeMillis() - begin; //还剩多少等待时间
//            }
//            return this.response; //返回结果
//        }
//    }
//
//    public void complete(Object response) {
//        synchronized (lock) {
//            this.response = response;
//            log.debug("response 准备好了");
//            lock.notifyAll(); //唤醒全部
//        }
//
//    }
//
//}
//
