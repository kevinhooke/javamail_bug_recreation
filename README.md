# JavaMail MessagingException.toString() bug recreation

Unit test that recreates a known issue with the JavaMail library, documented in Glassfish
issue [2912](https://github.com/eclipse-ee4j/glassfish/issues/2912) and
described in detail in this issue for a system that uses JavaMail:
https://bugzilla.zimbra.com/show_bug.cgi?id=16351

The issue is a problem with how `MessagingException.toString()` builds a String
representation of an error returned from an SMTP error server when there
are more recipients than are allowed by the SMTP server configuration option
`smtpd_recipient_limit`.

If you send a list of to, cc, or bcc recipients that is > that smtpd_recipient_limit
the server returns an error for each of the recipients beyond the configured max. The
JavaMail library handles the list of errors as a chain of nested exceptions. When
`MessagingExecption.toString()` is called, it walks the chain of exceptions appending
the tree of caused by exceptions, creating a StringBuffer that grows exponentially
in size, eventually resulting in an OutOfMemoryError:

```
Exception in thread "main" java.lang.OutOfMemoryError: Required array length 2147483639 + 444596310 is too large
 	at java.base/jdk.internal.util.ArraysSupport.hugeLength(ArraysSupport.java:752)
 	at java.base/jdk.internal.util.ArraysSupport.newLength(ArraysSupport.java:745)
 	at java.base/java.lang.AbstractStringBuilder.newCapacity(AbstractStringBuilder.java:263)
 	at java.base/java.lang.AbstractStringBuilder.ensureCapacityInternal(AbstractStringBuilder.java:243)
 	at java.base/java.lang.AbstractStringBuilder.append(AbstractStringBuilder.java:587)
 	at java.base/java.lang.StringBuffer.append(StringBuffer.java:313)
 	at javax.mail.MessagingException.toString(MessagingException.java:142)
 	at javax.mail.MessagingException.toString(MessagingException.java:142)
```

The nested `at javax.mail.MessagingException.toString(MessagingException.java:142)`
repeats in the stacktrace for as many recipients are beyond the smtpd_recipient_limit config.