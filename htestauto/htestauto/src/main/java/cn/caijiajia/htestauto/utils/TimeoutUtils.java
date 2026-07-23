package cn.caijiajia.htestauto.utils;

public class TimeoutUtils {

    public void wait(Integer seconds){
        try {
            Thread.sleep(seconds*1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
