// Our own random number generator (linear congruential generator)
public class MyRandom {
    long seed;

    public MyRandom(long seed) { this.seed = seed; }

    // returns a number from 0 to n-1 (n up to 32768)
    public int nextInt(int n) {
        seed = (seed * 1103515245L + 12345L) % 2147483648L;
        return (int) ((seed / 65536) % n);
    }
}
