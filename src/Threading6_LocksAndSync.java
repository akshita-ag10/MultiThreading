public class Threading6_LocksAndSync {
    public static void main(String[] args) {

    }
}

class TicketCounter{
    int seats;
    private final Object lock = new Object();

    TicketCounter(int seats){
        this.seats = seats;
    }

    public boolean book(){
        synchronized (lock){
            if(seats>0){
                seats--;
                return true;
            }else{
                return false;
            }
        }
    }

    public int remaining(){
        synchronized (lock){
            return seats;
        }
    }


}
/*
(Note: Unlike synchronized, explicit locks from java.util.concurrent.locks such as ReentrantLock
 are not released automatically and require a manual lock.unlock() inside a finally block.)
* */

//When a lock guards a variable, all accesses to that variable should follow the same locking discipline.
