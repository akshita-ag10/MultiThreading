import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class MyThread extends Thread{
    String name;
    MyThread(String name){
        this.name = name;
    }
    @Override
    public void run(){
        try{
            System.out.println("Executing Task1 of " + name + " ..");
            Thread.sleep(5000);

            System.out.println(Thread.currentThread().getName());

            System.out.println("Executing Task2 of " + name + " ..");
            Thread.sleep(3000);


        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }

    }
}

public class Threading1 {
    public static void main(String[] args) throws ExecutionException, InterruptedException {

        MyThread t1 = new MyThread("T1");
        t1.start();

        MyThread t2 = new MyThread("T2");
        t2.start();

        t1.join();
        t2.join();
        System.out.println("resume main thread.");

        //Need a result back? Use a Callable and a pool.
        ExecutorService threadPool = Executors.newFixedThreadPool(2); //cretes to threads
        Future<Integer> price = threadPool.submit(()->{return 250*3;}); //implementing Callable interface
        System.out.println(price.get());
        threadPool.shutdown();

        //above lambda expression is equal to below
//        Callable<Integer> task = new Callable<Integer>() {
//            @Override
//            public Integer call() {
//                return 250 * 3;
//            }
//        };
//
//        Future<Integer> price = threadPool.submit(task);


        //Does not Need a result back? Use a Runnable and a pool.
        ExecutorService threadPool2 = Executors.newFixedThreadPool(3);
        Future<?> ans = threadPool2.submit(()-> System.out.println("executing Runnable interface."));
        //System.out.println(ans.get()); // just trying, we don't need to assing the output of above statement to any variable b/c Runnable task don't return anything
        threadPool2.shutdown();


        //I keep the task separate from the thread with a Runnable or Callable,
        // and in real code I give the task to a pool rather than creating threads by hand.

    }
}
