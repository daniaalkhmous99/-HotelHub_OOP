package hotelhub.command;

import java.util.ArrayDeque;
import java.util.Deque;

import hotelhub.exception.UndoNotAllowedException;
import hotelhub.repository.AuditLog;

public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void execute(Command command) {
        command.execute();               // if this fails, nothing is recorded
        undoStack.push(command);
        redoStack.clear();               // a new command ends the redo chain
        auditLog.record("COMMAND: " + command.getDescription());
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new UndoNotAllowedException("Nothing to undo");
        }
        Command command = undoStack.peek();
        command.undo();                  // may refuse; then the command stays in the undo stack
        undoStack.pop();
        redoStack.push(command);
        auditLog.record("UNDO: " + command.getDescription());
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            throw new UndoNotAllowedException("Nothing to redo");
        }
        Command command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);
        auditLog.record("REDO: " + command.getDescription());
    }
}