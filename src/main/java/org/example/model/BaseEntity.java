package org.example.model;

/** Общий предок всех сущностей с ID: две сущности одного класса равны, если равны их ID. */
public abstract class BaseEntity {

    private final int id;

    protected BaseEntity(int id) {
        this.id = id;
    }

    public int getId() { return id; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id != 0 && id == ((BaseEntity) o).id;   // 0 = ещё не сохранено в базу
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
