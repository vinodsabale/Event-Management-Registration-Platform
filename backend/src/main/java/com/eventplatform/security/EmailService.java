package com.eventplatform.security;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class EmailService {
 private final JavaMailSender sender; private final String from;
 public EmailService(JavaMailSender sender,@Value("${app.mail.from:no-reply@example.com}") String from){this.sender=sender;this.from=from;}
 public void send(String to,String subject,String body){SimpleMailMessage m=new SimpleMailMessage();m.setFrom(from);m.setTo(to);m.setSubject(subject);m.setText(body);sender.send(m);}
}
