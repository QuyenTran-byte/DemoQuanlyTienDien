
package model;
import java.sql.Timestamp;
public class ElectricityBill {
    private int id;
    private int consumptionId;
    private double totalAmount;
    private boolean isPaid;
    private Timestamp createdAt;

    public ElectricityBill() {
    }

    public ElectricityBill(int id, int consumptionId, double totalAmount, boolean isPaid, Timestamp createdAt) {
        this.id = id;
        this.consumptionId = consumptionId;
        this.totalAmount = totalAmount;
        this.isPaid = isPaid;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getConsumptionId() {
        return consumptionId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public boolean isIsPaid() {
        return isPaid;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setConsumptionId(int consumptionId) {
        this.consumptionId = consumptionId;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setIsPaid(boolean isPaid) {
        this.isPaid = isPaid;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    
}
