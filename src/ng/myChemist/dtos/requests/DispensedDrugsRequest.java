package ng.myChemist.dtos.requests;

import java.math.BigDecimal;
import java.time.YearMonth;

public class DispensedDrugsRequest {
    private long batchID;
    private long drugID;
    private int quantity;
    private BigDecimal totalPrice;
    private String drugName;
    private String brand;
    private String userName;
    private YearMonth expiryDate;

    public YearMonth getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(YearMonth expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public long getBatchID() {
        return batchID;
    }

    public void setBatchID(long batchID) {
        this.batchID = batchID;
    }

    public long getDrugID() {
        return drugID;
    }

    public void setDrugID(long drugID) {
        this.drugID = drugID;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    @Override
    public String toString() {
        return "DispensedDrugsRequest{" +
                "batchID=" + batchID +
                ", drugID=" + drugID +
                ", quantity=" + quantity +
                ", totalPrice=" + totalPrice +
                ", drugName='" + drugName + '\'' +
                ", brand='" + brand + '\'' +
                ", userName='" + userName + '\'' +
                '}';
    }
}
