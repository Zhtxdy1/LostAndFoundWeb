package com.example.lostandfound.model;

import java.time.LocalDateTime;
import java.time.LocalDate;
/**
 * 用户实体类，对应数据库中的 users 表
 */
public class User
{
    private Integer userId;          // 用户ID（主键，自增）
    private String username;         // 姓名
    private String studentId;        // 学号/工号（唯一）
    private String department;       // 院系
    private String phone;            // 联系电话
    private String email;            // 邮箱
    private String password;         // 密码（加密存储）
    private String role;             // 角色：user / admin
    private String status;           // 状态：active / disabled
    private LocalDateTime createdAt; // 注册时间
    private String gender;           // 性别
    private LocalDate birthday;      // 出生日期
    private String hobbies;          // 个人爱好
    private String bio;              // 个人简介

    // 无参构造
    public User()
    {
    }

    // 全参构造（不含自增主键，适用于插入操作）
    // 加上新参数
    public User(String username, String studentId, String department,
                String phone, String email, String password,
                String role, String status, String gender, LocalDate birthday, String hobbies, String bio)
    {
        this.username = username;
        this.studentId = studentId;
        this.department = department;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
        this.gender = gender;
        this.birthday = birthday;
        this.hobbies = hobbies;
        this.bio = bio;
    }

    // 全参构造（含主键，适用于查询结果封装）
    // 原来的全参构造(含主键) 加上新参数
    public User(Integer userId, String username, String studentId,
                String department, String phone, String email,
                String password, String role, String status,
                LocalDateTime createdAt, String gender, LocalDate birthday, String hobbies, String bio)
    {
        this.userId = userId;
        this.username = username;
        this.studentId = studentId;
        this.department = department;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
        // 新增赋值
        this.gender = gender;
        this.birthday = birthday;
        this.hobbies = hobbies;
        this.bio = bio;
    }

    // ---- Getter & Setter ----

    public Integer getUserId()
    {
        return userId;
    }

    public void setUserId(Integer userId)
    {
        this.userId = userId;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getStudentId()
    {
        return studentId;
    }

    public void setStudentId(String studentId)
    {
        this.studentId = studentId;
    }

    public String getDepartment()
    {
        return department;
    }

    public void setDepartment(String department)
    {
        this.department = department;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }

    public String getRole()
    {
        return role;
    }

    public void setRole(String role)
    {
        this.role = role;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public LocalDateTime getCreatedAt()
    {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt)
    {
        this.createdAt = createdAt;
    }

    public String getBio()
    {
        return bio;
    }

    public void setBio(String bio)
    {
        this.bio = bio;
    }

    public String getHobbies()
    {
        return hobbies;
    }

    public void setHobbies(String hobbies)
    {
        this.hobbies = hobbies;
    }

    public LocalDate getBirthday()
    {
        return birthday;
    }

    public void setBirthday(LocalDate birthday)
    {
        this.birthday = birthday;
    }

    public String getGender()
    {
        return gender;
    }

    public void setGender(String gender)
    {
        this.gender = gender;
    }

    @Override
    public String toString()
    {
        return "User" +
                "{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", studentId='" + studentId + '\'' +
                ", department='" + department + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt+ '\'' +
                ", gender=" + gender+ '\'' +
                ", birthday=" + birthday+ '\'' +
                ", hobbies=" + hobbies+ '\'' +
                ", bio=" + bio +
                '}';
    }
}