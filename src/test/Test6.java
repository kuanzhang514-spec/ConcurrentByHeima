//import lombok.extern.java.Log;
//import lombok.extern.slf4j.Slf4j;
//
//import javax.swing.text.DefaultEditorKit;
//import java.util.concurrent.TimeUnit;
//
///**
// * 模式之保护性暂停
// */
//
//@Slf4j(topic = "c.main")
//public class Test6 {
//
//    public static void main(String[] args) {
//        GuarderObject guarderObject = new GuarderObject();
//        new Thread(() -> {
//            Object o = guarderObject.get(5000);
//            log.debug("收到信件：" + o.toString());
//        }, "私人").start();
//
//        new Thread(() -> {
//            try {
//                TimeUnit.MILLISECONDS.sleep(1000);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//            guarderObject.complete(new Object());
//        }, "邮递员").start();
//
//    }
//
//}
//
//@Slf4j(topic = "c.G")
//class GuarderObject {
//    private Object response;  //信件
//    private final Object lock = new Object(); //锁
//
//    //取
//    public Object get(long timeOut) {
//        synchronized (lock) {
//            long begin = System.currentTimeMillis();
//            long delay = 0;  //经过的时间
//            while (this.response == null) {
//                long waitTime = timeOut - delay;  //还需要等待的时间
//                if (waitTime <= 0) {
//                    log.debug("等待时间超限");
//                    break;
//                }
//                try {
//                    lock.wait(waitTime);  //等待
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//                delay = System.currentTimeMillis() - begin;  //更新经过的时间
//            }
//            return this.response; ///返回结果
//        }
//    }
//
//    //送
//    public void complete(Object response) {
//        synchronized (lock) {
//            this.response = response;
//            log.debug("信件送到了");
//            lock.notifyAll(); //全部唤醒
//        }
//    }
//}
//
