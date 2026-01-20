import org.junit.jupiter.api.Test;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Fork/Join线程池
 */
public class test23 {

    @Test
    public void test1() {
        ForkJoinPool pool = new ForkJoinPool(4);
        System.out.println(pool.invoke(new MyTask(5)));
    }

}

class MyTask extends RecursiveTask<Integer> {
    private int n;

    public MyTask(int n) {
        this.n = n;
    }

    @Override
    protected Integer compute() {
        //终止条件
        if (n == 1) {
            return 1;
        }
        MyTask newMyTask = new MyTask(n - 1);  //拆分任务
        newMyTask.fork();  //让线程执行这个拆分的任务
        Integer result = newMyTask.join();  //拿到拆分线程的执行结果
        return n + result;
    }
}
