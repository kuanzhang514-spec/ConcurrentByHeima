import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * 两阶段终止模式
 */
@Slf4j(topic = "c.test2")
public class test2 {

//    @Test
//    public void demo1() throws InterruptedException {
//        TPTInterrupt tptInterrupt = new TPTInterrupt();
//        log.debug("start指令");
//        tptInterrupt.start();
//        TimeUnit.MILLISECONDS.sleep(3000);  //主线程休眠
//        log.debug("stop指令");
//        tptInterrupt.stop();
//    }

    /**
     * 创建监控程序
     */
    public static class Monitor {
        Thread monitor;  //监控线程

        public void start() {
            //创建任务
            Runnable runnable = () -> {
                //任务体
                while (true) {
                    Thread thread = Thread.currentThread();
                    if (thread.isInterrupted()) {
                        log.debug("结束线程前的收尾工作");
                        break;
                    } else {
                        try {
                            TimeUnit.MILLISECONDS.sleep(2000);  //隔段时间再监控
                            log.debug("在执行监控主逻辑");
                        } catch (InterruptedException e) {
                            //在sleep的时候被打断了，需要手动打断 设置打断标志为true
                            thread.interrupt();
                        }
                    }
                }
            };
            //线程启动任务
            monitor = new Thread(runnable, "监控程序");
            monitor.start();
        }

        public void stop() {
            monitor.interrupt(); //打断
        }
    }
//    public static class TPTInterrupt {
//        Thread monitor;
//        public void start() {
//            //创建监控线程
//            monitor = new Thread(() -> {
//                while (true) {
//                    Thread thread = Thread.currentThread(); //监控线程（monitor同一个线程对象）
//                    if (thread.isInterrupted()) {  //有人打断
//                        log.debug("善后处理");
//                        break;
//                    } else {
//                        try {
//                            log.debug("sleep - start");
//                            TimeUnit.MILLISECONDS.sleep(2000);
//                            log.debug("sleep - end");
//                            log.debug("执行业务逻辑");
//                            log.debug("保存结果");
//                        } catch (InterruptedException e) {
//                            //执行到这里说明是在sleep的时候被打断
//                            // 那么需要手动设置打断标志
//                            thread.interrupt();
//                        }
//                    }
//                }
//            }, "监控程序");
//            //执行监控线程
//            monitor.start();
//        }
//        public void stop() {
//            monitor.interrupt();//打断
//        }
//    }


//    public static void main(String[] args) {
//        /*
//         *  1.Runnable演示匿名内部类
//         */
//        Runnable r = new Runnable() {
//            @Override
//            public void run() {
//                System.out.println("这里是重写的run方法");
//            }
//        };
//
//        Runnable r2 = () -> {
//            System.out.println("这里是重写的run方法");
//        };
//
//        /*
//         * 2.Thread演示匿名内部类
//         */
//        Thread t = new Thread() {
//            @Override
//            public void run() {
//                System.out.println("这里是重写的run方法");
//            }
//        };
//        //这个labmda简化就是错的，因为不是Thread类函数式接口
//        Thread t2 = () -> {
//            System.out.println("这里是重写的run方法");
//        };
//
//        Thread t3 = new Thread(new Runnable() {  //第一个参数可以是Runnable接口的匿名内部实现类
//            @Override
//            public void run() {
//                System.out.println("这里是重写的run方法");
//            }
//        }, "线程名称x");
//
//        Thread t4 = new Thread(() -> { //这个可以简化，因为是在简化Runnable接口的匿名内部类
//            System.out.println("这里是重写的run方法");
//        }, "线程名称x");
//
//        /*
//         * 3.FutureTask 演示
//         */
//        //一、FutureTask传参是Callable接口
//        FutureTask<Integer> task = new FutureTask<>(new Callable<Integer>() {
//            @Override
//            public Integer call() throws Exception {
//                System.out.println("这里是重写的Callable的call方法");
//                return null; // 返回值
//            }
//        });
//
//        //Callable是函数式接口，可以用lambda表达式简化
//        FutureTask<Integer> task2 = new FutureTask<>(() -> {
//            System.out.println("这里是重写的Callable的call方法");
//            return null; // 返回值
//        });
//
//        //二、FutureTask传参是Runnable接口
//        FutureTask<String> task3 = new FutureTask<>(new Runnable() {
//            @Override
//            public void run() {
//                System.out.println("这里是重写的run方法");
//            }
//        }, "这是返回值");
//
//        FutureTask<String> task4 = new FutureTask<>(() -> {
//            System.out.println("这里是重写的run方法");
//        }, "这是返回值");
//
//
//    }

}


