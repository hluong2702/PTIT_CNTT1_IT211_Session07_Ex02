package org.example.ptit_cntt1_it211_session07_ex2.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;


@Aspect
@Component
public class SecurityAspect {

    private String currentUserRole = "VIP";

    @Before("execution(* org.example.ptit_cntt1_it211_session07_ex2.service.ProductService.add*(..))")
    public void verifyUser(JoinPoint joinPoint) {
        if (!"ADMIN".equals(currentUserRole)) {
            String methodName = joinPoint.getSignature().getName();
            throw new AccessDeniedException(
                    "Bạn không có quyền truy cập chức năng: " + methodName
            );
        }

        System.out.println("[SecurityAspect] Xác thực thành công. Cho phép thực thi: "
                + joinPoint.getSignature().getName());
    }

    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }
}