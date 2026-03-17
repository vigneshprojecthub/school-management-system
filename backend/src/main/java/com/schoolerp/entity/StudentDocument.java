package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="student_documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentDocument {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @Column(name="document_type", nullable=false) private String documentType;
    @Column(name="file_path",     nullable=false) private String filePath;
    @Column(name="original_name")                private String originalName;
    @Builder.Default private boolean verified = false;
    @Column(name="uploaded_at")                  private LocalDateTime uploadedAt;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="uploaded_by")
    private User uploadedBy;
    @PrePersist protected void onCreate() { uploadedAt = LocalDateTime.now(); }
}
