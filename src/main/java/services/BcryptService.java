package services;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class BcryptService {

    public String hash(String pw){
        return BcryptUtil.bcryptHash(pw);
    }

    public boolean verify(String pw, String hash){
        return BcryptUtil.matches(pw, hash);
    }
}
