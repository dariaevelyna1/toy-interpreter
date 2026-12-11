package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConcurrencyTest {

    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> heap.allocate(new IntValue(i))));
        }                                                   // waits for all the tasks
        assertEquals(10_000, heap.getContent().size());     // no allocation is lost
    }

    @Test
    void concurrentAddsToTheListLoseNothing() {
        MyList<Integer> list = new MyList<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> list.add(i)));
        }
        assertEquals(10_000, list.size());
    }
}