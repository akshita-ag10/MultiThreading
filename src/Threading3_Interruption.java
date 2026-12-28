/*so, interrupt is just a flag, it does not interrupt the running code of a thread,
  we need to have a check for the flag in our code whenever we can,
  such that our thread run doesn't stop abruptly?

  and interrupt flag only works on its own when the thread is sleeping or waiting.
  for blocked state its diff.

  Yes! Your understanding is almost completely correct.
  Let's refine two points to make your concept technically accurate.

  1. Does interrupt() interrupt the currently running code?
  For normal code execution, **yes, it only sets the interrupt flag.
  It does not forcibly interrupt or terminate the executing code.

//    For example:
//    while (!Thread.currentThread().isInterrupted()) {
//        processOrder();
//    }

    Here, we periodically check the interrupt flag. if another thread calls: worker.interrupt();
    The flag becomes `true`, and the loop exits at the next check.
    This allows the thread to terminate gracefully.
    You don't necessarily need to check the flag after every statement.
    You should check it at appropriate points, particularly between independent tasks or during long-running operations.

    2. Does the interrupt flag work automatically during sleeping, waiting or blocking?
    There is a slight distinction here.

| Thread state                     | What happens when interrupted?                                                  |
| -------------------------------- | --------------------------------------------------------------------------------|
| Running normal code              | Flag becomes `true`. Code continues executing.                                  |
| `Thread.sleep()`                 | Throws `InterruptedException`; flag is cleared i.e. flag is set back to false.  |
| `Object.wait()`                  | Throws `InterruptedException`; flag is cleared.                                 |
| `Thread.join()`                  | Throws `InterruptedException`; flag is cleared.                                 |
| `InterruptibleChannel` operation | Can close the channel and throw `ClosedByInterruptException`.                   |
| `synchronized` lock acquisition  | Does not respond to interruption; thread continues waiting for the lock.        |

So, interruption does not automatically stop every blocked thread. It depends on the operation.

    3. One important thing to remember

    Consider this example:
    while (!Thread.currentThread().isInterrupted()) {

        try {
            processOrder();

            Thread.sleep(1000);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        }

    }

    Why do we restore the interrupt flag inside the catch block?
    Because:
    1. Thread receives an interrupt request while sleeping.
    2. `sleep()` throws `InterruptedException`.
    3. Java clears the interrupt flag.
    4. We restore it using `interrupt()`.
    5. The while condition detects the flag and exits.

    4. Final mental model : Think of interrupt() as a polite stop request.

    Normal execution : Interrupt request → Flag becomes true → Your code checks flag → Thread exits.
    Sleeping / interruptible waiting : Interrupt request → Operation wakes up → `InterruptedException` → Your code handles it.
    Uninterruptible blocking : Interrupt request → Flag becomes true → Thread may remain blocked until the operation completes.

One interview-ready statement:
"Java interruption is a cooperative cancellation mechanism.
For normal execution, it sets the interrupt status, which the application code must check.
For interruptible blocking operations, it can wake the thread by throwing an InterruptedException.
It never forcibly kills a thread."

* */

class MyThread2 extends Thread{

    @Override
    public void run() {

        while(Thread.currentThread().isInterrupted()==false){ //- isInterrupted() checks whether an interruption request has been received.

            try{
                System.out.println("processing orders...");
                Thread.sleep(3000);
            }catch(InterruptedException e){
                //- Thread.currentThread().interrupt() restores the interrupt flag after InterruptedException clears it.
                Thread.currentThread().interrupt();
            }
            System.out.println("Thread stopped gracefully!");

        }
    }
}


public class Threading3_Interruption {

    public static void main(String[] args) {

        MyThread2 t1 = new MyThread2();
        t1.start();

        t1.interrupt();
        //now there could be 2 scenarios-
        //Scenario A: Interrupt arrives before the worker starts executing its run() code
        //Scenario B: Worker starts executing before the interrupt arrives

    }

}
