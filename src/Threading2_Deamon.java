import com.sun.security.jgss.GSSUtil;

import javax.crypto.spec.PSource;

public class Threading2_Deamon {
    public static void main(String[] args) {

        Thread worker = new Thread(()->{
           try{
               for(int i = 1 ; i<2; i++){
                   System.out.println("Processing order...");
                   Thread.sleep(3000);
                   System.out.println("Order Processed.");
               }
           }catch(InterruptedException e){
               Thread.currentThread().interrupt();
           }
        });

        Thread background = new Thread(()->{
            while(true){
                try{
                    System.out.println("Monitoring Application...");
                    Thread.sleep(500);
                }catch(InterruptedException e){
                    Thread.currentThread().interrupt();
                    break;
                }

            }

        });

        //JVM terminates when all its non-daemon threads have finished execution,
        // irrespective of whether daemon threads are still running.

        background.setDaemon(true); //you must set a thread as a daemon before starting it.
                                    // Java throws an IllegalThreadStateException if you call setDaemon(true) after the thread has been started.

        worker.start();
        background.start();

        System.out.println("Main thread finished.");


    }
}
