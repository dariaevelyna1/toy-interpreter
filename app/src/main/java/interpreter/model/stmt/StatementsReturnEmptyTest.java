package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StatementsReturnEmptyTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void a2StatementsReturnEmpty() throws MyException {
        assertTrue(new VarDeclStmt("v", new IntType()).execute(state).isEmpty());
        assertTrue(new AssignStmt("v", new ValueExp(new IntValue(2))).execute(state).isEmpty());
        assertTrue(new PrintStmt(new VarExp("v")).execute(state).isEmpty());
        assertTrue(new NopStmt().execute(state).isEmpty());
        assertTrue(new CompStmt(new NopStmt(), new NopStmt()).execute(state).isEmpty());
        assertTrue(new IfStmt(new ValueExp(new BoolValue(true)),
                new NopStmt(), new NopStmt()).execute(state).isEmpty());
    }

    @Test
    void a4StatementsReturnEmpty() throws MyException {
        new VarDeclStmt("r", new RefType(new IntType())).execute(state);
        assertTrue(new NewStmt("r", new ValueExp(new IntValue(5))).execute(state).isEmpty());
        assertTrue(new WriteHeapStmt("r", new ValueExp(new IntValue(6))).execute(state).isEmpty());
        assertTrue(new WhileStmt(new ValueExp(new BoolValue(false)),
                new NopStmt()).execute(state).isEmpty());
    }
}