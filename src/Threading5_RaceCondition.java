public class Threading5_RaceCondition {
    public static void main(String[] args) {
        BookingTask bt = new BookingTask();
        Thread Ravi = new Thread(bt); //both Ravi and Akshi must share same task so that they are accessing the same instance variable (seatAvailable)
        Thread Akshi = new Thread(bt);
        Ravi.start();
        Akshi.start();

    }
}

class BookingTask implements Runnable{
    int seatAvailable=1;

    @Override
    public void run(){
        boolean booked = bookSeat();
        if (booked) {
            System.out.println("booked for " + Thread.currentThread().getName() );
        }else{
            System.out.println("not booked for " + Thread.currentThread().getName());
        }
    }
    public synchronized boolean bookSeat(){
        if(seatAvailable>0){
            seatAvailable--;
            return true;
        }
        return false;
    }

    //seatAvailable-- is not an atomic operation.
    //volatile alone will not solve this problem because it does not make compound operations atomic.
    //synchronized protects the entire check-and-decrement critical section.

    //no need to use volatile here, b/c lock already guarantees visibility.
    //since we are using syncronized at bookSeat() method, the read and write operations will occur in order
    // and changes made by one thread will be read (be visible to ) by other thread
    // that will enter the critical section after this.

    /*
    Remember :
    Feature	                            volatile	            synchronized
    Visibility	                        Yes	                    Yes
    Atomic increment/decrement	        No	                    Yes, when protected by the same lock
    Mutual exclusion	                No	                    Yes
    * */

}

