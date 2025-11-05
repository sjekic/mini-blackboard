package miniBlackboard.util;

public final class Ids {
    private Ids(){}
    public static String fmt(char p, int n){
        return String.format("%c%04d",p,n);
    }
}
