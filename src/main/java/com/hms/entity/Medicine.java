package com.hms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "MEDICINE")
public class Medicine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int medicineId;

    @NotBlank(message = "Medicine name is required")
    @Column(nullable = false, unique = true)
    private String name;

    @Min(value = 0, message = "Stock cannot be negative")
    private int stockQuantity;

    @DecimalMin(value = "0.0", message = "Unit price cannot be negative")
    private double unitPrice;

    @Min(value = 0, message = "Reorder level cannot be negative")
    private int reorderLevel;

    public Medicine() { }
    public Medicine(int medicineId, String name, int stockQuantity, double unitPrice, int reorderLevel) {
        this.medicineId = medicineId;
        this.name = name;
        this.stockQuantity = stockQuantity;
        this.unitPrice = unitPrice;
        this.reorderLevel = reorderLevel;
    }
    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    @Override public String toString() {
        return "Medicine [medicineId=" + medicineId + ", name=" + name + ", stockQuantity=" + stockQuantity
                + ", unitPrice=" + unitPrice + ", reorderLevel=" + reorderLevel + "]";
    }
}
