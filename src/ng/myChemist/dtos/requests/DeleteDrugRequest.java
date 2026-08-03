package ng.myChemist.dtos.requests;

public class DeleteDrugRequest {
    private long id;
    private String drugName;
    private String Drugbrand;
    private String userName;




    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public String getDrugbrand() {
        return Drugbrand;
    }

    public void setDrugbrand(String drugbrand) {
        Drugbrand = drugbrand;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
