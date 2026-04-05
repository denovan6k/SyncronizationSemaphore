

/**
 * Configuration class to toggle between busy-waiting and Thread.yield()
 */
public class Config {
    // Set to true to use Thread.yield()
    // Set to false to use pure busy-waiting (looping)
    public static final boolean ENABLE_YIELD = true;
}
