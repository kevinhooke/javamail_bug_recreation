package kh.javamail;

import java.util.Properties;
import java.io.UnsupportedEncodingException;
import java.util.Date;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.junit.jupiter.api.Test;

public class JavamailTest{

    @Test
    public void testSend() throws UnsupportedEncodingException{
        String smtpHostServer = "localhost";
        String smtpPort = "2525";
        String emailId = "test1@test.com";
        
        Properties props = System.getProperties();
        props.put("mail.smtp.host", smtpHostServer);
        props.put("mail.smtp.port", smtpPort);

        Session session = Session.getInstance(props, null);
        MimeMessage msg = new MimeMessage(session);
        //set message headers
        try {
            msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
            msg.addHeader("format", "flowed");
            msg.addHeader("Content-Transfer-Encoding", "8bit");

            msg.setFrom(new InternetAddress("test-junit-sender@test.com", "test-junit-sender@test.com"));
            msg.setReplyTo(InternetAddress.parse("test-junit-sender@test.com", false));
            msg.setSubject("error", "UTF-8");
            msg.setText("This is an email test", "UTF-8");
            msg.setSentDate(new Date());

            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse("test1@test.com", false));
            System.out.println("Message is ready");
            Transport.send(msg);  
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

}