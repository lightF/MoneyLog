package com.work.Service;

import com.work.domain.Work;
import com.work.mapper.WorkMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkServiceSignupTest {

    @Mock
    private WorkMapper workMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private WorkService workService;

    @BeforeEach
    void setUp() {
        workService = new WorkService(workMapper, new LoginValidator(), passwordEncoder);
    }

    @Test
    void signupNormalizesIdAndStoresOnlyEncodedPassword() {
        when(workMapper.countByLoginId("user_01")).thenReturn(0);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(workMapper.insert(any(Work.class))).thenReturn(1);

        workService.signup("  user_01  ", "password123", "password123");

        ArgumentCaptor<Work> captor = ArgumentCaptor.forClass(Work.class);
        verify(workMapper).insert(captor.capture());
        assertEquals("user_01", captor.getValue().getLoginId());
        assertEquals("encoded-password", captor.getValue().getPassword());
    }

    @Test
    void signupRejectsDuplicateId() {
        when(workMapper.countByLoginId("user_01")).thenReturn(1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> workService.signup("user_01", "password123", "password123"));

        assertTrue(exception.getMessage().contains("이미 사용 중"));
        verify(workMapper, never()).insert(any(Work.class));
    }

    @Test
    void signupRejectsMismatchedPasswordConfirmation() {
        assertThrows(IllegalArgumentException.class,
                () -> workService.signup("user_01", "password123", "different123"));

        verify(workMapper, never()).countByLoginId("user_01");
        verify(workMapper, never()).insert(any(Work.class));
    }
}
