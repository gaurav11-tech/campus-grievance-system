package com.campus.grievance.dto;

import java.time.LocalDateTime;

public class DepartmentDto {
    private Long id;
    private String name;
    private String description;
    private String contactEmail;
    private LocalDateTime createdAt;

    public DepartmentDto() {}

    public DepartmentDto(Long id, String name, String description, String contactEmail, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.contactEmail = contactEmail;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static DepartmentDtoBuilder builder() {
        return new DepartmentDtoBuilder();
    }

    public static class DepartmentDtoBuilder {
        private Long id;
        private String name;
        private String description;
        private String contactEmail;
        private LocalDateTime createdAt;

        public DepartmentDtoBuilder id(Long id) { this.id = id; return this; }
        public DepartmentDtoBuilder name(String name) { this.name = name; return this; }
        public DepartmentDtoBuilder description(String description) { this.description = description; return this; }
        public DepartmentDtoBuilder contactEmail(String contactEmail) { this.contactEmail = contactEmail; return this; }
        public DepartmentDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public DepartmentDto build() {
            return new DepartmentDto(id, name, description, contactEmail, createdAt);
        }
    }
}
