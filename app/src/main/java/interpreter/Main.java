package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<IStmt> programs = List.of(Examples.ex1, Examples.ex2, Examples.ex3, Examples.ex4, Examples.ex5, Examples.ex6,
                Examples.ex7, Examples.ex8, Examples.ex9, Examples.ex10, Examples.ex11, Examples.ex12, Examples.ex13, Examples.ex14);
        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit"));
        for (int i = 0; i < programs.size(); i++) {
            IStmt program = programs.get(i);
            var repo = new Repository(PrgState.of(program), "log" + (i + 1) + ".txt");
            var controller = new Controller(repo, true);
            menu.addCommand(new RunExampleCommand(String.valueOf(i + 1),
                    program.toString(), controller));
        }
        menu.show();
    }
}