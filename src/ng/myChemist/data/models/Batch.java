package ng.myChemist.data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

public class Batch {
    private BigDecimal costPrice;
    private int quantityLeft;
    private long batchID;
    private int purchaseQuantity;
    private long drugId;
    private LocalDate purchaseDate = LocalDate.now();
    private YearMonth expiryDate;

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public int getQuantityLeft() {
        return quantityLeft;
    }

    public void setQuantityLeft(int quantityLeft) {
        this.quantityLeft = quantityLeft;
    }

    public long getBatchID() {
        return batchID;
    }

    public void setBatchID(long batchID) {
        this.batchID = batchID;
    }

    public int getPurchaseQuantity() {
        return purchaseQuantity;
    }

    public void setPurchaseQuantity(int purchaseQuantity) {
        this.purchaseQuantity = purchaseQuantity;
    }

    public long getDrugId() {
        return drugId;
    }

    public void setDrugId(long drugId) {
        this.drugId = drugId;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public YearMonth getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(YearMonth expiryDate) {
        this.expiryDate = expiryDate;
    }

    @Override
    public String toString() {
        return "Batch{" +
                "costPrice=" + costPrice +
                ", quantityLeft=" + quantityLeft +
                ", batchID=" + batchID +
                ", purchaseQuantity=" + purchaseQuantity +
                ", drugId=" + drugId +
                ", purchaseDate=" + purchaseDate +
                ", expiryDate=" + expiryDate +
                '}';
    }
}
