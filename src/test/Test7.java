//import lombok.extern.slf4j.Slf4j;
//
//import java.util.concurrent.TimeUnit;
//
///**
// * 模式之保护性暂停
// */
//@Slf4j(topic = "c.Test7")
//public class Test7 {
//    public static void main(String[] args) {
//        GuarderObject guarderObject = new GuarderObject();
//        new Thread(() -> {
//            Object o = guarderObject.get(5000);
//            log.debug("收到邮件：{}", o.toString());
//        }).start();
//
//        new Thread(() -> {
//            try {
//                TimeUnit.MILLISECONDS.sleep(1000);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//            guarderObject.complete(new Object());
//        }).start();
//
//    }
//}
//
//@Slf4j(topic = "c.G")
//class GuardedObject1 {
//    private Object response;
//    private final Object lock = new Object(); //锁
//
//    public Object get(long timeOut) {
//        synchronized (lock) {
//            long begin = System.currentTimeMillis();
//            long passTime = 0; //经过的时间
//            while (this.response == null) {
//                long waitTime = timeOut - passTime; //还需等多少时间
//                if (waitTime <= 0) {
//                    log.debug("等待时间超限");
//                    break;
//                }
//                try {
//                    lock.wait(waitTime);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//                passTime = System.currentTimeMillis() - begin;
//            }
//            return this.response;
//        }
//    }
//
//    public void complete(Object response) {
//        synchronized (lock) {
//            this.response = response;
//            log.debug("信件送到了");
//        }
//    }
//}
