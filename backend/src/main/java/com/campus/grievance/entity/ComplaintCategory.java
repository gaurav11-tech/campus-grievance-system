package com.campus.grievance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "complaint_categories")
public class ComplaintCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 255)
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "default_department_id", nullable = false)
    private Department defaultDepartment;

    @Column(name = "default_sla_days", nullable = false)
    private Integer defaultSlaDays = 5;

    public ComplaintCategory() {}

    public ComplaintCategory(Long id, String name, String description, Department defaultDepartment, Integer defaultSlaDays) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.defaultDepartment = defaultDepartment;
        this.defaultSlaDays = defaultSlaDays != null ? defaultSlaDays : 5;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Department getDefaultDepartment() { return defaultDepartment; }
    public void setDefaultDepartment(Department defaultDepartment) { this.defaultDepartment = defaultDepartment; }

    public Integer getDefaultSlaDays() { return defaultSlaDays; }
    public void setDefaultSlaDays(Integer defaultSlaDays) { this.defaultSlaDays = defaultSlaDays; }

    public static ComplaintCategoryBuilder builder() {
        return new ComplaintCategoryBuilder();
    }

    public static class ComplaintCategoryBuilder {
        private Long id;
        private String name;
        private String description;
        private Department defaultDepartment;
        private Integer defaultSlaDays = 5;

        public ComplaintCategoryBuilder id(Long id) { this.id = id; return this; }
        public ComplaintCategoryBuilder name(String name) { this.name = name; return this; }
        public ComplaintCategoryBuilder description(String description) { this.description = description; return this; }
        public ComplaintCategoryBuilder defaultDepartment(Department defaultDepartment) { this.defaultDepartment = defaultDepartment; return this; }
        public ComplaintCategoryBuilder defaultSlaDays(Integer defaultSlaDays) { this.defaultSlaDays = defaultSlaDays; return this; }

        public ComplaintCategory build() {
            return new ComplaintCategory(id, name, description, defaultDepartment, defaultSlaDays);
        }
    }
}
