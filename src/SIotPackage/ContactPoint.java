package SIotPackage;

public class ContactPoint implements Comparable<ContactPoint>{
    public final int timeFrom, timeTo, duration;
    public final double distance;
    public final Session one, two;

    public ContactPoint(Session one_, Session two_){
        one = one_;
        two = two_;
        timeFrom = Math.max(one.timeFrom, two.timeFrom);
        timeTo = Math.min(one.timeTo, two.timeTo);
        duration = timeTo - timeFrom;
        distance = Math.hypot((double) one.inX-two.inX, (double) one.inY-two.inY);
    }
    public String getCSV(){
        return one.of+","+two.of+","+one.timeFrom+","+one.timeTo+","+two.timeFrom+","+two.timeTo+","+timeFrom+","+timeTo+","+duration+","+distance;
    }
    public static boolean isContact(Session s1, Session s2, int timeWindow, double radius){
        return (Math.max(0, Math.min(s1.timeTo, s2.timeTo) - Math.max(s1.timeFrom, s2.timeFrom)) >= timeWindow ) &&
        (Math.hypot((double) s1.inX-s2.inX, (double) s1.inY-s2.inY) <= radius);
    }

    @Override
    public int compareTo(ContactPoint o) {
        if(timeFrom > o.timeFrom) return 1;
        else if (timeFrom < o.timeFrom) return -1;
        return 0;
        }
    }


