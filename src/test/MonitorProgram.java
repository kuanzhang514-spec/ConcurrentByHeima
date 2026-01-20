import java.util.concurrent.TimeUnit;

/**
 * 监视器类
 * 演示两阶段终止模式
 * 2025.12.22
 */
public class MonitorProgram {
    private Thread monitor;  //监视器线程

    public void start() {
        //1.创建监控任务
        Runnable r = () -> {  //重写的run方法
            while (true) {
                Thread thread = Thread.currentThread(); //拿到当前线程
                if (thread.isInterrupted()) {  //有人通知被打断
                    /*
                     * 执行终止线程前的善后代码
                     */
                    break;  //终止线程执行
                } else {
                    try {
                        TimeUnit.MILLISECONDS.sleep(3000);  //休眠3s
                        /*
                         * 执行监控逻辑代码
                         */
                    } catch (InterruptedException e) {
                        //执行到这里说明是在sleep的时候被打断了
                        //需手动置打断标志为true
                        thread.interrupt(); //手动打断
                    }
                }
            }
        };
        //2.启动监控线程
        monitor = new Thread(r, "监控线程");
        monitor.start();
    }

    public void stop() {
        monitor.interrupt();  //打断线程执行
    }


}
