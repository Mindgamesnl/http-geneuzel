package nl.beinformed;

import javax.swing.plaf.synth.SynthDesktopIconUI;
import java.util.concurrent.*;

public class TimeoutUtil {

    private static final ExecutorService timeoutPool =  Executors.newVirtualThreadPerTaskExecutor();

    public interface ThrowingProducer<T> {
        T get() throws Throwable;
    }

    public static <T> T getResultOrDie(int timeoutSeconds, ThrowingProducer<T> methodToTimeOut, Class<T> expectedType) {
        CompletableFuture<T> future = new CompletableFuture<>();

        timeoutPool.submit(() -> {
            T result;
            try {
                result = methodToTimeOut.get();
            } catch (Throwable e) {
                future.cancel(true);
                return;
            }
            future.complete(result);
        });

        try {
            T toReturn = future.get(timeoutSeconds, TimeUnit.SECONDS);
            return toReturn;
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            return null;
        }
    }

}
