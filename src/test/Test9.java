import lombok.extern.slf4j.Slf4j;

import java.util.LinkedList;
import java.util.concurrent.TimeUnit;

/**
 * 生产者-消费者模式
 */

public class Test9 {
    public static void main(String[] args) {
        MessageQueue messageQueue = new MessageQueue(3);
        for (int i = 0; i < 5; i++) {
            int finalI = i;
            new Thread(() -> {
                Message message = new Message(finalI + 1, String.valueOf(new Object().hashCode()));
                messageQueue.push(message);
            }, "生产者 id:" + i + 1).start();
        }

        new Thread(() -> {
            while (true) {
                try {
                    TimeUnit.MILLISECONDS.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                Message message = messageQueue.pop();
            }
        }, "消费者").start();
    }
}

//消息队列类
@Slf4j(topic = "c.MessageQueue")
class MessageQueue {
    private final static LinkedList<Message> queue = new LinkedList<>();  //物理链表结构存储消息
    private int capacity = 10;
    public MessageQueue() {
    }
    public MessageQueue(int capacity) {
        this.capacity = capacity;
    }
    //入队
    public void push(Message message) {
        synchronized (queue) {
            while (queue.size() >= capacity) { //满了
                try {
                    log.debug("生产者等待....");
                    queue.wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            queue.push(message);
            log.debug("生产者生产消息放入了消息队列. 消息id:{}", message.getId());
            queue.notifyAll(); //唤醒
        }
    }

    //出队
    public Message pop() {
        synchronized (queue) {
            while (queue.size() == 0) {  //空的
                try {
                    log.debug("消费者等待....");
                    queue.wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            Message message = queue.removeFirst();  //取
            log.debug("消费者消费了消息. 消息id:{}", message.getId());
            queue.notifyAll(); //唤醒
            return message;
        }
    }
}

//消息类
class Message {
    private final int id;
    private final Object message;

    public Message(int id, Object message) {
        this.id = id;
        this.message = message;
    }

    public int getId() {
        return id;
    }

    public Object getMessage() {
        return message;
    }
}
