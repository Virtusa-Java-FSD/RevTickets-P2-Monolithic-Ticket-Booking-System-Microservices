package com.revtickets.auth.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "otp_verifications")
@org.springframework.data.annotation.TypeAlias("com.revtickets.model.OtpVerification")
@Data
@NoArgsConstructor
public class OtpLog {
    @Id
    private String id;
    
    private String email;
    private String otp;
    private boolean verified;
    private String status;
    
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    
    public OtpLog(String email, String otp, String status) {
        this.email = email;
        this.otp = otp;
        this.status = status;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusMinutes(5);
        this.verified = "VERIFIED".equals(status);
    }
}
