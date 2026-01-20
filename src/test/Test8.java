import lombok.extern.slf4j.Slf4j;

import java.util.Hashtable;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 多任务版 ： 模式之保护性暂停
 */

public class Test8 {
    public static void main(String[] args) {
        //居民：邮递员  1:1  一一对应的（一个邮递员只管送一个人的信件）
        int n = 300;
        for (int i = 0; i < n; i++) {
            new people().start();
        }
        try {
            TimeUnit.MILLISECONDS.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        Set<Integer> ids = MailBox.getGuardedObjectIds();
        for (int id : ids) {
            new postman(id, String.valueOf(new Object().hashCode())).start();
        }
    }
}

@Slf4j(topic = "c.people")
class people extends Thread {  //居民,任务是取信件
    @Override
    public void run() {
        GuardedObject guardedObject = MailBox.createGuardedObject();  //找到分配给自己的格子
        log.debug("id:{},开始收信件", guardedObject.getId());
        Object mail = guardedObject.get(5000);  //取信件最大等待5s
        if (mail != null) {
            log.debug("id:{}, 取到了信件: {}", guardedObject.getId(), mail);
        } else {
            log.debug("id:{}, 超过了最大时限也没等到信件", guardedObject.getId());
        }
    }
}
@Slf4j(topic = "c.postman")
class postman extends Thread {  //邮递员，任务是根据指定的id去送信件
    private final int id;  //待送格子的id
    private final String mail; //信件
    public postman(int id, String mail) {
        this.id = id;
        this.mail = mail;
    }
    @Override
    public void run() {
        GuardedObject guardedObjectById = MailBox.getGuardedObjectById(id);  //拿到这个id对应的格子
        guardedObjectById.complete(mail); //将信件送到对应的格子里
        log.debug("信件送到了！送信id:{} ,信件：{}", id, mail);
    }
}

//信箱格子
@Slf4j(topic = "c.G")
class GuardedObject {
    private final int id; //格子编号id
    private Object response; //信件
    public GuardedObject(int id) {
        this.id = id;
    }
    public int getId() {
        return this.id;
    }
    public Object get(long timeOut) {
        synchronized (this) {
            long begin = System.currentTimeMillis();
            long passTime = 0; //经过的时间
            while (this.response == null) {
                long waitTime = timeOut - passTime;  //还需等待的时间
                if (waitTime <= 0) {
                    log.debug("id:{},等待时间超过限制", this.id);
                    break;
                }
                try {
                    this.wait(waitTime);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                passTime = System.currentTimeMillis() - begin;  //更新已经经过的时间
            }
            return this.response; //返回信件
        }
    }
    public void complete(Object response) {
        synchronized (this) {
            this.response = response;
            this.notifyAll(); //唤醒
        }
    }
}

//信箱（公共设施，大家共享的）
class MailBox {
    private static int id = 1;  //格子id 与 居民1-1对应，是唯一标识
    private final static Map<Integer, GuardedObject> mailMap = new Hashtable<>();  //信箱: 格子id-格子

    public static synchronized int generateId() { //产生唯一id
        return id++;
    }

    //居民注册格子用来放自己的信件，创建格子并与id形成对应关系
    public static synchronized GuardedObject createGuardedObject() {
        int thisID = generateId();  //产生唯一id
        GuardedObject guardedObject = new GuardedObject(thisID);
        mailMap.put(thisID, guardedObject); //格子镶嵌到信箱里
        return guardedObject;
    }

    public static synchronized GuardedObject getGuardedObjectById(int id) {  //根据id找到格子
        return mailMap.get(id);
    }

    public static synchronized Set<Integer> getGuardedObjectIds() {  //获取所有格子的id
        return mailMap.keySet();
    }

}
