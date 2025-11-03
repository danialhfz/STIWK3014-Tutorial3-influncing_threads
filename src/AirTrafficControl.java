class Runway {

    public synchronized void useRunway(String flightName) {
        System.out.println(flightName + " requesting runway access...");

        try {
            System.out.println(flightName + " is taking off...");
            Thread.sleep(2000); // simulate takeoff time
            System.out.println(flightName + " has left the runway.");
        } catch (InterruptedException e) {
            System.out.println(flightName + " interrupted during takeoff! Redirecting...");
        }
    }
}

class Airplane extends Thread {
    private Runway runway;
    private boolean interruptedFlag = false;

    public Airplane(String name, Runway runway) {
        super(name);
        this.runway = runway;
    }

    @Override
    public void run() {
        if (Thread.interrupted() || interruptedFlag) {
            System.out.println(getName() + " cannot take off (interrupted before starting)");
            return;
        }
        runway.useRunway(getName());
    }

    @Override
    public void interrupt() {
        interruptedFlag = true;
        super.interrupt();
    }
}

public class AirTrafficControl {
    public static void main(String[] args) {

        Runway runway = new Runway();

        Airplane flight1 = new Airplane("Flight MAS01 EL-MARIACHI (VIP)", runway);
        Airplane flight2 = new Airplane("Flight MAS02 EUDORA (Normal)", runway);
        Airplane flight3 = new Airplane("Flight MAS03 DEJAVU (Normal)", runway);
        Airplane flight4 = new Airplane("Flight MAS04 UTOPIA (Low Priority)", runway);


        flight1.setPriority(Thread.MAX_PRIORITY);
        flight2.setPriority(Thread.NORM_PRIORITY);
        flight3.setPriority(Thread.NORM_PRIORITY);
        flight4.setPriority(Thread.MIN_PRIORITY);

        System.out.println("Control Tower: Preparing for takeoff operations...\n");


        flight1.start();
        flight2.start();
        flight3.start();
        flight4.start();

        try {
            flight1.join();
            flight2.join();
            flight3.join();

            System.out.println("\n⚠️ BAD WEATHER ALERT!");
            System.out.println("Control Tower: Interrupting Flight MAS04 UTOPIA due to heavy rain!");
            flight4.interrupt();

            flight4.join();

        } catch (InterruptedException e) {
            System.out.println("Control Tower interrupted!");
        }

        System.out.println("\n✅ All flights completed. Control Tower closing operations.");
    }
}
