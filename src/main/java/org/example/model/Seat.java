package org.example.model;

/** Место в зале на конкретный ивент. */
public class Seat extends BaseEntity {

    private final int row;
    private final int number;
    private final SeatStatus status;

    public Seat(int id, int row, int number, SeatStatus status) {
        super(id);
        this.row = row;
        this.number = number;
        this.status = status;
    }

    public int getRow() { return row; }
    public int getNumber() { return number; }
    public SeatStatus getStatus() { return status; }

    @Override
    public String toString() { return "ряд " + row + ", место " + number; }
}
