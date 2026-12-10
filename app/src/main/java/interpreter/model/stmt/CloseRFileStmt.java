package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record CloseRFileStmt(IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (!(exp.eval(state.getSymTable(), state.getHeap()) instanceof StringValue filename)) {
            throw new StatementException("the parameter is not a string");
        }
        if (!state.getFileTable().isDefined(filename)) {
            throw new StatementException("the file is not opened");
        }
        BufferedReader reader = state.getFileTable().lookup(filename);
        try {
            reader.close();
        } catch (IOException e) {
            throw new StatementException(e.getMessage());
        }
        state.getFileTable().remove(filename);
        return Optional.empty();
    }
}