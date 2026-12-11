package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        IStmt body = new AssignStmt("v", new ValueExp(new IntValue(32)));

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());                  // a new id
        assertSame(parent.getHeap(), child.getHeap());                   // shared
        assertSame(parent.getOut(), child.getOut());                     // shared
        assertSame(parent.getFileTable(), child.getFileTable());         // shared
        assertNotSame(parent.getSymTable(), child.getSymTable());        // a copy
        assertNotSame(parent.getExeStack(), child.getExeStack());        // its own stack

        child.oneStep();                                                 // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v")); // the parent does not see it
    }
}