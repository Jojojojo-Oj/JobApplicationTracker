package jobapplicationtracker.model;

/**
 * One row of the companies table.
 */
public class Company {

    private int id;
    private String name;
    private String industry;
    private String url;

    public Company() {
    }

    public Company(int id, String name, String industry, String url) {
        this.id = id;
        this.name = name;
        this.industry = industry;
        this.url = url;
    }

    public int getId()          { return id; }
    public String getName()     { return name; }
    public String getIndustry() { return industry; }
    public String getUrl()      { return url; }

    public void setId(int id)              { this.id = id; }
    public void setName(String name)       { this.name = name; }
    public void setIndustry(String value)  { this.industry = value; }
    public void setUrl(String url)         { this.url = url; }

    /** Lets a JComboBox<Company> show the company name. */
    @Override
    public String toString() {
        return name;
    }
}