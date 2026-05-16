package kh.javamail.mockstmlserver;
import org.subethamail.smtp.server.SMTPServer;

public class MockSmtpServer {
    public void run() {
        MyMessageHandlerFactory myFactory = new MyMessageHandlerFactory() ;
        SMTPServer smtpServer = new SMTPServer(myFactory);
        smtpServer.setPort(2525);
        //set max recipients to a low value, to be able to easily recreate the issue
        smtpServer.setMaxRecipients(50);
        smtpServer.start();
    }
}
