package com.acmgrade.infra.persistence.entity;

import com.acmgrade.domain.shared.enums.StudentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "students")
public class StudentEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_no", nullable = false, unique = true, length = 64)
    private String studentNo;

    @Column(name = "name", nullable = false, length = 64)
    private String name;

    @Column(name = "class_name", length = 128)
    private String className;

    @Column(name = "grade", length = 64)
    private String grade;

    @Column(name = "phone", length = 32)
    private String phone;

    @Column(name = "email", length = 128)
    private String email;

    @Column(name = "codeforces_handle", length = 128)
    private String codeforcesHandle;

    @Column(name = "codeforces_user_id", length = 64)
    private String codeforcesUserId;

    @Column(name = "nowcoder_handle", length = 128)
    private String nowcoderHandle;

    @Column(name = "nowcoder_user_id", length = 64)
    private String nowcoderUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private StudentStatus status = StudentStatus.ACTIVE;
}
