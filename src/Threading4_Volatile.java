/*
1. Visibility Problem**

When multiple threads access a shared variable, one thread's changes might not be visible to another thread.
in the below code, if variable 'running' is not volatile,

- Main thread changes `running` to `false`.
- Worker thread might continue seeing the old value `true`.
- This happens because Java/CPU optimizations can affect how updates are observed.

**Why does this visibility problem happen?**
To understand this, we need to understand how threads interact with memory.
A simplified mental model:
- Main memory stores the shared variable.
- CPU cores may use registers and caches to work with data efficiently.
- Compilers and CPUs may optimize execution.
Suppose the worker thread reads running = true.
-> It might reuse a previously read value rather than repeatedly observing the update made by the main thread.
-> If the variable is not volatile, there is no surety that updates made by one thread will be visible to other threads.
This is called a **Visibility Problem**.

#2. What is volatile?
`volatile` is a Java keyword that guarantees visibility
of updates to a shared variable across threads and provides memory-ordering guarantees.

for volatile variable, when one thread updates `running`, other threads reading it will observe the properly updated value.

Use case: Implementing a shared stop flag.

#3. What volatile guarantees
- **Visibility:** Changes made by one thread are visible to other threads.
- **Ordering:** Establishes memory-ordering guarantees between volatile writes and subsequent reads.

#4. What volatile does NOT guarantee
- Volatile does not guarantee atomicity.

Example:
```
volatile int count = 0;
count++;
```

`count++` involves three operations:
 Read current value ->  Increment value ->  Write updated value.

Two threads can read the same value and overwrite each other's updates.
This causes a race condition.

Solutions for race condition:
- `AtomicInteger` → Atomic operations on a variable.
- `synchronized` → Mutual exclusion for critical sections.

Example:
```
AtomicInteger count = new AtomicInteger(0);
count.incrementAndGet();
```
incrementAndGet() performs the increment atomically.

# 5. volatile vs AtomicInteger vs synchronized**

| Feature          | volatile | AtomicInteger | synchronized      |
| ---------------- | -------- | ------------- | ----------------- |
| Visibility       | Yes      | Yes           | Yes               |
| Atomic increment | No       | Yes           | Yes, if protected |
| Mutual exclusion | No       | No            | Yes               |
| Memory ordering  | Yes      | Yes           | Yes               |

# 6. Happens-before relationship
Happens-before is a rule in Java's Memory Model that establishes
when one thread's actions are guaranteed to be visible to another thread.

Important rules:
| Rule         | Explanation                                                                                  |
| ------------ | -------------------------------------------------------------------------------------------- |
| Same thread  | Earlier statements happen-before later statements.                                           |
| synchronized | Releasing a lock happens-before another thread acquires the same lock.                       |
| volatile     | Writing a volatile variable happens-before a subsequent read that observes that write.       |
| start()      | Actions before `start()` happen-before actions in the newly started thread.                  |
| join()       | All actions of a thread happen-before another thread successfully returns from its `join()`. |

# 7. interrupt() vs volatile**

| interrupt()                                                            | volatile                                        |
| ---------------------------------------------------------------------- | ----------------------------------------------- |
| Sends interruption request.                                            | Provides visibility of shared variable updates. |
| Sets interrupt status flag.                                            | Updates a shared variable.                      |
| Can wake sleeping/waiting threads when the operation is interruptible. | Cannot wake sleeping threads.                   |
| Thread must handle interruption.                                       | Thread must check the variable.                 |

# 8. Summary**

1. **Visibility:** One thread must be able to see another thread's updates.
2. **volatile:** Guarantees visibility and ordering, not atomicity.
3. **AtomicInteger:** Provides atomic operations such as `incrementAndGet()`.
4. **synchronized:** Provides mutual exclusion and visibility.
5. **Happens-before:** Establishes guarantees about visibility and ordering between threads.
6. **volatile stop flag:** A common way to request graceful termination of a worker thread.

**Remember this one-liner:**

- `volatile` → Visibility
- `AtomicInteger` → Atomic operations
- `synchronized` → Mutual exclusion + visibility
- `interrupt()` → Cooperative interruption request
*
* */


public class Threading4_Volatile {
    public static void main(String[] args) {
        WorkerTask task = new WorkerTask();
        Thread t1 = new Thread(task);
        t1.start();

        task.stop();


    }
}

class WorkerTask implements Runnable{
//    private volatile boolean running = true;
    private boolean running = true;

    @Override
    public void run(){
        while(running){
            System.out.println("processing order..");
        }
        System.out.println("worker stopped.");

    }

    public void stop(){
        running = false;
    }
}



