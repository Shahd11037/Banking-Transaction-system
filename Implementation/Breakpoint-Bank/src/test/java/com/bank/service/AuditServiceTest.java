package com.bank.service;

import com.bank.dao.AuditLogDAO;
import com.bank.model.AuditLog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditLogDAO auditLogDAO;
    @Mock
    private Connection connection;

    @Test
    void logsNormalSuspiciousFailedAndHandlesDbErrorsGracefully() throws Exception {
        AuditService service = new AuditService(auditLogDAO);

        service.log("alice", "DEPOSIT", "Deposited 100", "ACC1", AuditService.FLAG_NORMAL);
        service.log("", "FRAUD_ALERT", "High amount", "ACC1", AuditService.FLAG_SUSPICIOUS);
        service.log(connection, "bob", "LOGIN_FAILED", "Bad pass", null, AuditService.FLAG_FAILED);

        verify(auditLogDAO, times(2)).insert(any(AuditLog.class));
        verify(auditLogDAO).insert(eq(connection), any(AuditLog.class));

        doThrow(new SQLException("DB down")).when(auditLogDAO).insert(any(AuditLog.class));
        assertDoesNotThrow(() -> service.log("alice", "TEST", "details", "ACC1", null));

        AuditLog log = new AuditLog(1, "alice", "DEPOSIT", "ok", "ACC1", "NORMAL", LocalDateTime.now());
        when(auditLogDAO.findAll()).thenReturn(List.of(log));
        when(auditLogDAO.findByAccountNumber("ACC1")).thenReturn(List.of(log));
        assertEquals(1, service.getAllLogs().size());
        assertEquals(1, service.getLogsForAccount("ACC1").size());
    }
}
