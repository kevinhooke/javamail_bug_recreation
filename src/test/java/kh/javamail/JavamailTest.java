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

import kh.javamail.mockstmlserver.MockSmtpServer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * <p>Unit test that recreates a known issue with the JavaMail library, documented
 * in Glassfish issue 2912 (https://github.com/eclipse-ee4j/glassfish/issues/2912) and
 * described in detail in this issue for a system that uses JavaMail:
 * https://bugzilla.zimbra.com/show_bug.cgi?id=16351 </p>
 *
 * <p>The issue is a problem with how MessagingException.toString() builds a String
 * representation of an error returned from an SMTP error server when there
 * are more recipients than are allowed by the SMTP server configuration
 * <code>smtpd_recipient_limit</code>.</p>
 *
 * <p>If you send a list of to, cc, or bcc recipients that is > that smtpd_recipient_limit
 * the server returns an error for each of the recipients beyond the configured max. The
 * JavaMail handles the list of errors as a chain of nested exceptions. When
 * MessagingExecption.toString() is called, it walks the chain of exceptions appending
 * the tree of caused by exceptions, creating a StringBuffer that grows exponentially
 * in size, eventually resulting in an OutOfMemoryError: </p>
 *
 * <code>
 * Exception in thread "main" java.lang.OutOfMemoryError: Required array length 2147483639 + 444596310 is too large
 * 	at java.base/jdk.internal.util.ArraysSupport.hugeLength(ArraysSupport.java:752)
 * 	at java.base/jdk.internal.util.ArraysSupport.newLength(ArraysSupport.java:745)
 * 	at java.base/java.lang.AbstractStringBuilder.newCapacity(AbstractStringBuilder.java:263)
 * 	at java.base/java.lang.AbstractStringBuilder.ensureCapacityInternal(AbstractStringBuilder.java:243)
 * 	at java.base/java.lang.AbstractStringBuilder.append(AbstractStringBuilder.java:587)
 * 	at java.base/java.lang.StringBuffer.append(StringBuffer.java:313)
 * 	at javax.mail.MessagingException.toString(MessagingException.java:142)
 * 	at javax.mail.MessagingException.toString(MessagingException.java:142)
 * </code>
 *
 * <p>The nested <code>at javax.mail.MessagingException.toString(MessagingException.java:142)</code>
 * repeats in the stacktrace for as many recipients are beyond the smtpd_recipient_limit config.</p>
 */
public class JavamailTest{

    /**
     * Start an instance of SubethaSMTP server with a low value (50) for the
     * max allowed recipients. This config is important to recreate the issue
     * when a number of recipients beyond this pass is passed in an email to be
     * sent.
     */
    @BeforeAll
    public static void startMockEmailServer(){
        MockSmtpServer mock = new MockSmtpServer();
        mock.run();
    }

    //@Test
    public void testSend() throws Exception{
        sendEmail("test1@test.com", "sender@test.com", null,
                "test", "Test email");
    }

    //@Test
    public void testSend_441() throws Exception{
        sendEmail("test1@test.com", "sender@test.com", null,
                "441", "Test email with 441 error");
    }

    //@Test
    public void testSend_554() throws Exception{
        sendEmail("test1@test.com", "sender@test.com", null,
                "554", "Test emai with 554 errorl");
    }

    /**
     * Tests sending an email with 1000 BCC recipients to recreate the
     * JavaMail OutOfMemory issue.
     *
     * @throws Exception
     */
    @Test
    public void testSend_with_1000_BCCs() throws Exception{

        StringBuilder sb = new StringBuilder();
        for(int i=0; i<1000; i++){
            sb.append("a" + String.valueOf(i) + "@test.com");
            if(i<999){
                sb.append(",");
            }
        }
        String bcc = sb.toString();

        try {
            sendEmail("test1@test.com", "sender@test.com", bcc,
                    "Long bcc list", "Test email with long bcc list");
        } catch (Exception e) {
            //call MessagingException.toString() to force the bug
            System.out.println(e.toString());
            throw e;
        }
    }



    void sendEmail(String to, String from, String bcc, String subject, String body) throws Exception{
        String smtpHostServer = "localhost";
        String smtpPort = "2525";

        Properties props = System.getProperties();
        props.put("mail.smtp.host", smtpHostServer);
        props.put("mail.smtp.port", smtpPort);

        Session session = Session.getInstance(props, null);
        MimeMessage msg = new MimeMessage(session);
        //set message headers
        msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
        msg.addHeader("format", "flowed");
        msg.addHeader("Content-Transfer-Encoding", "8bit");

        msg.setFrom(new InternetAddress(from, from));
        msg.setReplyTo(InternetAddress.parse(from, false));

        msg.setSubject(subject, "UTF-8");
        msg.setText(body, "UTF-8");
        msg.setSentDate(new Date());

        msg.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(to, false));

        if(bcc != null){
            msg.setRecipients(Message.RecipientType.BCC,
                    InternetAddress.parse(bcc, false));
        }

        Transport.send(msg);
    }

}