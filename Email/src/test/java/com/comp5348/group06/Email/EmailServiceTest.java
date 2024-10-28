package com.comp5348.group06.Email;

import com.comp5348.group06.Email.dto.EmailRequest;
import com.comp5348.group06.Email.dto.EmailResponse;
import com.comp5348.group06.Email.model.Email;
import com.comp5348.group06.Email.repository.EmailRepository;
import com.comp5348.group06.Email.service.EmailService;
import com.comp5348.group06.Email.status.EmailEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailServiceTest {

    @Mock
    private EmailRepository emailRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setup() {
        // 初始化Mockito注解
        org.mockito.MockitoAnnotations.openMocks(this);
    }

    @Test
    void testProcessEmail_ShouldSendEmailSuccessfully() {
        // 模拟请求数据
        EmailRequest emailRequest = new EmailRequest(1L, "test@example.com", "recipient@example.com",
                "Delivery Notification", "Your order has been delivered.");

        // 模拟保存邮箱记录
        when(emailRepository.save(any(Email.class))).thenAnswer(invocation -> {
            Email email = invocation.getArgument(0);
            email.setEmailId(1L);
            return email;
        });

        // 执行方法
        emailService.processEmail(emailRequest);

        // 验证是否调用了RabbitMQ的消息发送
        verify(rabbitTemplate, times(2))
                .convertAndSend(eq("emailResponse.status.update"), any(EmailResponse.class));

        // 捕获发送的响应
        ArgumentCaptor<EmailResponse> responseCaptor = ArgumentCaptor.forClass(EmailResponse.class);
        verify(rabbitTemplate, times(2)).convertAndSend(anyString(), responseCaptor.capture());

        // 验证发送的响应内容
        assertEquals(EmailEnum.EmailStatus.PENDING.toString(), responseCaptor.getAllValues().get(0).getEmailStatus());
        assertEquals(EmailEnum.EmailStatus.SENT.toString(), responseCaptor.getAllValues().get(1).getEmailStatus());
    }

    @Test
    void testHandleRetryFailure_ShouldSendFailedEmailResponse() {
        // 模拟请求数据
        EmailRequest emailRequest = new EmailRequest(1L, "test@example.com", "recipient@example.com",
                "Refund Status", "Your refund request failed.");

        // 执行失败回退处理
        emailService.handleRetryFailure(emailRequest, new RuntimeException("Mocked Exception"));

        // 捕获发送的响应
        ArgumentCaptor<EmailResponse> responseCaptor = ArgumentCaptor.forClass(EmailResponse.class);
        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), responseCaptor.capture());

        // 验证响应状态为 FAILED
        EmailResponse failedResponse = responseCaptor.getValue();
        assertEquals(EmailEnum.EmailStatus.FAILED.toString(), failedResponse.getEmailStatus());
    }

    @Test
    void testSendEmailBasedOnSubject_ShouldSendCorrectEmail() {
        // 模拟请求数据
        EmailRequest emailRequest = new EmailRequest(1L, "test@example.com", "recipient@example.com",
                "Order Failure", "Your order has failed.");

        EmailResponse emailResponse = new EmailResponse(1L, null, EmailEnum.EmailStatus.PENDING.toString());

        // 执行方法
        emailService.sendEmailBasedOnSubject(emailRequest, emailResponse);

        // 验证调用了正确的发送方法
        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), eq(emailResponse));
    }
}
