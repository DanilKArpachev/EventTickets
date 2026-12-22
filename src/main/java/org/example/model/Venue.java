package org.example.model;

/** Площадка: размер зала задаёт количество мест. */
public class Venue extends BaseEntity {

    private final String name;
    private final String city;
    private final String address;
    private final int rows;
    private final int seatsPerRow;

    public Venue(int id, String name, String city, String address, int rows, int seatsPerRow) {
        super(id);
        this.name = name;
        this.city = city;
        this.address = address;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
    }

    public String getName() { return name; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
    public int getRows() { return rows; }
    public int getSeatsPerRow() { return seatsPerRow; }

    @Override
    public String toString() { return name + ", " + city; }
}
