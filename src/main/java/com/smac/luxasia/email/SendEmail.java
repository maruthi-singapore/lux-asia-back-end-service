package com.smac.luxasia.email;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Component
public class SendEmail {

	@Value("${sendGridApi}")
	private String sendGridApiKey;
	
	@Value("${emailFrom}")
	private String emailFrom;
	@Autowired
	Environment env;

	
	

	public int sendMailMethod( String to, String contentType, String contentValue, String subject)
			throws IOException {
		Email fromMail = new Email(this.emailFrom);
		Email toMail = new Email(to);
		Response response = new Response();
		Content content = new Content(contentType, contentValue);
		Mail mail = new Mail(fromMail, subject, toMail, content);


		SendGrid sg = new SendGrid(sendGridApiKey);
		
		Request request = new Request();
		try {
			request.setMethod(Method.POST);
			request.setEndpoint("mail/send");
			request.setBody(mail.build());
			response = sg.api(request);
			// System.out.println(response.getStatusCode());
			// System.out.println(response.getBody());
			// System.out.println(response.getHeaders());
		} catch (Exception ex) {
			ex.printStackTrace();;
		}
		return response.getStatusCode();
	}


	public String getSendGridApiKey() {
		return sendGridApiKey;
	}


	public void setSendGridApiKey(String sendGridApiKey) {
		this.sendGridApiKey = sendGridApiKey;
	}


	public String getEmailFrom() {
		return emailFrom;
	}


	public void setEmailFrom(String emailFrom) {
		this.emailFrom = emailFrom;
	}
	
	
}
