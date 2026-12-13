package SIotPackage;

import java.util.List;

public class Session implements Comparable<Session>{
    public final int timeFrom, timeTo, of, inX, inY;
    public boolean tracked, explored;

    public Session(List<String> entry){
        timeFrom = (int) Double.parseDouble(entry.get(0)); // timestamp_start
        timeTo = (int) Double.parseDouble(entry.get(1)); // timestamp_end
        of = (int)Double.parseDouble(entry.get(2)); // user_id
        inX = (int)(Double.parseDouble(entry.get(3))*10000000); // x
        inY = (int)(Double.parseDouble(entry.get(4))*10000000);  // y
        tracked = false;
        explored = false;
    }
    public Session(Session s, int end) {
        timeFrom = s.timeFrom; timeTo = end; of = s.of; inX = s.inX; inY = s.inY;
    }
    public Session(Session s, boolean tracked_, boolean explored_, boolean quarantined_){
        timeFrom = s.timeFrom;
        timeTo = s.timeTo;
        of = s.of;
        inX = s.inX;
        inY = s.inY;
        tracked = tracked_;
        explored = explored_;
    }
    @Override
    public boolean equals(Object o){
        if(o == this) return true;
        if(! (o instanceof Session)) return false;
        Session ss = (Session)o;
        return (timeFrom == ss.timeFrom) && (timeTo == ss.timeTo) &&
        (of == ss.of) && (inX == ss.inX) && (inY == ss.inY);
    }
    @Override
    public int hashCode() { return java.util.Objects.hash(timeFrom, timeTo, of, inX, inY); }
    @Override
    public int compareTo(Session o) {
        if(timeFrom > o.timeFrom) return 1;
        else if (timeFrom < o.timeFrom) return -1;
        return 0;
    }
}
