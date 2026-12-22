import seatline.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

public class Incident01Tests {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    /**
     * Управляемый барьер: оба потока читают available() до того,
     * как любой из них вызовет take().
     */
    private static class BarrierSeatInventory extends SeatInventory {
        private final CyclicBarrier barrier = new CyclicBarrier(2);

        BarrierSeatInventory(int remaining) {
            super(remaining);
        }

        @Override
        public int available() {
            int value = super.available();
            try {
                barrier.await(500, TimeUnit.MILLISECONDS);
            } catch (Exception ignored) {
                // Если исправленный код не вызывает available() или потоки идут последовательно
            }
            return value;
        }
    }

    public static void main(String[] args) throws Exception {
        SeatInventory inventory = new BarrierSeatInventory(1);
        PaymentLog payments = new PaymentLog();
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(inventory, payments, store);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Reservation> successes = Collections.synchronizedList(new ArrayList<>());
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        Runnable task1 = () -> {
            try {
                start.await();
                successes.add(service.book("R-CONC-1", "Alice"));
            } catch (Throwable t) {
                errors.add(t);
            }
        };
        Runnable task2 = () -> {
            try {
                start.await();
                successes.add(service.book("R-CONC-2", "Bob"));
            } catch (Throwable t) {
                errors.add(t);
            }
        };

        Future<?> f1 = pool.submit(task1);
        Future<?> f2 = pool.submit(task2);
        start.countDown();
        f1.get(3, TimeUnit.SECONDS);
        f2.get(3, TimeUnit.SECONDS);
        pool.shutdown();

        System.out.println("Successes: " + successes.size()
                + ", Errors: " + errors.size()
                + ", Available: " + inventory.available()
                + ", Payments: " + payments.entries().size()
                + ", Reservations: " + store.all().size());

        check(successes.size() == 1, "Ожидалось ровно 1 успешное бронирование, получено: " + successes.size());
        check(errors.size() == 1 && errors.get(0) instanceof IllegalStateException,
                "Ожидался 1 отказ IllegalStateException, получено: " + errors);
        check(inventory.available() == 0, "Остаток должен быть 0, получено: " + inventory.available());
        check(payments.entries().size() == 1, "Ожидалось 1 списание, получено: " + payments.entries().size());
        check(store.all().size() == 1, "Ожидалась 1 запись брони, получено: " + store.all().size());

        System.out.println("PASS: SL-01 concurrent last seat booking");
    }
}
