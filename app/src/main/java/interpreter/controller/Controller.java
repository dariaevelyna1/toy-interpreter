package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);                      // before the step
        }

        List<Callable<Optional<PrgState>>> callList = new ArrayList<>();
        for (PrgState prg : prgList) {
            callList.add(() -> prg.oneStep());
        }

        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                Optional<PrgState> result = future.get();
                if (result.isPresent()) {
                    newPrgList.add(result.get());
                }
            } catch (ExecutionException e) {
                if (e.getCause() instanceof MyException me) {
                    throw me;
                }
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);

        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
            display(prg);
        }
        repo.setPrgList(prgList);
    }


    void collectGarbage(List<PrgState> prgList) {
        List<IValue> allValues = new ArrayList<>();
        for (PrgState prg : prgList) {
            allValues.addAll(prg.getSymTable().toMap().values());
        }
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(allValues);
        IHeap heap = prgList.getFirst().getHeap();          // one heap, shared by all threads
        heap.setContent(GarbageCollector.safeGarbageCollector(roots, heap.getContent()));
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private void display(PrgState prg) {
        if (displayFlag) {
            System.out.println(prg);
        }
    }
}