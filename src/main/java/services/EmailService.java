package services;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class EmailService {

    @Inject
    Mailer mailer;

    public void sendVerificationEmail(String toEmail, String charName, String verificationToken) {
        String link = "http://localhost:8080/user/verify?token=" + verificationToken;

        String html = """
                <h2>Bem-vindo ao ClaimedSystem, %s!</h2>
                <p>Clique no link abaixo para ativar sua conta:</p>
                <a href="%s">Confirmar E-mail</a>
                """.formatted(charName, link);

        mailer.send(
            Mail.withHtml(toEmail, "Confirme seu cadastro - ClaimedSystem", html)
        );
    }
}