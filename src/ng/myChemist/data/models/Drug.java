package ng.myChemist.data.models;


import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class Drug {
    private String drugName;
    private String brand;
    private YearMonth expiryDate;
    private BigDecimal price;
    private long DrugID;
    private String description;
    private int quantity;
    private List<Batch> batches = new ArrayList<>();

    public long getDrugID() {
        return DrugID;
    }

    public void setDrugID(long DrugID) {
        this.DrugID = DrugID;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public List<Batch> getBatches() {
        return batches;
    }

    public void setBatches(List<Batch> batches) {
        this.batches = batches;
    }

    public void addBatch(Batch batch) {
        this.batches.add(batch);
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public YearMonth getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(YearMonth expiryDate) {
        this.expiryDate = expiryDate;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getBatchCount() {
        return batches.size();
    }

    @Override
    public String toString() {
        return "Drug{" +
                "drugName='" + drugName + '\'' +
                ", brand='" + brand + '\'' +
                ", expiryDate=" + expiryDate +
                ", price=" + price +
                ", DrugID=" + DrugID +
                ", description='" + description + '\'' +
                ", quantity=" + quantity +
                ", batches=" + batches +
                '}';
    }
}



