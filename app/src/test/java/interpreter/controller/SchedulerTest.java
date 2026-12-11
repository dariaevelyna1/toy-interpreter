package interpreter.controller;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    @TempDir
    Path dir;

    private Controller controllerFor(PrgState state) {
        return new Controller(new Repository(state, dir.resolve("log.txt").toString()), false);
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws MyException {
        PrgState finished = PrgState.of(new NopStmt());
        finished.oneStep();                                 // its stack is now empty
        PrgState running = PrgState.of(new NopStmt());

        Controller controller = controllerFor(running);
        List<PrgState> result = controller.removeCompletedPrg(new ArrayList<>(List.of(finished, running)));

        assertEquals(List.of(running), result);
    }

    @Test
    void forkExampleGivesTheExpectedResult() throws Exception {
        PrgState main = PrgState.of(Examples.ex13);
        var repo = new Repository(main, dir.resolve("log13.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));            // main thread
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());   // shared heap

        // Out = {10, 30, 32, 30}, checked without depending on the order
        List<IValue> out = main.getOut().toList();
        assertEquals(4, out.size());
        assertEquals(1, Collections.frequency(out, new IntValue(10)));
        assertEquals(2, Collections.frequency(out, new IntValue(30)));
        assertEquals(1, Collections.frequency(out, new IntValue(32)));

        // the child thread is the state left in the repository with another id
        PrgState child = null;
        for (PrgState p : repo.getPrgList()) {
            if (p.getId() != main.getId()) {
                child = p;
            }
        }
        assertNotNull(child);
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
    }

    @Test
    void garbageCollectorKeepsALocationReachableOnlyFromAChild() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        new VarDeclStmt("r", new RefType(new IntType())).execute(child);
        new NewStmt("r", new ValueExp(new IntValue(5))).execute(child);   // only the child knows address 1

        Controller controller = controllerFor(parent);

        controller.collectGarbage(List.of(parent, child));
        assertEquals(Map.of(1, new IntValue(5)), parent.getHeap().getContent());   // kept

        controller.collectGarbage(List.of(parent));
        assertTrue(parent.getHeap().getContent().isEmpty());   // without the child it is garbage
    }

    @Test
    void anErrorInAThreadReachesTheCaller() {
        // fork(print(x)) where x is not defined
        PrgState main = PrgState.of(new ForkStmt(new PrintStmt(new VarExp("x"))));
        Controller controller = controllerFor(main);
        assertThrows(ExpressionException.class, () -> controller.allStep());
    }
}