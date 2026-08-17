
package model;

public class PowerConsumption {
    private int id;
    private String householdId;
    private String monthYear;
    private int oldIndex;
    private int newIndex;
    private int kwhUsed;

    public PowerConsumption() {
    }

    public PowerConsumption(int id, String householdId, String monthYear, int oldIndex, int newIndex, int kwhUsed) {
        this.id = id;
        this.householdId = householdId;
        this.monthYear = monthYear;
        this.oldIndex = oldIndex;
        this.newIndex = newIndex;
        this.kwhUsed = kwhUsed;
    }

    public int getId() {
        return id;
    }

    public String getHouseholdId() {
        return householdId;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public int getOldIndex() {
        return oldIndex;
    }

    public int getNewIndex() {
        return newIndex;
    }

    public int getKwhUsed() {
        return kwhUsed;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setHouseholdId(String householdId) {
        this.householdId = householdId;
    }

    public void setMonthYear(String monthYear) {
        this.monthYear = monthYear;
    }

    public void setOldIndex(int oldIndex) {
        this.oldIndex = oldIndex;
    }

    public void setNewIndex(int newIndex) {
        this.newIndex = newIndex;
    }

    public void setKwhUsed(int kwhUsed) {
        this.kwhUsed = kwhUsed;
    }
    
    
}
