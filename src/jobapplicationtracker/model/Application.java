package jobapplicationtracker.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One row of the applications table (plus the company name from the join).
 */
public class Application {

    private int id;
    private int companyId;
    private String companyName;       // from companies.name (read only)
    private String role;
    private LocalDate applicationDate;
    private String status;            // Applied, Interviewing, Offer, Rejected
    private String jobUrl;
    private String notes;
    private LocalDateTime updatedAt;  // set by the database

    public Application() {
    }

    public int getId()                      { return id; }
    public int getCompanyId()               { return companyId; }
    public String getCompanyName()          { return companyName; }
    public String getRole()                 { return role; }
    public LocalDate getApplicationDate()   { return applicationDate; }
    public String getStatus()               { return status; }
    public String getJobUrl()               { return jobUrl; }
    public String getNotes()                { return notes; }
    public LocalDateTime getUpdatedAt()     { return updatedAt; }

    public void setId(int id)                           { this.id = id; }
    public void setCompanyId(int companyId)             { this.companyId = companyId; }
    public void setCompanyName(String companyName)      { this.companyName = companyName; }
    public void setRole(String role)                    { this.role = role; }
    public void setApplicationDate(LocalDate date)      { this.applicationDate = date; }
    public void setStatus(String status)                { this.status = status; }
    public void setJobUrl(String jobUrl)                { this.jobUrl = jobUrl; }
    public void setNotes(String notes)                  { this.notes = notes; }
    public void setUpdatedAt(LocalDateTime updatedAt)   { this.updatedAt = updatedAt; }
}