
public abstract class Worker {
    private final String name;

    private static final int SALARY_PER_HOUR = 300;

    private double shiftEnd;
    private double busyUntil;

    private int shiftHours;
    private int fine;

    public Worker(String name) {
        this.name = name;
        this.shiftEnd = 0;
        this.busyUntil = 0;
        this.shiftHours = 0;
        this.fine = 0;
    }

    public String getName() {
        return name;
    }

    public double getBusyUntil() {
        return busyUntil;
    }

    public void setBusyUntil(double time) {
        busyUntil = time;
    }

    public double getShiftEnd() {
        return shiftEnd;
    }

    public boolean isOnShift() {
        return shiftHours > 0;
    }

    public void startShift(int hours, double currentTime) {
        if (hours <= 0) {
            throw new IllegalArgumentException(
                "Смена должна быть положительной"
            );
        }

        if (currentTime < busyUntil) {
            throw new IllegalStateException(
                "Работник еще занят"
            );
        }

        if (isOnShift()) {
            throw new IllegalStateException(
                "Работник уже находится на смене"
            );
        }

        shiftHours = hours;
        shiftEnd = currentTime + hours * 60.0;

        System.out.println(
            name + " начал смену на " + hours + " часов."
        );
    }

    public boolean canWork(double start, double duration) {
        return isOnShift()
            && busyUntil <= start
            && start + duration <= shiftEnd;
    }

    public int finishShift(double currentTime) {
        if (!isOnShift()) {
            throw new IllegalStateException(
                "Нет активной смены"
            );
        }

        if (currentTime < shiftEnd || currentTime < busyUntil) {
            throw new IllegalStateException(
                "Смена еще не закончилась"
            );
        }

        int salary = shiftHours * SALARY_PER_HOUR - fine;

        shiftHours = 0;
        shiftEnd = 0;
        fine = 0;

        System.out.println(
            name + " получил " + salary + " рублей."
        );

        return salary;
    }

    public void addFine(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException(
                "Штраф не может быть отрицательным"
            );
        }

        fine += amount;
    }

    public abstract double work(Order order);
}
