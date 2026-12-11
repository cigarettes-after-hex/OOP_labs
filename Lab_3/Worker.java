import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public abstract class Worker {
    public static final int SECONDS_PER_HOUR = 3600;
    private static final int HOURLY_PAY = 300;

    private final String name;
    private final List<WorkPeriod> assignments = new ArrayList<>();
    private Warehouse warehouse;
    private long shiftStart;
    private long shiftEnd;
    private boolean present;
    private boolean shiftSettled = true;
    private long balance;

    protected Worker(String name) {
        this.name = name;
    }

    public final String getName() {
        return name;
    }

    public final long getBalance() {
        return balance;
    }

    final long getShiftEnd() {
        return shiftEnd;
    }

    final void assignTo(Warehouse warehouse) {
        if (this.warehouse != null) {
            throw new IllegalStateException("Работник уже прикреплён к складу");
        }
        this.warehouse = warehouse;
    }

    public final void startShift(long start, int hours) {
        if (warehouse == null) {
            throw new IllegalStateException("Сначала прикрепите работника к складу");
        }
        if (start < 0 || hours <= 0) {
            throw new IllegalArgumentException("Укажите время начала и положительную длительность смены");
        }
        if (start < shiftEnd) {
            throw new IllegalStateException("Предыдущая смена ещё продолжается");
        }
        long end = Math.addExact(start, (long) hours * SECONDS_PER_HOUR);
        finishShift(start);
        shiftStart = start;
        shiftEnd = end;
        present = attendsShift();
        shiftSettled = !present;
        if (!present) {
            balance -= missedShiftPenalty();
        }
    }

    public final void finishShift(long time) {
        if (!shiftSettled && time >= shiftEnd) {
            long hours = (shiftEnd - shiftStart) / SECONDS_PER_HOUR;
            balance += hours * HOURLY_PAY;
            shiftSettled = true;
        }
    }

    protected boolean attendsShift() {
        return true;
    }

    protected int missedShiftPenalty() {
        return 0;
    }

    public final boolean isOnShiftAt(long time) {
        return present && shiftStart <= time && time < shiftEnd;
    }

    public final boolean isBusyAt(long time) {
        for (WorkPeriod assignment : assignments) {
            if (assignment.start <= time && time < assignment.end) {
                return true;
            }
        }
        return false;
    }

    final long firstFreeTime(long earliest, long duration) {
        long start = Math.max(earliest, shiftStart);
        for (WorkPeriod assignment : assignments) {
            if (assignment.start - start >= duration) {
                break;
            }
            start = Math.max(start, assignment.end);
        }
        if (isOnShiftAt(start)) {
            return start;
        }
        return -1;
    }

    final void bookWork(long start, long end) {
        assignments.add(new WorkPeriod(start, end));
        assignments.sort(Comparator.comparingLong(period -> period.start));
    }

    private static final class WorkPeriod {
        private final long start;
        private final long end;

        private WorkPeriod(long start, long end) {
            this.start = start;
            this.end = end;
        }
    }
}
